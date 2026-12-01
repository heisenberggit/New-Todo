package org.newtodo.sync

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.newtodo.data.Task
import org.newtodo.data.TaskDao
import org.newtodo.data.TodoList
import org.newtodo.data.TodoListDao

private const val TAG = "WebdavFileSync"

/**
 * Single-file WebDAV sync against the "data capsule" (Zotero-only WebDAV storage).
 *
 * The whole task database is serialized into one JSON document, uploaded to a single
 * `.zip` URL, and merged back on the next sync. Merge is last-writer-wins per task
 * id, compared on modifiedAt/deletionDate. Deletions propagate as tombstones.
 *
 * Hard constraints from the capsule (do NOT "fix" these):
 *  - User-Agent must contain `zotero` (fixed to `Zotero/8.0`).
 *  - Remote URL must end with `.zip` or `.prop`.
 *  - Conditional writes are ignored: no ETag-based conflict detection.
 */
class WebdavFileSynchronizer(
    private val listDao: TodoListDao,
    private val taskDao: TaskDao,
    private val url: String,
    private val username: String,
    private val password: String,
    private val device: String,
    /** 宿主 ViewModel 的写锁：本地读改写阶段与 UI 写操作互斥；网络阶段不持锁。无宿主（测试）时传 null。 */
    private val writeMutex: Mutex? = null,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    @Serializable
    data class SyncDocument(
        val schema: Int = SCHEMA,
        val updatedAt: Long = 0L,
        val device: String = "",
        val lists: List<TodoList> = emptyList(),
        val tasks: List<Task> = emptyList(),
    )

    /** Runs a full round trip and returns the number of tasks now stored locally. */
    suspend fun sync(): Int = withContext(Dispatchers.IO) {
        val url = url.trim()
        require(url.isNotEmpty()) { "WebDAV file sync URL is empty" }
        require(url.endsWith(".zip") || url.endsWith(".prop")) {
            "Remote URL must end with .zip or .prop (data capsule requirement)"
        }

        val client = HttpClient()
        try {
            val authorization = basicAuthorization()
            val remote = retryNetwork("download") { download(client, url, authorization) }

            val localTasks = taskDao.getAll()

            // First-sync guard: if local is empty and remote has data, remote wins.
            // LWW merge already guarantees this (remote timestamp > 0), but we log it
            // explicitly because a naive implementation would upload the empty local
            // snapshot and destroy the remote copy (the Mindwtr incident).
            if (localTasks.isEmpty() && remote?.tasks?.isNotEmpty() == true) {
                Logger.i(TAG) { "First sync: local empty, remote has ${remote.tasks.size} tasks — remote wins" }
            }

            // 本地读改写（清单对齐 + 读本地 + 合并 + 落库）与 UI 写操作互斥，
            // 避免并发丢更新；下载/上传走网络，不持锁，不阻塞界面操作。
            suspend fun applyLocal(): Pair<List<TodoList>, Map<String, Task>> {
                val lists = syncLists(remote?.lists.orEmpty())
                val local = readLocal(lists)
                val merged = merge(local.values, remote?.tasks.orEmpty())
                // Local writes happen once, outside the retry loop, so a retried upload
                // cannot insert the same tasks twice.
                applyRemote(lists, local, merged)
                return lists to merged
            }
            val (lists, merged) = writeMutex?.withLock { applyLocal() } ?: applyLocal()
            retryNetwork("upload") { upload(client, url, lists, merged, authorization) }

            Logger.d(TAG) {
                "sync complete url=$url remote=${remote?.tasks?.size ?: 0} merged=${merged.size}"
            }
            merged.size
        } finally {
            runCatching { client.close() }
        }
    }

    private suspend fun basicAuthorization(): String? {
        val u = username.takeIf { it.isNotBlank() } ?: return null
        val p = password.takeIf { it.isNotBlank() } ?: return null
        return "Basic ${basicCredentials(u, p)}"
    }

    private suspend fun download(client: HttpClient, url: String, authorization: String?): SyncDocument? {
        val response = client.get(url) {
            header(USER_AGENT_HEADER, USER_AGENT_VALUE)
            if (authorization != null) header(HttpHeaders.Authorization, authorization)
        }
        return when (response.status) {
            HttpStatusCode.OK -> {
                val body = response.bodyAsText()
                if (body.isBlank()) {
                    // HTTP 200 但正文为空：远端文件可能被截断。
                    // 这里中止同步，避免用本地快照把远端数据无声覆盖掉。
                    throw WebdavFileSyncException("Remote document is empty (HTTP 200) — aborting to avoid overwriting")
                } else {
                    // Deliberately not swallowed: an unparsable remote document must
                    // abort the sync, otherwise local data would overwrite it.
                    try {
                        json.decodeFromString<SyncDocument>(body)
                    } catch (e: Exception) {
                        throw WebdavFileSyncException(
                            "Refusing to overwrite unreadable remote document: ${e.message}"
                        )
                    }
                }
            }
            HttpStatusCode.NotFound, HttpStatusCode.NoContent -> null
            HttpStatusCode.Unauthorized ->
                throw WebdavFileSyncException(
                    "HTTP 401 while downloading (check credentials)",
                    response.status.value,
                )
            HttpStatusCode.Forbidden ->
                throw WebdavFileSyncException(
                    "HTTP 403 while downloading (check User-Agent / file extension, NOT credentials)",
                    response.status.value,
                )
            else -> throw WebdavFileSyncException(
                "HTTP ${response.status.value} while downloading",
                response.status.value,
            )
        }
    }

    private suspend fun upload(
        client: HttpClient,
        url: String,
        lists: List<TodoList>,
        merged: Map<String, Task>,
        authorization: String?,
    ) {
        // tombstone 仅保留 60 天，避免同步文档随时间无限增长
        val cutoff = System.currentTimeMillis() - 60L * 24 * 3600 * 1000
        val document = SyncDocument(
            updatedAt = System.currentTimeMillis(),
            device = device,
            lists = lists,
            tasks = merged.values.filter { it.deletionDate == null || it.deletionDate > cutoff },
        )
        val payload = json.encodeToString(SyncDocument.serializer(), document).encodeToByteArray()
        val response = client.put(url) {
            header(USER_AGENT_HEADER, USER_AGENT_VALUE)
            if (authorization != null) header(HttpHeaders.Authorization, authorization)
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        if (response.status.value !in 200..299) {
            throw WebdavFileSyncException(
                "HTTP ${response.status.value} while uploading",
                response.status.value,
            )
        }
    }

    /** Reads every task belonging to the given lists, keyed by task id. */
    private suspend fun readLocal(lists: List<TodoList>): Map<String, Task> {
        val byUuid = LinkedHashMap<String, Task>()
        lists.forEach { list ->
            taskDao.getByListId(list.id).forEach { task ->
                byUuid[task.id] = task
            }
        }
        return byUuid
    }

    /**
     * Last-writer-wins per task id. A local change wins only when strictly newer,
     * so an untouched local copy never clobbers a remote edit.
     */
    private fun merge(
        local: Collection<Task>,
        remote: List<Task>,
    ): Map<String, Task> {
        val merged = LinkedHashMap<String, Task>()
        local.forEach { merged[it.id] = it }
        remote.forEach { remoteTask ->
            val id = remoteTask.id
            val existing = merged[id]
            if (existing == null || remoteTimestamp(remoteTask) > remoteTimestamp(existing)) {
                merged[id] = remoteTask
            }
        }
        return merged
    }

    private fun remoteTimestamp(task: Task): Long =
        maxOf(task.modifiedAt, task.deletionDate ?: 0L)

    /** Writes merged tasks that differ from what the local database already holds. */
    private suspend fun applyRemote(
        lists: List<TodoList>,
        local: Map<String, Task>,
        merged: Map<String, Task>,
    ) {
        val knownLists = lists.mapNotNullTo(mutableSetOf()) { it.id }
        // 兜底清单必须可见：取 firstOrNull() 可能命中墓碑/归档清单，任务归进去后界面永远看不到
        val fallbackList = lists.firstOrNull { it.deletionDate == null && !it.archived }?.id
            ?: lists.firstOrNull { it.deletionDate == null }?.id
        merged.values.forEach { task ->
            val id = task.id
            val existing = local[id]
            // A list id from another device does not exist here, so its tasks are
            // filed under this device's list instead of being lost.
            val targetList = task.listId.takeIf { it in knownLists }
                ?: fallbackList
                ?: return@forEach
            if (existing == null) {
                // readLocal 只覆盖已知清单的任务；孤儿任务（listId 指向不存在的清单）
                // 可能仍在库里，同样要按 LWW 比较，不能无条件用远端覆盖本地
                val orphan = taskDao.getById(id)
                if (orphan == null) {
                    taskDao.insert(task.copy(listId = targetList))
                } else if (remoteTimestamp(task) > remoteTimestamp(orphan)) {
                    taskDao.update(task.copy(listId = targetList))
                }
            } else if (remoteTimestamp(task) > remoteTimestamp(existing)) {
                taskDao.update(task.copy(id = existing.id, listId = targetList))
            }
        }
    }

    /**
     * Aligns the local lists with the ones stored in the document, so tasks always
     * reference a list that exists on every device. A default list is only created
     * when neither the account nor the document has one.
     */
    private suspend fun syncLists(remoteLists: List<TodoList>): List<TodoList> {
        val local = listDao.getAll().toMutableList()
        val localById = local.associateBy { it.id }.toMutableMap()
        remoteLists.forEach { remote ->
            val id = remote.id
            if (id.isBlank()) return@forEach
            val existing = localById[id]
            val remoteTs = maxOf(remote.modifiedAt, remote.deletionDate ?: 0L)
            val localTs = existing?.let { maxOf(it.modifiedAt, it.deletionDate ?: 0L) } ?: -1L
            if (existing == null) {
                listDao.insert(remote)
                local.add(remote)
                localById[id] = remote
            } else if (remoteTs > localTs) {
                listDao.update(remote)
                val idx = local.indexOfFirst { it.id == id }
                if (idx >= 0) local[idx] = remote
                localById[id] = remote
            }
            // 本地更新（含删除）更新：保留本地版本，随后随上传同步出去
        }
        if (local.isEmpty()) {
            val defaultList = TodoList(
                id = generateUuid(),
                name = "Tasks",
                colorArgb = 0xFF4A6FA5,
                order = 0,
                isHidden = false,
                modifiedAt = System.currentTimeMillis(),
            )
            listDao.insert(defaultList)
            local.add(defaultList)
        }
        return local
    }

    /**
     * Retries an idempotent network step. Connections get reset when a server drops
     * a pooled socket between the GET and the PUT, and gateways answer bursts with
     * 429, so both are worth another attempt. 4xx (except 408/429) are not retried.
     */
    private suspend fun <T> retryNetwork(step: String, block: suspend () -> T): T {
        var last: Exception? = null
        repeat(3) { attempt ->
            try {
                return block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val status = (e as? WebdavFileSyncException)?.statusCode
                val throttled = status == HttpStatusCode.TooManyRequests.value
                if (status != null && status in 400..499 && !throttled && status != 408) {
                    throw e
                }
                last = e
                Logger.w(TAG) { "$step attempt ${attempt + 1} failed: ${e::class.simpleName}: ${e.message}" }
                if (throttled && attempt < 2) {
                    delay(if (attempt == 0) 15_000L else 30_000L)
                }
            }
        }
        throw last ?: WebdavFileSyncException("$step failed")
    }

    companion object {
        private const val SCHEMA = 1
        const val USER_AGENT_HEADER = "User-Agent"
        const val USER_AGENT_VALUE = "Zotero/8.0"
    }
}

class WebdavFileSyncException(
    message: String,
    val statusCode: Int = 0,
) : Exception(message)

expect fun basicCredentials(username: String, password: String): String
expect fun generateUuid(): String