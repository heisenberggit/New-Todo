package org.newtodo

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.newtodo.data.NewTodoDatabase
import org.newtodo.data.Task
import org.newtodo.data.TodoList
import org.newtodo.sync.WebdavFileSynchronizer
import org.newtodo.sync.generateUuid

class NewTodoViewModel(
    private val db: NewTodoDatabase,
    settingsPath: String,
    private val device: String,
) {
    val settings = SettingsStore(settingsPath)
    private val listDao = db.todoListDao()
    private val taskDao = db.taskDao()

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val writeMutex = Mutex()
    private var refreshJob: Job? = null
    private var loadJob: Job? = null

    /** 宿主销毁时调用：取消所有协程，避免泄漏和旧状态竞争写入。 */
    fun close() {
        scope.cancel()
    }

    val lists = mutableStateOf<List<TodoList>>(emptyList())
    val tasks = mutableStateListOf<Task>()
    val listTaskCounts = mutableStateOf<Map<String, Int>>(emptyMap())
    val allTasks = mutableStateOf<List<Task>>(emptyList())
    val selectedListId = mutableStateOf<String?>(null)
    val syncStatus = mutableStateOf("")
    val isSyncing = mutableStateOf(false)
    val ioMessage = mutableStateOf("")

    val userName: String get() = settings.data.value.syncUsername
    val syncUrl: String get() = settings.data.value.syncUrl

    fun updateSyncConfig(url: String, username: String, password: String) {
        settings.update {
            it.copy(syncUrl = url.trim(), syncUsername = username.trim(), syncPassword = password)
        }
    }


    private var colorIndex = 0

    val archivedLists = mutableStateOf<List<TodoList>>(emptyList())
    // 首次加载完成标记：未完成前 UI 不渲染任务页，避免出现 null 列表的空壳（启动闪空白）
    val isLoaded = mutableStateOf(false)

    fun load() {
        // 取消上一次 load：避免并发 load 时旧查询结果晚到、覆盖更新的快照
        loadJob?.cancel()
        loadJob = scope.launch {
            // 一次性查询并整体替换快照：避免 clear()+addAll() 两段式造成中间空列表瞬态
            // （空瞬态会让界面短暂拿到 null 列表，表现为闪空白/闪旧主题）
            val all = listDao.getAll()
            val visible = all
                .filter { it.deletionDate == null && !it.archived }
                .sortedWith(compareByDescending<TodoList> { it.pinned }.thenBy { it.order })
            lists.value = visible
            archivedLists.value = all.filter { it.deletionDate == null && it.archived }.sortedBy { it.order }
            if (visible.isNotEmpty()) {
                val current = selectedListId.value
                if (current == null || visible.none { it.id == current }) {
                    selectedListId.value = visible[0].id
                }
            } else {
                selectedListId.value = null
            }
            refreshTasks()
            isLoaded.value = true
        }
    }

    private fun refreshTasks() {
        refreshJob?.cancel()
        refreshJob = scope.launch {
            val id = selectedListId.value
            val fresh = if (id != null) taskDao.getByListId(id).filter { it.deletionDate == null } else emptyList()
            // 先查完再整体替换：clear+addAll 之间无挂起间隙，消除空列表瞬态
            // （瞬态会让长列表滚动跳回顶部、详情页短暂卸载丢失未保存编辑）
            tasks.clear()
            tasks.addAll(fresh)
            refreshCounts()
        }
    }

    private suspend fun refreshCounts() {
        val all = taskDao.getAll().filter { it.deletionDate == null }
        allTasks.value = all
        val active = all.filter { !it.completed }
        listTaskCounts.value = active.groupingBy { it.listId }.eachCount()
    }

    fun selectList(id: String) {
        selectedListId.value = id
        refreshTasks()
    }

    fun addList(name: String, onCreated: ((String) -> Unit)? = null) {
        scope.launch {
            val list = writeMutex.withLock {
                val theme = ListThemes[colorIndex++ % ListThemes.size]
                val now = System.currentTimeMillis()
                val nextOrder = (listDao.getAll().filter { it.deletionDate == null }.maxOfOrNull { it.order } ?: -1) + 1
                val created = TodoList(
                    id = generateUuid(),
                    name = name.ifBlank { "新列表" },
                    colorArgb = theme.topColor,
                    order = nextOrder,
                    isHidden = false,
                    themeId = theme.id,
                    modifiedAt = now,
                )
                listDao.insert(created)
                created
            }
            selectedListId.value = list.id
            load()
            onCreated?.invoke(list.id)
        }
    }

    fun renameList(id: String, name: String) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                if (name.isBlank()) return@withLock
                listDao.update(list.copy(name = name.trim(), modifiedAt = System.currentTimeMillis()))
            }
            load()
        }
    }

    fun setListColor(id: String, colorArgb: Long) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                listDao.update(list.copy(colorArgb = colorArgb, modifiedAt = System.currentTimeMillis()))
            }
            load()
        }
    }

    fun setListTheme(id: String, themeId: String) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                val theme = findListTheme(themeId) ?: return@withLock
                val updated = list.copy(themeId = theme.id, colorArgb = theme.topColor, background = null, modifiedAt = System.currentTimeMillis())
                // 先同步更新内存快照，避免界面等 load() 时短暂闪回旧色/默认蓝
                lists.value = lists.value.map { if (it.id == id) updated else it }
                listDao.update(updated)
            }
            load()
        }
    }

    fun setListIcon(id: String, icon: String?) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                listDao.update(list.copy(icon = icon, modifiedAt = System.currentTimeMillis()))
            }
            load()
        }
    }

    fun deleteList(id: String) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                val now = System.currentTimeMillis()
                listDao.update(list.copy(deletionDate = now, modifiedAt = now))
                // 只处理未墓碑的任务，避免把已删除任务的时间戳抬高而覆盖远端更新
                taskDao.getByListId(id).filter { it.deletionDate == null }.forEach { task ->
                    taskDao.update(task.copy(deletionDate = now, modifiedAt = now))
                }
            }
            if (selectedListId.value == id) selectedListId.value = null
            syncStatus.value = ""
            ioMessage.value = ""
            load()
        }
    }

    fun moveList(id: String, delta: Int) {
        scope.launch {
            writeMutex.withLock {
                val now = System.currentTimeMillis()
                val all = listDao.getAll().filter { it.deletionDate == null && !it.archived && !it.isHidden }.sortedBy { it.order }
                val index = all.indexOfFirst { it.id == id }
                if (index < 0) return@withLock
                val target = (index + delta).coerceIn(0, all.size - 1)
                if (target == index) return@withLock
                val reordered = all.toMutableList()
                val item = reordered.removeAt(index)
                reordered.add(target, item)
                reordered.forEachIndexed { i, l -> listDao.update(l.copy(order = i, modifiedAt = now)) }
            }
            load()
        }
    }

    fun setListPinned(id: String, pinned: Boolean) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                listDao.update(list.copy(pinned = pinned, modifiedAt = System.currentTimeMillis()))
            }
            load()
        }
    }

    fun setListArchived(id: String, archived: Boolean) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                listDao.update(list.copy(archived = archived, modifiedAt = System.currentTimeMillis()))
                if (archived && selectedListId.value == id) {
                    selectedListId.value = null
                }
            }
            load()
        }
    }

    fun duplicateList(id: String) {
        scope.launch {
            writeMutex.withLock {
                val src = listDao.getById(id) ?: return@withLock
                val now = System.currentTimeMillis()
                val nextOrder = (listDao.getAll().filter { it.deletionDate == null }.maxOfOrNull { it.order } ?: -1) + 1
                val newList = src.copy(
                    id = generateUuid(),
                    name = "${src.name} 副本",
                    order = nextOrder,
                    deletionDate = null,
                    archived = false,
                    // 副本不继承置顶：避免复制一个置顶清单后侧栏顶部多出一个意外置顶项
                    pinned = false,
                    modifiedAt = now,
                )
                listDao.insert(newList)
                taskDao.getByListId(id)
                    .filter { it.deletionDate == null }
                    .forEach { task ->
                        taskDao.insert(
                            task.copy(
                                id = generateUuid(),
                                listId = newList.id,
                                deletionDate = null,
                            )
                        )
                    }
            }
            load()
        }
    }

    fun reorderList(fromId: String, toId: String) {
        scope.launch {
            writeMutex.withLock {
                val now = System.currentTimeMillis()
                val all = listDao.getAll().filter { it.deletionDate == null && !it.archived && !it.isHidden }.sortedBy { it.order }
                val from = all.indexOfFirst { it.id == fromId }
                val to = all.indexOfFirst { it.id == toId }
                if (from < 0 || to < 0 || from == to) return@withLock
                val reordered = all.toMutableList()
                val item = reordered.removeAt(from)
                reordered.add(to, item)
                reordered.forEachIndexed { i, l -> listDao.update(l.copy(order = i, modifiedAt = now)) }
            }
            load()
        }
    }

    fun moveTaskOrder(id: String, delta: Int) {
        scope.launch {
            writeMutex.withLock {
                val listId = selectedListId.value ?: return@withLock
                val all = taskDao.getByListId(listId).filter { it.deletionDate == null }.sortedBy { it.order }
                val moving = all.firstOrNull { it.id == id } ?: return@withLock
                // 界面按「未完成 / 已完成」分组展示，只在同组内重排：
                // 全量混排时拖动会与隐藏的已完成任务交换 order，表现为「拖了但没动」
                val group = all.filter { it.completed == moving.completed }
                val index = group.indexOfFirst { it.id == id }
                val target = (index + delta).coerceIn(0, group.size - 1)
                if (target == index) return@withLock
                val reordered = group.toMutableList()
                val item = reordered.removeAt(index)
                reordered.add(target, item)
                // 用本组原有的 order 槽位重排，不打乱另一组的相对位置；
                // 拖拽排序也要提升 modifiedAt，否则跨设备同步时旧时间戳的排序会被丢弃/回退
                val slots = group.map { it.order }.sorted()
                val now = System.currentTimeMillis()
                reordered.forEachIndexed { i, t -> taskDao.update(t.copy(order = slots[i], modifiedAt = now)) }
            }
            refreshTasks()
        }
    }

    fun setListBackground(id: String, background: String?) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                val updated = list.copy(
                    background = background,
                    themeId = if (background == null) list.themeId else null,
                    modifiedAt = System.currentTimeMillis(),
                )
                // 先同步更新内存快照：避免 load() 期间当前列表短暂为 null、主题面板被移出组合
                lists.value = lists.value.map { if (it.id == id) updated else it }
                listDao.update(updated)
            }
            load()
        }
    }

    /** 自定义颜色：themeId 置空，走实色纯色路径（背景 = colorArgb、字体白色） */
    fun setListCustomColor(id: String, colorArgb: Long) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                val updated = list.copy(
                    themeId = null,
                    colorArgb = colorArgb,
                    background = null,
                    modifiedAt = System.currentTimeMillis(),
                )
                lists.value = lists.value.map { if (it.id == id) updated else it }
                listDao.update(updated)
            }
            load()
        }
    }

    fun addTask(title: String) {
        scope.launch {
            writeMutex.withLock {
                val listId = selectedListId.value ?: return@withLock
                if (title.isBlank()) return@withLock
                val now = System.currentTimeMillis()
                val order = if (settings.data.value.addNewTaskTop) {
                    (taskDao.minOrder(listId) ?: 0) - 1
                } else {
                    (taskDao.maxOrder(listId) ?: -1) + 1
                }
                val task = Task(
                    id = generateUuid(),
                    listId = listId,
                    title = title.trim(),
                    note = "",
                    dueDate = null,
                    reminder = null,
                    priority = 0,
                    completed = false,
                    completionDate = null,
                    createdAt = now,
                    modifiedAt = now,
                    order = order,
                    deletionDate = null,
                )
                taskDao.insert(task)
            }
            refreshTasks()
        }
    }

    fun updateTask(id: String, title: String, note: String, dueDate: Long?, reminder: Long?) {
        scope.launch {
            writeMutex.withLock {
                val task = taskDao.getById(id) ?: return@withLock
                taskDao.update(
                    task.copy(
                        title = title.trim().ifBlank { task.title },
                        note = note,
                        dueDate = dueDate,
                        reminder = reminder,
                        modifiedAt = System.currentTimeMillis(),
                    )
                )
            }
            refreshTasks()
        }
    }

    fun toggleTask(id: String) {
        scope.launch {
            taskDao.toggleCompleted(id, System.currentTimeMillis())
            refreshTasks()
        }
    }

    fun toggleStar(id: String) {
        scope.launch {
            taskDao.togglePriority(id, System.currentTimeMillis())
            refreshTasks()
        }
    }

    fun deleteTask(id: String) {
        scope.launch {
            writeMutex.withLock {
                val task = taskDao.getById(id) ?: return@withLock
                val now = System.currentTimeMillis()
                taskDao.update(task.copy(deletionDate = now, modifiedAt = now))
            }
            refreshTasks()
        }
    }

    fun setDueDate(id: String, dueDate: Long?) {
        scope.launch {
            writeMutex.withLock {
                val task = taskDao.getById(id) ?: return@withLock
                taskDao.update(task.copy(dueDate = dueDate, modifiedAt = System.currentTimeMillis()))
            }
            refreshTasks()
        }
    }

    fun setReminder(id: String, reminder: Long?) {
        scope.launch {
            writeMutex.withLock {
                val task = taskDao.getById(id) ?: return@withLock
                taskDao.update(task.copy(reminder = reminder, modifiedAt = System.currentTimeMillis()))
            }
            refreshTasks()
        }
    }

    fun moveTask(id: String, listId: String) {
        scope.launch {
            writeMutex.withLock {
                val task = taskDao.getById(id) ?: return@withLock
                taskDao.update(task.copy(listId = listId, modifiedAt = System.currentTimeMillis()))
            }
            refreshTasks()
        }
    }

    fun sync() {
        scope.launch {
            val cfg = settings.data.value
            if (cfg.syncUrl.isBlank()) {
                syncStatus.value = "请先在设置页填写同步地址"
                return@launch
            }
            isSyncing.value = true
            syncStatus.value = "同步中..."
            try {
                val syncer = WebdavFileSynchronizer(
                    listDao = listDao,
                    taskDao = taskDao,
                    url = cfg.syncUrl,
                    username = cfg.syncUsername,
                    password = cfg.syncPassword,
                    device = device,
                    // 本地读改写阶段与 UI 写操作互斥；网络下载/上传不持锁，不阻塞界面操作
                    writeMutex = writeMutex,
                )
                val count = syncer.sync()
                syncStatus.value = "同步成功 ($count 条)"
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                syncStatus.value = "同步失败: ${e.message}"
            } finally {
                isSyncing.value = false
            }
        }
    }

    fun importCsv(dir: String, onDone: () -> Unit = {}) {
        scope.launch {
            ioMessage.value = "导入中..."
            try {
                val n = CsvImporter(listDao, taskDao).import(dir)
                ioMessage.value = "已导入 $n 条任务"
                load()
            } catch (e: Exception) {
                ioMessage.value = "导入失败: ${e.message}"
            }
            onDone()
        }
    }

    // onDone 在磁盘写入真正结束后回调（安卓端要用它把临时目录的文件回拷到 SAF 目录），
    // 不能靠监听 ioMessage 判断完成：它先是「导出中...」就已经非空
    fun exportCsv(dir: String, onDone: () -> Unit = {}) {
        scope.launch {
            ioMessage.value = "导出中..."
            try {
                val n = CsvExporter(listDao, taskDao).export(dir)
                ioMessage.value = "已导出 $n 条任务"
            } catch (e: Exception) {
                ioMessage.value = "导出失败: ${e.message}"
            }
            onDone()
        }
    }
}
data class ListTheme(
    val id: String,
    val topColor: Long,
    val bottomColor: Long,
    val textColor: Long,
    val fabColor: Long,
    val fabIconColor: Long,
    val isLight: Boolean,
)

val ListThemes = listOf(
    ListTheme("dark_blue", 0xFF5C70BE, 0xFF788CDE, 0xFFFFFFFF, 0xFFDFEDF9, 0xFF3063AB, false),
    ListTheme("dark_purple", 0xFF9D5D9F, 0xFFBC7ABC, 0xFFFFFFFF, 0xFFF2E7F9, 0xFF7D5294, false),
    ListTheme("dark_rose", 0xFFC14C6C, 0xFFE46C8C, 0xFFFFFFFF, 0xFFFFE4E9, 0xFFAC395D, false),
    ListTheme("dark_red", 0xFFC24F4A, 0xFFE46B67, 0xFFFFFFFF, 0xFFF9E8DE, 0xFFA84329, false),
    ListTheme("dark_green", 0xFF2A835D, 0xFF4AA079, 0xFFFFFFFF, 0xFFD5F1E5, 0xFF1E704D, false),
    ListTheme("dark_teal", 0xFF25817C, 0xFF479E98, 0xFFFFFFFF, 0xFFD4F1EF, 0xFF166F6B, false),
    ListTheme("dark_grey", 0xFF687681, 0xFF8795A0, 0xFFFFFFFF, 0xFFE7ECF0, 0xFF586570, false),
    ListTheme("light_blue", 0xFF3063AB, 0xFFDFEDF9, 0xFF3063AB, 0xFF3063AB, 0xFFFFFFFF, true),
    ListTheme("light_purple", 0xFF7D5294, 0xFFF2E7F9, 0xFF7D5294, 0xFF7D5294, 0xFFFFFFFF, true),
    ListTheme("light_rose", 0xFFAC395D, 0xFFFFE4E9, 0xFFAC395D, 0xFFAC395D, 0xFFFFFFFF, true),
    ListTheme("light_red", 0xFFA84329, 0xFFF9E8DE, 0xFFA84329, 0xFFA84329, 0xFFFFFFFF, true),
    ListTheme("light_green", 0xFF1E704D, 0xFFD5F1E5, 0xFF1E704D, 0xFF1E704D, 0xFFFFFFFF, true),
    ListTheme("light_teal", 0xFF166F6B, 0xFFD4F1EF, 0xFF166F6B, 0xFF166F6B, 0xFFFFFFFF, true),
    ListTheme("light_grey", 0xFF586570, 0xFFE7ECF0, 0xFF586570, 0xFF586570, 0xFFFFFFFF, true),
)

fun findListTheme(themeId: String?): ListTheme? = ListThemes.find { it.id == themeId }