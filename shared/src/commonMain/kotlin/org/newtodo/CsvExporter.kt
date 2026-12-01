package org.newtodo

import org.newtodo.data.TaskDao
import org.newtodo.data.TodoListDao
import java.io.File

/**
 * Exports the whole database to one CSV file per list (importable by common to-do apps
 * format). Each list becomes a file named after the list.
 */
class CsvExporter(
    private val listDao: TodoListDao,
    private val taskDao: TaskDao,
) {
    /** @return number of tasks exported */
    suspend fun export(csvDir: String): Int {
        val dir = File(csvDir)
        dir.mkdirs()
        val usedNames = mutableSetOf<String>()
        var count = 0
        listDao.getAll().forEach { list ->
            if (list.deletionDate != null) return@forEach
            val tasks = taskDao.getByListId(list.id).filter { it.deletionDate == null }
            if (tasks.isEmpty()) return@forEach
            var fileName = sanitizeFileName(list.name) + ".csv"
            if (usedNames.contains(fileName)) {
                fileName = sanitizeFileName(list.name) + "_" + list.id.take(4) + ".csv"
            }
            usedNames.add(fileName)
            val file = File(dir, fileName)
            val sb = StringBuilder()
            sb.append('\uFEFF')
            sb.append("Subject,Start Date,Due Date,Status,Date Completed,Priority,Categories,Body\n")
            tasks.forEach { task ->
                val status = if (task.completed) "Completed" else "Not Started"
                val priority = if (task.priority > 0) "High" else "Normal"
                val dateCompleted = if (task.completionDate != null) formatDate(task.completionDate) else ""
                val due = if (task.dueDate != null) formatDate(task.dueDate) else ""
                sb.append(csvEscape(task.title)).append(',')
                sb.append(formatDate(task.createdAt)).append(',')
                sb.append(due).append(',')
                sb.append(status).append(',')
                sb.append(dateCompleted).append(',')
                sb.append(priority).append(',')
                sb.append(',')
                sb.append(csvEscape(task.note)).append('\n')
                count++
            }
            // 原子写入：先写临时文件再重命名，避免中断留下损坏 CSV
            val tmp = File(dir, "$fileName.tmp")
            tmp.writeText(sb.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(sb.toString())
                tmp.delete()
            }
        }
        return count
    }

    private fun sanitizeFileName(name: String): String =
        name.replace("[\\/:*?\"<>|]".toRegex(), "_").ifBlank { "list" }

    private fun csvEscape(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    private fun formatDate(millis: Long): String {
        val c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        c.timeInMillis = millis
        val month = c.get(java.util.Calendar.MONTH) + 1
        val day = c.get(java.util.Calendar.DAY_OF_MONTH)
        val year = c.get(java.util.Calendar.YEAR)
        return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
    }
}