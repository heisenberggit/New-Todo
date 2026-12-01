package org.newtodo

import androidx.compose.runtime.mutableStateOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class SettingsData(
    val addNewTaskTop: Boolean = false,
    val starTasksTop: Boolean = false,
    val confirmBeforeDelete: Boolean = false,
    val hideEmptyLists: Boolean = false,
    val taskSort: String = "manual",
    val iconPath: String? = null,
    val fontFamily: String? = null,
    val fontScale: Float = 1f,
    val hoverEffect: String = "brighten",
    /** 全局主色，#RRGGBB；默认主题蓝 */
    val accentColor: String = "#0078D4",
    val syncUrl: String = "",
    val syncUsername: String = "",
    val syncPassword: String = "",
)

class SettingsStore(private val filePath: String) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(filePath)

    val data = mutableStateOf(load())

    private fun load(): SettingsData = runCatching {
        if (file.exists() && file.length() > 0) {
            json.decodeFromString<SettingsData>(file.readText())
        } else {
            SettingsData()
        }
    }.getOrDefault(SettingsData())

    fun update(transform: (SettingsData) -> SettingsData) {
        val next = transform(data.value)
        data.value = next
        runCatching {
            file.parentFile?.mkdirs()
            file.writeText(json.encodeToString(SettingsData.serializer(), next))
        }
    }
}