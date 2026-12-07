package org.newtodo.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Entity(tableName = "lists")
@Serializable
data class TodoList(
    @PrimaryKey @SerialName("uuid") val id: String,
    val name: String,
    val colorArgb: Long,
    val order: Int,
    val isHidden: Boolean,
    val deletionDate: Long? = null,
    val background: String? = null,
    val icon: String? = null,
    val pinned: Boolean = false,
    val themeId: String? = null,
    val archived: Boolean = false,
    /** 自定义主题的字体色；null 表示沿用预设主题或默认白字 */
    val textColor: Long? = null,
    val modifiedAt: Long = 0L,
)

@Entity(tableName = "tasks")
@Serializable
data class Task(
    @PrimaryKey val id: String,
    @SerialName("list") val listId: String,
    val title: String,
    val note: String,
    val dueDate: Long? = null,
    val reminder: Long? = null,
    val priority: Int,
    val completed: Boolean,
    val completionDate: Long? = null,
    val createdAt: Long,
    val modifiedAt: Long,
    val order: Int,
    val deletionDate: Long? = null,
)