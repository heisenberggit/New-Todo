package org.newtodo.ui

import androidx.compose.ui.text.font.FontFamily

// 系统字体：按名称取 FontFamily（桌面用 AWT 字体，安卓暂回落默认）
expect fun systemFontFamily(name: String?): FontFamily?

// 当前系统可选字体列表（用于设置页下拉）
expect fun availableSystemFonts(): List<String>