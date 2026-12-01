import kotlinx.coroutines.runBlocking
import org.newtodo.SettingsStore
import org.newtodo.data.Task
import org.newtodo.data.TodoList
import org.newtodo.data.buildDatabase
import org.newtodo.sync.WebdavFileSynchronizer
import org.newtodo.sync.generateUuid
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Base64

/**
 * 无头端到端同步验证：建临时库 -> 插入带标记的任务 -> 同步 -> 检查远端
 * newtodo.zip 是否含该标记 -> 再同步一次验证幂等（标记仍只出现一次）。
 *
 * 凭据不写在本文件里：从 ~/.newtodo/settings.json（设置页保存的本地配置）读取。
 * 配置为空时直接退出，不做任何网络请求。
 */
fun main() = runBlocking {
    val settingsFile = File(System.getProperty("user.home"), ".newtodo/settings.json")
    val cfg = SettingsStore(settingsFile.absolutePath).data.value
    if (cfg.syncUrl.isBlank() || cfg.syncUsername.isBlank() || cfg.syncPassword.isBlank()) {
        println("E2E RESULT: BLOCKED（settings.json 无同步配置，请先在应用设置页填写）")
        return@runBlocking
    }

    val dataDir = File(System.getProperty("java.io.tmpdir"), "newtodo_synctest")
    dataDir.deleteRecursively()
    dataDir.mkdirs()
    val dbFile = File(dataDir, "newtodo.db")
    val db = buildDatabase(dbFile.absolutePath)
    val listDao = db.todoListDao()
    val taskDao = db.taskDao()

    val now = System.currentTimeMillis()
    val marker = "同步测试_$now"
    val list = TodoList(
        id = generateUuid(),
        name = "同步测试列表",
        colorArgb = 0xFF4A6FA5,
        order = 0,
        isHidden = false,
    )
    listDao.insert(list)
    taskDao.insert(
        Task(
            id = generateUuid(),
            listId = list.id,
            title = marker,
            note = "e2e",
            dueDate = null,
            reminder = null,
            priority = 0,
            completed = false,
            completionDate = null,
            createdAt = now,
            modifiedAt = now,
            order = 0,
            deletionDate = null,
        )
    )
    println("[1] 本地插入 列表+任务 完成，标记 = $marker")

    val syncer = WebdavFileSynchronizer(listDao, taskDao, cfg.syncUrl, cfg.syncUsername, cfg.syncPassword, "synctest")
    val count = syncer.sync()
    println("[2] 首次同步完成，返回任务数 = $count")

    val token = Base64.getEncoder().encodeToString("${cfg.syncUsername}:${cfg.syncPassword}".toByteArray(Charsets.UTF_8))
    fun fetchRemote(): Pair<Int, String> {
        val conn = URL(cfg.syncUrl).openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "GET"
            conn.setRequestProperty("User-Agent", "Zotero/8.0")
            conn.setRequestProperty("Authorization", "Basic $token")
            val code = conn.responseCode
            val body = if (code == 200) conn.inputStream.readAllBytes().toString(Charsets.UTF_8) else ""
            code to body
        } finally {
            conn.disconnect()
        }
    }

    val (code1, body1) = fetchRemote()
    println("[3] 远端 GET: HTTP $code1，长度 = ${body1.length}")
    val hasMarker1 = body1.contains(marker)
    println("[4] 远端含本地标记: $hasMarker1")
    println(if (code1 == 200 && hasMarker1) "E2E RESULT: PASS" else "E2E RESULT: FAIL（远端内容：$body1）")

    // 幂等：再同步一次，标记仍应只出现一次，任务数不变
    val count2 = syncer.sync()
    val (code2, body2) = fetchRemote()
    val occurrences = Regex(Regex.escape(marker)).findAll(body2).count()
    println("[5] 幂等验证: 第二次同步任务数 = $count2，远端标记出现次数 = $occurrences (HTTP $code2)")
    println(
        if (code2 == 200 && occurrences == 1 && count2 == count) "E2E IDEMPOTENT: PASS"
        else "E2E IDEMPOTENT: FAIL"
    )
}