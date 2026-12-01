package org.newtodo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------- 全局主色（由设置页「颜色主题」控制） ----------------
object AppAccent {
    /** 当前主色，#RRGGBB；写入 color 后所有读取 NewTodoColors.Primary / CorpPrimary 的地方自动重组 */
    var hex: String = "#0078D4"
        private set
    var color: Color by mutableStateOf(Color(0xFF0078D4))
        private set

    /** 主色的深一档版本：按钮 hover、PrimaryDark */
    val hover: Color get() = color.copy(red = color.red * 0.86f, green = color.green * 0.86f, blue = color.blue * 0.86f)
    val dark: Color get() = color.copy(red = color.red * 0.72f, green = color.green * 0.72f, blue = color.blue * 0.72f)
    /** 选中行底色：主色向白混合 88% */
    val tint: Color get() = Color(
        red = color.red + (1f - color.red) * 0.88f,
        green = color.green + (1f - color.green) * 0.88f,
        blue = color.blue + (1f - color.blue) * 0.88f,
        alpha = 1f,
    )

    private fun parse(text: String): Color? {
        val t = text.trim().removePrefix("#")
        if (t.length != 6) return null
        val v = t.toLongOrNull(16) ?: return null
        return Color(0xFF000000L or v)
    }

    /** 解析并应用；返回是否成功（格式非法时不改变当前主色） */
    fun apply(hexText: String): Boolean {
        val c = parse(hexText) ?: return false
        color = c
        hex = "#" + hexText.trim().removePrefix("#").uppercase()
        return true
    }
}

object NewTodoColors {
    // 默认主题蓝（现由 AppAccent 驱动，设置页可改）
    val Primary: Color get() = AppAccent.color
    val PrimaryDark: Color get() = AppAccent.dark
    // 背景
    val Background = Color(0xFFFFFFFF)
    val PageBackground = Color(0xFFF3F2F1)
    val CardBackground = Color(0xFFFFFFFF)
    val SidebarBackground = Color(0xFFFAF9F8)
    val SelectedBackground: Color get() = AppAccent.tint
    val HoverBackground = Color(0xFFF3F2F1)
    // 文字
    val TextPrimary = Color(0xFF1F1F1F)
    val TextSecondary = Color(0xFF605E5C)
    val TextCompleted = Color(0xFF6B6B6B)
    // 分隔线 / 边框
    val Divider = Color(0xFFEDEBE9)
    val CheckboxBorder = Color(0xFF8A8886)
    // 星标
    val Star = Color(0xFFBDBDBD)
    val StarActive = Color(0xFFF1B400)
    val White = Color(0xFFFFFFFF)
}

// ---------------- 间距 ----------------
object NewTodoSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
}

// ---------------- 圆角 ----------------
val CardRadius = 6.dp
val HeaderActionRadius = 8.dp

// ---------------- 字号 ----------------
val HeaderTitleSize = 28.sp
// 安卓任务页标题（参考图字形 75px ÷ 2.968 ÷ 0.8 ≈ 32sp Bold）
val HeaderTitleSizePhone = 32.sp
val TaskTextSize = 14.sp

// ---------------- 头部 / 卡片状态色 ----------------
// 纯色页卡片近白填充；壁纸页卡片 82% 半透明白（约 242,243,243，有轻微纹理透出）
// 纯色页卡片：90% 半透明白（在纯绿背景上呈现浅灰绿 ≈(234,243,239)，匹配 MS 卡片 (236,240,238)）
val CardFillSolid = Color(0xFFFFFFFF).copy(alpha = 0.9f)
val CardFillWallpaper = Color(0xFFFFFFFF).copy(alpha = 0.82f)
// 安卓任务卡片：行高 68dp、间距 3dp、文字 18sp、壁纸页不透明白
val CardGapPhone = 3.dp
val TaskTextSizePhone = 18.sp
val CardFillWallpaperPhone = Color(0xFFFFFFFF)

// ---------------- PC 端任务卡片：行高 52px、文字 14px、边距 20px、间距 3px ----------------
val CardHeightDesktop = 52.dp
val TaskTextSizeDesktop = 14.sp
val CardMarginHorizontal = 20.dp
val CardGap = 2.dp
// 头部垂直填充（目标头部 108px：2*vp + content(≈42) + 1 = 108 → vp≈33）
val HeaderVerticalPaddingDesktop = 33.dp
// PC 端汉堡抽屉
val DrawerWidth = 284.dp
// 底部添加框（独立卡片：纯色浅绿底 (207,229,219)，壁纸页 82% 半透明白）
val AddBoxHeight = 47.dp
// 底部添加框：90% 半透明白（与卡片一致，在纯绿背景上呈现浅灰绿）
val AddBoxFillSolid = Color(0xFFFFFFFF).copy(alpha = 0.9f)
val AddBoxFillWallpaper = CardFillWallpaper

// ---------------- 已完成胶囊 ----------------
val PillHeight = 31.dp
val PillFillSolid = Color(0xFFFFFFFF).copy(alpha = 0.16f)
val PillFillWallpaper = Color(0xFF000000).copy(alpha = 0.42f)
val PillTextSolid = Color(0xFF000000).copy(alpha = 0.85f)
val PillTextWallpaper = Color(0xFFFFFFFF)

// ---------------- 列表 accent 显示映射（逐步补全） ----------------
// Work 绿：#1E7145 显示时提亮为 #2C855F，保证深色主题下的对比度
fun displayAccent(colorArgb: Long): Long = when (colorArgb) {
    0xFF1E7145L -> 0xFF2C855FL
    else -> colorArgb
}

// 纯色页任务区垂直渐变：(236,240,238) → (241,247,244)，
// 即对 accent 向白混合约 90% → 95%（diff 热力图 2026-11-26 确认）
val GradientAccentTopMix = 0.9f
val GradientAccentBottomMix = 0.95f
// 头部下方 1px 分隔线（深色/壁纸头部用白色半透明）
val HeaderDivider = Color(0xFFFFFFFF).copy(alpha = 0.22f)
// 壁纸页顶部压暗层
val HeaderOverlay = Color(0xFF000000).copy(alpha = 0.14f)
// 未勾选圆圈 / 未星标
val IconInactive = Color(0xFF767676)