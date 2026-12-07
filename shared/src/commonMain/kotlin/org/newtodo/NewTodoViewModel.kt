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

    /**
     * 排序是「一次性动作」，不是持续模式：列表永远按自定义顺序（order）显示。
     * 点一次「按创建时间 / 名称 / 重要程度」就是把当前 order 按该规则重排一次，
     * 排完仍然是自定义顺序，之后拖拽照常生效。所以没有「手动排序」这个模式可选。
     */
    fun sortTasksOnce(mode: String) {
        scope.launch {
            writeMutex.withLock {
                val listId = selectedListId.value ?: return@withLock
                val all = taskDao.getByListId(listId).filter { it.deletionDate == null }.sortedBy { it.order }
                if (all.isEmpty()) return@withLock
                // 未完成一段、已完成一段，各排各的，再把 order 整体压成 0..n-1
                val active = all.filter { !it.completed }
                val done = all.filter { it.completed }
                fun sortGroup(items: List<Task>): List<Task> = when (mode) {
                    "created" -> items.sortedBy { it.createdAt }
                    "name" -> items.sortedBy { it.title.lowercase() }
                    "priority" -> items.sortedByDescending { it.priority }
                    else -> items
                }
                val ordered = sortGroup(active) + sortGroup(done)
                val now = System.currentTimeMillis()
                ordered.forEachIndexed { i, t ->
                    if (t.order != i) taskDao.update(t.copy(order = i, modifiedAt = now))
                }
            }
            refreshTasks()
        }
    }

    val userName: String get() = settings.data.value.syncUsername
    val syncUrl: String get() = settings.data.value.syncUrl

    fun updateSyncConfig(url: String, username: String, password: String) {
        settings.update {
            it.copy(syncUrl = url.trim(), syncUsername = username.trim(), syncPassword = password)
        }
    }


    // 新建清单的配色轮换起点：默认从深绿（纯色主题第 5 项）开始
    private var colorIndex = ListThemes.indexOfFirst { it.id == DEFAULT_LIST_THEME_ID }.coerceAtLeast(0)

    val archivedLists = mutableStateOf<List<TodoList>>(emptyList())
    // 首次加载完成标记：未完成前 UI 不渲染任务页，避免出现 null 列表的空壳（启动闪空白）
    val isLoaded = mutableStateOf(false)

    fun load() {
        // 取消上一次 load：避免并发 load 时旧查询结果晚到、覆盖更新的快照
        loadJob?.cancel()
        loadJob = scope.launch {
            // 一次性查询并整体替换快照：避免 clear()+addAll() 两段式造成中间空列表瞬态
            // （空瞬态会让界面短暂拿到 null 列表，表现为闪空白/闪旧主题）
            var all = listDao.getAll()
            // 全新安装（库里从来没有过清单记录）时自动建一个空白清单，
            // 用默认的深绿主题，避免新用户第一次打开只看到一片空界面
            if (all.isEmpty()) {
                val theme = ListThemes.firstOrNull { it.id == DEFAULT_LIST_THEME_ID } ?: ListThemes[0]
                listDao.insert(
                    TodoList(
                        id = generateUuid(),
                        name = DEFAULT_LIST_NAME,
                        colorArgb = theme.topColor,
                        order = 0,
                        isHidden = false,
                        themeId = theme.id,
                        modifiedAt = System.currentTimeMillis(),
                    )
                )
                all = listDao.getAll()
            }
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
                val updated = list.copy(themeId = theme.id, colorArgb = theme.topColor, textColor = null, background = null, modifiedAt = System.currentTimeMillis())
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
                    // 归档的是当前列表：直接改选剩余列表的第一个（与 load() 的规则一致）。
                    // 不能先置空再等 load() 补选——置空的瞬间窄窗口会掉到列表页
                    selectedListId.value = lists.value.firstOrNull { it.id != id }?.id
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

    /**
     * 按侧栏当前的显示顺序重写 order。
     *
     * 侧栏的显示顺序是「置顶优先 + order」，而 [moveList] 只在 DB 的 order 序列里挪 delta 格，
     * 一旦有置顶项、隐藏项或被搜索过滤掉的列表，两套索引就对不上，拖一格会落错位置。
     * 这里直接吃 UI 的可见顺序：传进来的 id 依次编号 0..n-1，
     * 没传进来的（隐藏 / 被搜索过滤）保持原有相对次序接在后面。
     */
    fun applyListDisplayOrder(orderedIds: List<String>) {
        if (orderedIds.isEmpty()) return
        scope.launch {
            writeMutex.withLock {
                val now = System.currentTimeMillis()
                val all = listDao.getAll()
                    .filter { it.deletionDate == null && !it.archived && !it.isHidden }
                    .sortedBy { it.order }
                val byId = all.associateBy { it.id }
                val shown = orderedIds.filter { byId.containsKey(it) }
                val rest = all.map { it.id }.filter { it !in shown }
                (shown + rest).forEachIndexed { i, id ->
                    val list = byId[id] ?: return@forEachIndexed
                    if (list.order != i) listDao.update(list.copy(order = i, modifiedAt = now))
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

    /**
     * 按「屏幕上看到的顺序」把任务挪到 [targetIndex]。
     * 不能再用 delta：当前可能按优先级/星标分组显示，显示索引和 DB 里的 order 索引不是一回事，
     * 用 delta 会落到错误的位置。这里直接用调用方给的显示顺序重排，并写回本组原有 order 槽位。
     */
    fun moveTaskToDisplayIndex(id: String, orderedIds: List<String>, targetIndex: Int) {
        scope.launch {
            writeMutex.withLock {
                val listId = selectedListId.value ?: return@withLock
                val all = taskDao.getByListId(listId).filter { it.deletionDate == null }.sortedBy { it.order }
                val moving = all.firstOrNull { it.id == id } ?: return@withLock
                // 界面按「未完成 / 已完成」分组展示，只在同组内重排
                val group = all.filter { it.completed == moving.completed }
                val groupSet = group.map { it.id }.toSet()
                val display = orderedIds.filter { it in groupSet }.toMutableList()
                val from = display.indexOf(id)
                if (from < 0) return@withLock
                val to = targetIndex.coerceIn(0, display.size - 1)
                if (to == from) return@withLock
                display.removeAt(from)
                display.add(to, id)
                val byId = group.associateBy { it.id }
                // 只用「参与重排的这些任务」原来占的 order 槽位，不能借用整组的槽位：
                // 搜索过滤时显示的只是整组的一部分，借整组槽位会与未显示的任务撞号，顺序变得不确定
                val slots = display.mapNotNull { byId[it]?.order }.sorted()
                val now = System.currentTimeMillis()
                display.forEachIndexed { i, tid ->
                    byId[tid]?.let { taskDao.update(it.copy(order = slots[i], modifiedAt = now)) }
                }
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
                    textColor = null,
                    background = null,
                    modifiedAt = System.currentTimeMillis(),
                )
                lists.value = lists.value.map { if (it.id == id) updated else it }
                listDao.update(updated)
            }
            load()
        }
    }

    /** 自定义「纯色 + 字体」：背景色与字体色分别指定，themeId 置空后由 resolveListTheme 合成主题 */
    fun setListCustomTheme(id: String, backgroundColor: Long, textColor: Long) {
        scope.launch {
            writeMutex.withLock {
                val list = listDao.getById(id) ?: return@withLock
                val updated = list.copy(
                    themeId = null,
                    colorArgb = backgroundColor,
                    textColor = textColor,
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
            writeMutex.withLock {
                val t = taskDao.getById(id) ?: return@withLock
                val now = System.currentTimeMillis()
                if (t.priority == 0) {
                    // 打星：设置里勾了「星标后移到顶部」，就把这张挪到所在段（未完成/已完成）的最前；
                    // 取消星标只改优先级，位置不动
                    val order = if (settings.data.value.starTasksTop) {
                        val group = taskDao.getByListId(t.listId)
                            .filter { it.deletionDate == null && it.completed == t.completed }
                        val min = group.minOfOrNull { it.order } ?: 0
                        if (t.order != min) min - 1 else t.order
                    } else t.order
                    taskDao.update(t.copy(priority = 1, order = order, modifiedAt = now))
                } else {
                    taskDao.update(t.copy(priority = 0, modifiedAt = now))
                }
            }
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
/** 新建清单与首次启动使用的默认主题：纯色主题第 5 项（深绿） */
const val DEFAULT_LIST_THEME_ID = "dark_green"

/** 全新安装时自动创建的空白清单名称 */
const val DEFAULT_LIST_NAME = "我的任务"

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

/**
 * 解析清单实际生效的主题：
 * 自定义字体色（textColor 非空）时合成一个动态主题（背景 = colorArgb、文字 = textColor），
 * 否则回落到预设主题。
 */
fun resolveListTheme(list: TodoList?): ListTheme? {
    if (list == null) return null
    val customTextColor = list.textColor ?: return findListTheme(list.themeId)
    return ListTheme(
        id = "custom",
        topColor = list.colorArgb,
        bottomColor = list.colorArgb,
        textColor = customTextColor,
        fabColor = 0xFFFFFFFF,
        fabIconColor = list.colorArgb,
        isLight = isLightArgb(list.colorArgb),
    )
}

/** 粗略亮度判断（sRGB 加权）：用于区分浅底与深底 */
fun isLightArgb(argb: Long): Boolean {
    val r = ((argb shr 16) and 0xFF) / 255.0
    val g = ((argb shr 8) and 0xFF) / 255.0
    val b = (argb and 0xFF) / 255.0
    return 0.299 * r + 0.587 * g + 0.114 * b > 0.62
}