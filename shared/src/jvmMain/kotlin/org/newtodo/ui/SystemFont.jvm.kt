package org.newtodo.ui

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import java.awt.GraphicsEnvironment

actual fun systemFontFamily(name: String?): FontFamily? {
    if (name.isNullOrBlank()) return null
    return runCatching { FontFamily(Font(name)) }.getOrNull()
}

actual fun availableSystemFonts(): List<String> = runCatching {
    GraphicsEnvironment.getLocalGraphicsEnvironment().availableFontFamilyNames.toList().sorted()
}.getOrDefault(emptyList())