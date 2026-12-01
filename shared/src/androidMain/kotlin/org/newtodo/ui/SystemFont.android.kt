package org.newtodo.ui

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

// 安卓端用系统 Typeface 实现自定义字体（与 PC 的"系统字体自选"对齐）
actual fun systemFontFamily(name: String?): FontFamily? {
    if (name.isNullOrBlank()) return null
    return runCatching { FontFamily(Typeface.create(name, Typeface.NORMAL)) }.getOrNull()
}

actual fun availableSystemFonts(): List<String> = listOf(
    "sans-serif",
    "sans-serif-light",
    "sans-serif-medium",
    "sans-serif-condensed",
    "sans-serif-black",
    "sans-serif-thin",
    "serif",
    "monospace",
    "cursive",
    "casual",
)