package org.newtodo.ui

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import java.awt.GraphicsEnvironment

actual fun systemFontFamily(name: String?): FontFamily? {
    if (name.isNullOrBlank()) return null
    return runCatching { FontFamily(Font(name)) }.getOrNull()
}

// 首次枚举 Windows 字体家族约 2 秒，进程内只做一次
private val systemFontNames: List<String> by lazy {
    runCatching {
        GraphicsEnvironment.getLocalGraphicsEnvironment().availableFontFamilyNames.toList().sorted()
    }.getOrDefault(emptyList())
}

actual fun availableSystemFonts(): List<String> = systemFontNames
