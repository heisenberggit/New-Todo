package org.newtodo

import androidx.compose.runtime.mutableStateOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/** 默认全局主色：色板第 5 项森林绿，与默认清单主题的绿色系保持一致 */
const val DEFAULT_ACCENT = "#107C10"

/** 旧版本默认主色，仅用于一次性迁移判断 */
private const val LEGACY_DEFAULT_ACCENT = "#0078D4"

@Serializable
data class SettingsData(
    val addNewTaskTop: Boolean = false,
    val starTasksTop: Boolean = false,
    val confirmBeforeDelete: Boolean = false,
    val hideEmptyLists: Boolean = false,
    val iconPath: String? = null,
    val fontFamily: String? = null,
    val fontScale: Float = 1f,
    val hoverEffect: String = "brighten",
    /** 全局主色，#RRGGBB；默认深绿 */
    val accentColor: String = DEFAULT_ACCENT,
    /** 全局界面风格：card = 默认风格（卡片 + 投影），plain = 企业简洁风格 */
    val uiStyle: String = "card",
    val syncUrl: String = "",
    val syncUsername: String = "",
    val syncPassword: String = "",
)

class SettingsStore(private val filePath: String) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(filePath)

    val data = mutableStateOf(load())

    private fun load(): SettingsData {
        val loaded = runCatching {
            if (file.exists() && file.length() > 0) {
                json.decodeFromString<SettingsData>(file.readText())
            } else {
                SettingsData()
            }
        }.getOrDefault(SettingsData())
        // 主色仍停留在旧版默认蓝时，升级为新的默认绿；
        // 用户手动选过其它颜色的保持不变，不会被覆盖
        if (loaded.accentColor.equals(LEGACY_DEFAULT_ACCENT, ignoreCase = true)) {
            val migrated = loaded.copy(accentColor = DEFAULT_ACCENT)
            runCatching {
                file.parentFile?.mkdirs()
                file.writeText(json.encodeToString(SettingsData.serializer(), migrated))
            }
            return migrated
        }
        return loaded
    }

    fun update(transform: (SettingsData) -> SettingsData) {
        val next = transform(data.value)
        data.value = next
        runCatching {
            file.parentFile?.mkdirs()
            file.writeText(json.encodeToString(SettingsData.serializer(), next))
        }
    }
}
