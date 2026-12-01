package org.newtodo

import org.newtodo.data.Task
import org.newtodo.data.TaskDao
import org.newtodo.data.TodoList
import org.newtodo.data.TodoListDao
import org.newtodo.sync.generateUuid
import java.io.File

/**
 * Imports CSV exports from common to-do apps. Each CSV file is one list; the filename
 * (without extension) becomes the list name. Expected columns:
 * Subject,Start Date,Due Date,Status,Date Completed,Priority,Categories,Body
 */
class CsvImporter(
    private val listDao: TodoListDao,
    private val taskDao: TaskDao,
) {
    private val colors = listOf(
        0xFFE81123, 0xFF0078D4, 0xFF107C10, 0xFFD83B01,
        0xFF5C2D91, 0xFF00B7C3, 0xFFB4009E, 0xFF795548,
        0xFFE3008C, 0xFF0099B5, 0xFF7A7A7A, 0xFF4A6FA5,
    )

    /** @return number of tasks imported */
    suspend fun import(csvDir: String): Int {
        val dir = File(csvDir)
        if (!dir.isDirectory) return 0
        var count = 0
        var colorIdx = 0
        dir.listFiles { _, name -> name.endsWith(".csv", ignoreCase = true) }?.forEach { file ->
            val records = parseCsv(file.readText())
            if (records.isEmpty()) return@forEach
            // 按首格是否为 Subject 识别表头（兼容 BOM）：
            // 无条件丢首行会把无表头 CSV 的第一条任务当成表头丢掉
            val firstCell = records[0].firstOrNull()?.trim()?.removePrefix("\uFEFF")
            val hasHeader = firstCell.equals("Subject", ignoreCase = true)
            val dataRecords = if (hasHeader) records.drop(1) else records
            // 空文件 / 只有表头：不创建列表（避免产生永远补不进数据的空列表）
            if (dataRecords.isEmpty()) return@forEach
            val listName = file.nameWithoutExtension
            // 同名未删除列表存在则复用并追加任务；不存在才新建
            val existing = listDao.getAll().firstOrNull { it.name == listName && it.deletionDate == null }
            val list = existing ?: TodoList(
                id = generateUuid(),
                name = listName,
                colorArgb = colors[colorIdx++ % colors.size],
                order = (listDao.getAll().filter { it.deletionDate == null }.maxOfOrNull { it.order } ?: -1) + 1,
                isHidden = false,
                modifiedAt = System.currentTimeMillis(),
            ).also { listDao.insert(it) }
            val currentTasks = taskDao.getByListId(list.id).filter { it.deletionDate == null }
            val existingTitles = currentTasks.map { it.title }.toMutableSet()
            var nextOrder = (currentTasks.maxOfOrNull { it.order } ?: -1) + 1
            dataRecords.forEach { parts ->
                if (parts.size < 8) return@forEach
                val subject = parts[0].trim()
                if (subject.isBlank()) return@forEach
                if (subject in existingTitles) return@forEach
                val startDate = parts[1].trim()
                val dueDate = parts[2].trim()
                val status = parts[3].trim()
                val dateCompleted = parts[4].trim()
                val priority = parts[5].trim()
                val body = parts[7].trim()
                val now = System.currentTimeMillis()
                val completed = status.equals("completed", ignoreCase = true)
                taskDao.insert(
                    Task(
                        id = generateUuid(),
                        listId = list.id,
                        title = subject,
                        note = body,
                        dueDate = parseDate(dueDate),
                        reminder = null,
                        priority = if (priority.equals("high", ignoreCase = true)) 1 else 0,
                        completed = completed,
                        completionDate = if (completed) parseDate(dateCompleted) ?: now else null,
                        createdAt = parseDate(startDate) ?: now,
                        modifiedAt = now,
                        order = nextOrder++,
                        deletionDate = null,
                    )
                )
                existingTitles.add(subject)
                count++
            }
        }
        return count
    }

    private fun parseDate(s: String): Long? = runCatching {
        if (s.isBlank()) return@runCatching null
        val parts = s.split("-")
        if (parts.size < 3) return@runCatching null
        val c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        c.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 0, 0, 0)
        c.set(java.util.Calendar.MILLISECOND, 0)
        c.timeInMillis
    }.getOrNull()

    private fun parseCsv(text: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        val current = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' -> {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i += 2
                        continue
                    } else {
                        inQuotes = false
                        i++
                        continue
                    }
                }
                !inQuotes && c == '"' -> {
                    inQuotes = true
                    i++
                    continue
                }
                !inQuotes && c == ',' -> {
                    current.add(field.toString())
                    field.clear()
                    i++
                    continue
                }
                !inQuotes && c == '\n' -> {
                    current.add(field.toString())
                    field.clear()
                    records.add(current.toList())
                    current.clear()
                    i++
                    continue
                }
                !inQuotes && c == '\r' -> {
                    i++
                    continue
                }
                else -> {
                    field.append(c)
                    i++
                    continue
                }
            }
        }
        if (field.isNotEmpty() || current.isNotEmpty()) {
            current.add(field.toString())
            records.add(current.toList())
        }
        return records
    }
}