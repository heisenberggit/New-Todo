package org.newtodo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday

import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.KeyboardArrowDown

import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert

import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Typography
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.DpSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned

import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.TimeSource
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.newtodo.ListThemes
import org.newtodo.NewTodoViewModel
import org.newtodo.SystemBackHandler
import org.newtodo.isDesktopPlatform
import org.newtodo.resolveListTheme
import org.newtodo.data.Task
import org.newtodo.data.TodoList
import org.newtodo.onCsvWorkFinished
import org.newtodo.pickCsvFolder
import org.newtodo.resources.Res
import org.newtodo.resources.app_icon
// 30 张壁纸（含面板用缩略图 photo_wNN_thumb）统一由通配导入
import org.newtodo.resources.*

private val ListIcons = listOf(
    "📋", "✅", "🏠", "💼", "🛒", "🎯", "🎉", "📚",
    "🍎", "✈️", "💡", "⭐", "🔥", "❤️", "🏆", "📝",
)

private data class ListBackground(
    val id: String,
    val name: String,
    val fabColor: Long,
    val photo: DrawableResource,
    // 面板缩略图（480×300）：面板里 39 个 30dp 格子若都直接用 2560×1600 原图解码，
    // 峰值内存会到数百 MB；缩略图全量解码仅约 22MB
    val thumb: DrawableResource = photo,
)

// 全部壁纸均为 Unsplash License 素材（经 Picsum 分发），可免费商用与分发。
// 原先随微软 To Do 客户端附带的 9 张背景图已于 2026-12-01 移出仓库，见 CREDITS.md。
private val ListBackgrounds = listOf(
    // 规格：2560×1600 / JPG / sRGB / 120–750KB
    ListBackground("photo_w01", "雾湖", 0xFF87ABD3, Res.drawable.photo_w01, Res.drawable.photo_w01_thumb),
    ListBackground("photo_w02", "深海平线", 0xFF294FB3, Res.drawable.photo_w02, Res.drawable.photo_w02_thumb),
    ListBackground("photo_w03", "碧海", 0xFF749FB7, Res.drawable.photo_w03, Res.drawable.photo_w03_thumb),
    ListBackground("photo_w04", "浪纹", 0xFF5C6B79, Res.drawable.photo_w04, Res.drawable.photo_w04_thumb),
    ListBackground("photo_w05", "海蚀洞", 0xFF42656F, Res.drawable.photo_w05, Res.drawable.photo_w05_thumb),
    ListBackground("photo_w06", "悬崖海岸", 0xFF5E7982, Res.drawable.photo_w06, Res.drawable.photo_w06_thumb),
    ListBackground("photo_w07", "落日栈桥", 0xFFA99372, Res.drawable.photo_w07, Res.drawable.photo_w07_thumb),
    ListBackground("photo_w08", "暮色海平", 0xFFB2A7A4, Res.drawable.photo_w08, Res.drawable.photo_w08_thumb),
    ListBackground("photo_w09", "红沙丘", 0xFFA08973, Res.drawable.photo_w09, Res.drawable.photo_w09_thumb),
    ListBackground("photo_w10", "湿地", 0xFF5F7C69, Res.drawable.photo_w10, Res.drawable.photo_w10_thumb),
    ListBackground("photo_w11", "荒漠公路", 0xFF898B77, Res.drawable.photo_w11, Res.drawable.photo_w11_thumb),
    ListBackground("photo_w12", "浅滩", 0xFFEBC6A8, Res.drawable.photo_w12, Res.drawable.photo_w12_thumb),
    ListBackground("photo_w13", "雪山", 0xFF4D647C, Res.drawable.photo_w13, Res.drawable.photo_w13_thumb),
    ListBackground("photo_w14", "湖畔云山", 0xFF806E61, Res.drawable.photo_w14, Res.drawable.photo_w14_thumb),
    ListBackground("photo_w15", "浪花", 0xFF58867F, Res.drawable.photo_w15, Res.drawable.photo_w15_thumb),
    ListBackground("photo_w16", "远山雾", 0xFF627DAA, Res.drawable.photo_w16, Res.drawable.photo_w16_thumb),
    ListBackground("photo_w17", "峡湾", 0xFF8392A4, Res.drawable.photo_w17, Res.drawable.photo_w17_thumb),
    ListBackground("photo_w18", "云山", 0xFF709AAB, Res.drawable.photo_w18, Res.drawable.photo_w18_thumb),
    ListBackground("photo_w19", "雪谷", 0xFF647178, Res.drawable.photo_w19, Res.drawable.photo_w19_thumb),
    ListBackground("photo_w20", "云雾林", 0xFF8C9194, Res.drawable.photo_w20, Res.drawable.photo_w20_thumb),
    ListBackground("photo_w21", "竹林", 0xFF5B705A, Res.drawable.photo_w21, Res.drawable.photo_w21_thumb),
    ListBackground("photo_w22", "露叶", 0xFF5C846B, Res.drawable.photo_w22, Res.drawable.photo_w22_thumb),
    ListBackground("photo_w23", "芦苇原野", 0xFF8A7A5E, Res.drawable.photo_w23, Res.drawable.photo_w23_thumb),
    ListBackground("photo_w24", "麦浪", 0xFF868B73, Res.drawable.photo_w24, Res.drawable.photo_w24_thumb),
    ListBackground("photo_w25", "草原云影", 0xFF688472, Res.drawable.photo_w25, Res.drawable.photo_w25_thumb),
    ListBackground("photo_w26", "彩流", 0xFF435156, Res.drawable.photo_w26, Res.drawable.photo_w26_thumb),
    ListBackground("photo_w27", "水纹", 0xFF4C7086, Res.drawable.photo_w27, Res.drawable.photo_w27_thumb),
    ListBackground("photo_w28", "荒野", 0xFFA68C6C, Res.drawable.photo_w28, Res.drawable.photo_w28_thumb),
    ListBackground("photo_w29", "峡江", 0xFF5C8CB1, Res.drawable.photo_w29, Res.drawable.photo_w29_thumb),
    ListBackground("photo_w30", "火烧云", 0xFFB57E60, Res.drawable.photo_w30, Res.drawable.photo_w30_thumb),
)

// 旧背景 id 迁移表：原微软客户端那 9 张图已移除，已有数据库里若仍存着旧 id，
// 映射到主题最接近的新图，避免用户列表背景突然变回纯色。
private val backgroundAliases = mapOf(
    "ocean" to "photo_w02",
    "sea" to "photo_w02",
    "city" to "photo_w06",
    "photo_beach" to "photo_w12",
    "photo_desert" to "photo_w09",
    "photo_fern" to "photo_w21",
    "photo_field" to "photo_w24",
    "photo_gradient" to "photo_w26",
    "photo_lighthouse" to "photo_w07",
    "photo_safari" to "photo_w28",
    "photo_sea" to "photo_w02",
    "photo_tv_tower" to "photo_w06",
)

private fun backgroundPhoto(id: String?): DrawableResource? {
    if (id == null) return null
    val normalized = backgroundAliases[id] ?: id
    return ListBackgrounds.find { it.id == normalized }?.photo
        ?: ListBackgrounds.find { it.id == "photo_$normalized" }?.photo
}

// 背景统一入口：custom: 前缀为用户自定义图片（文件路径），其余为内置壁纸资源
@Composable
private fun backgroundPainter(background: String?): Painter? {
    if (background == null) return null
    if (background.startsWith("custom:")) {
        val path = background.removePrefix("custom:")
        val bitmap = remember(path) { fileImagePainter(path) } ?: return null
        return BitmapPainter(bitmap)
    }
    val res = backgroundPhoto(background) ?: return null
    return painterResource(res)
}

// 应用图标：设置里选了自定义图标就用它，否则用内置 app_icon
@Composable
private fun appLogoPainter(viewModel: NewTodoViewModel): Painter {
    val iconPath = viewModel.settings.data.value.iconPath
    if (!iconPath.isNullOrBlank()) {
        val bitmap = remember(iconPath) { fileImagePainter(iconPath) }
        if (bitmap != null) return BitmapPainter(bitmap)
    }
    return painterResource(Res.drawable.app_icon)
}

// 表情码点判定：覆盖常用 emoji 区段（含 ⭐2B50、⏰23F0、⏳23F3、©®™ 等旧区段，
// 应用自带表情池里就有 ⭐⏰⏳，此前漏判导致名字内嵌它们时图标位不识别）
private fun isEmojiCodePoint(cp: Int): Boolean =
    cp >= 0x1F000 ||
        cp in 0x2600..0x27BF ||
        cp in 0x2190..0x21FF ||
        cp in 0x2300..0x23FF ||
        cp in 0x2B00..0x2BFF ||
        cp in 0x25AA..0x25FE ||
        cp in 0x2934..0x2935 ||
        cp in 0x3030..0x303D ||
        cp == 0x3297 || cp == 0x3299 ||
        cp == 0x00A9 || cp == 0x00AE || cp == 0x2122 || cp == 0x2139 ||
        cp == 0x203C || cp == 0x2049 || cp == 0x24C2

// 取名字开头的完整 emoji 簇：含变体选择符 FE0F、肤色修饰、ZWJ 组合（👨‍👩‍👧）与旗帜双码点，
// 避免只剥第一个码点留下残段
private fun leadingEmoji(name: String): String? {
    if (name.isEmpty()) return null
    val cp = name.codePointAt(0)
    if (!isEmojiCodePoint(cp)) return null
    var end = Character.charCount(cp)
    // 旗帜：两个区域指示符成对
    if (cp in 0x1F1E6..0x1F1FF && end < name.length) {
        val next = name.codePointAt(end)
        if (next in 0x1F1E6..0x1F1FF) end += Character.charCount(next)
    }
    while (end < name.length) {
        val next = name.codePointAt(end)
        when {
            next == 0xFE0F || next == 0xFE0E || next == 0x20E3 || next in 0x1F3FB..0x1F3FF ->
                end += Character.charCount(next)
            next == 0x200D && end + 1 < name.length -> {
                val after = name.codePointAt(end + 1)
                if (isEmojiCodePoint(after)) end += 1 + Character.charCount(after) else break
            }
            else -> break
        }
    }
    return name.substring(0, end)
}

// bug 1 修复：列表名首字符已是 emoji 时，图标位用该 emoji，名字里不再重复显示
private fun nameWithoutLeadingEmoji(name: String): String {
    val e = leadingEmoji(name) ?: return name
    return name.removePrefix(e).trim()
}

// 历史数据里改过图标的列表，名字开头可能还压着一串旧表情（如 "❄️🍓❤️"）。
// 显示时统一把这串全剥掉，图标位只取第一簇，行内才不会再冒出「旧表情」
private fun allLeadingEmoji(name: String): String {
    var rest = name
    val out = StringBuilder()
    while (true) {
        val e = leadingEmoji(rest) ?: break
        out.append(e)
        rest = rest.removePrefix(e).trimStart()
        if (rest.isEmpty()) break
    }
    return out.toString()
}

private fun listNameText(list: TodoList): String {
    val all = allLeadingEmoji(list.name)
    if (all.isEmpty()) return list.name
    return list.name.removePrefix(all).trim()
}

private fun listIconText(list: TodoList): String? {
    val raw = list.icon ?: leadingEmoji(list.name) ?: return null
    // icon 也可能存了多簇（老版本选择器），只取第一簇，避免撑破图标格
    return leadingEmoji(raw) ?: raw
}

@Composable
fun NewTodoApp(viewModel: NewTodoViewModel) {
    val settings = viewModel.settings.data.value
    // 全局主色：与设置同步（首帧即生效，避免启动闪旧色）
    if (AppAccent.hex != settings.accentColor) {
        AppAccent.apply(settings.accentColor)
    }
    // 全局界面风格：与设置同步，首帧即生效
    if (AppStyle.mode.id != settings.uiStyle) {
        AppStyle.apply(settings.uiStyle)
    }
    val baseDensity = LocalDensity.current
    val fontFamily = settings.fontFamily?.let { systemFontFamily(it) }
    val typography = if (fontFamily != null) {
        val base = Typography()
        base.copy(
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        )
    } else {
        Typography()
    }
    CompositionLocalProvider(
        LocalDensity provides Density(baseDensity.density, settings.fontScale.coerceIn(0.8f, 1.4f)),
    ) {
        MaterialTheme(colorScheme = lightColorScheme(primary = NewTodoColors.Primary), typography = typography) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().background(NewTodoColors.Background),
        ) {
            val narrow = maxWidth < 600.dp
            if (!viewModel.isLoaded.value) {
                // 首次加载完成前保持统一底色，避免先渲染 null 列表的空壳任务区（启动闪空白）
                Box(Modifier.fillMaxSize().background(NewTodoColors.PageBackground))
            } else if (narrow) {
                NarrowRoot(viewModel)
            } else {
                WideRoot(viewModel)
            }
            ThemeAssetsWarmUp()
        }
    }
    }
}

// ---------------- 主题面板资源预热 ----------------
// 主题面板里的背景缩略图（480×300）用 painterResource 首次组合时才解码，
// 导致每次启动后第一次打开面板卡顿。这里在首帧后空闲 600ms 开始，每隔 60ms
// 于后台逐张解码（Compose 资源缓存按 env+path 复用），面板打开时直接命中缓存。
// 只预热缩略图：39 张全量约 22MB；若预热 2560×1600 原图，峰值会到数百 MB。
@Composable
private fun ThemeAssetsWarmUp() {
    var warmCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        kotlinx.coroutines.delay(600)
        while (warmCount < ListBackgrounds.size) {
            warmCount++
            kotlinx.coroutines.delay(60)
        }
    }
    ListBackgrounds.take(warmCount).forEach { bg -> painterResource(bg.thumb) }
}

// ---------------- 宽屏（桌面 / 平板横屏）：双栏 ----------------

@Composable
private fun WideRoot(viewModel: NewTodoViewModel) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    SystemBackHandler(enabled = showSettings) { showSettings = false }
    if (showSettings) {
        SettingsPage(viewModel = viewModel, onBack = { showSettings = false })
        return
    }
    ApplySystemBarIcons(darkBackground = false)
    Row(modifier = Modifier.fillMaxSize().background(NewTodoColors.Background)) {
        Sidebar(viewModel = viewModel, onOpenSettings = { showSettings = true })
        // 极简扁平风格：侧栏与内容区之间用一条 1px 黑线划分，不再靠底色差异
        if (AppStyle.isSkin) {
            Box(Modifier.width(1.dp).fillMaxHeight().background(AppStyle.hairline))
        }
        MainContent(viewModel = viewModel, onOpenSettings = { showSettings = true })
    }
}

// ---------------- 窄屏（手机竖屏）：单栏导航 ----------------

@Composable
private fun NarrowRoot(viewModel: NewTodoViewModel) {
    val selectedId = viewModel.selectedListId.value
    var showTaskPage by rememberSaveable { mutableStateOf(isDesktopPlatform) }
    var taskDetailId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    SystemBackHandler(enabled = showSettings || taskDetailId != null || showTaskPage) {
        when {
            showSettings -> showSettings = false
            taskDetailId != null -> taskDetailId = null
            showTaskPage -> showTaskPage = false
        }
    }

    if (showSettings) {
        SettingsPage(viewModel = viewModel, onBack = { showSettings = false })
        return
    }

    val detailTask = taskDetailId?.let { id -> viewModel.tasks.find { it.id == id } }
    if (detailTask != null) {
        val list = viewModel.lists.value.find { it.id == selectedId }
        TaskDetailPage(
            viewModel = viewModel,
            task = detailTask,
            onBack = { taskDetailId = null },
        )
    } else if (showTaskPage && selectedId != null) {
        val list = viewModel.lists.value.find { it.id == selectedId }
        TaskPage(
            viewModel = viewModel,
            list = list,
            onBack = { showTaskPage = false },
            onOpenTask = { taskDetailId = it },
            onOpenSettings = { showSettings = true },
        )
    } else {
        ListPage(
            viewModel = viewModel,
            onOpenList = { id ->
                viewModel.selectList(id)
                showTaskPage = true
            },
            onOpenSettings = { showSettings = true },
        )
    }
}

@Composable
private fun ListPage(viewModel: NewTodoViewModel, onOpenList: (String) -> Unit, onOpenSettings: () -> Unit) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var emojiTargetId by remember { mutableStateOf<String?>(null) }
    val hideEmpty = viewModel.settings.data.value.hideEmptyLists

    // 列表页是浅色底，系统栏用深色图标
    ApplySystemBarIcons(darkBackground = false)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NewTodoColors.Background)
            // 背景铺满整屏，内容避开状态栏与导航栏
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        if (isDesktopPlatform) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 列表页左上角的汉堡：28dp 方块、8dp 圆角，悬停压深一档（8% 太淡，与行内表情块同一档）
                val hamburgerInteraction = remember { MutableInteractionSource() }
                val hamburgerHovered by hamburgerInteraction.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (hamburgerHovered) AppStyle.hoverFillStrong else Color.Transparent)
                        .hoverable(hamburgerInteraction)
                        .clickable(
                            interactionSource = hamburgerInteraction,
                            indication = null,
                        ) { onOpenSettings() }
                        .testTag("list_hamburger"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "菜单",
                        tint = NewTodoColors.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = appLogoPainter(viewModel),
                    contentDescription = "应用图标",
                    modifier = Modifier.size(20.dp).testTag("app_icon"),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "New Todo",
                    fontSize = AppFont.Title,
                    fontWeight = FontWeight.Bold,
                    color = NewTodoColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).testTag("app_title"),
                )
                HeaderActionButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = NewTodoColors.TextSecondary,
                    onClick = { onOpenSettings() },
                    tag = "settings_entry",
                )
            }
            // 搜索框三处（列表页 / 抽屉 / 侧栏）同一套：inputFill 底 + 1dp 描边 + hover 加深
            val listSearchInteraction = remember { MutableInteractionSource() }
            val listSearchHovered by listSearchInteraction.collectIsHoveredAsState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(36.dp)
                    .background(
                        if (listSearchHovered) AppStyle.hoverFill else AppStyle.inputFill,
                        RoundedCornerShape(AppStyle.radius(4.dp)),
                    )
                    .hoverable(listSearchInteraction)
                    .border(
                        1.dp,
                        if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                        RoundedCornerShape(AppStyle.radius(4.dp)),
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = AppFont.Caption, color = NewTodoColors.TextPrimary),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text("搜索", fontSize = AppFont.Caption, color = NewTodoColors.TextSecondary)
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            HeaderBar(
                title = "New Todo",
                backgroundColor = NewTodoColors.Background,
                titleColor = NewTodoColors.TextPrimary,
                titleTag = "app_title",
                titleSize = if (isDesktopPlatform) HeaderTitleSize else PhonePageTitleSize,
                leading = {
                    Image(
                        painter = appLogoPainter(viewModel),
                        contentDescription = "应用图标",
                        modifier = Modifier.size(40.dp).testTag("app_icon"),
                    )
                },
            ) {
                HeaderActionButton(
                    icon = Icons.Default.Search,
                    contentDescription = "搜索",
                    tint = NewTodoColors.TextSecondary,
                    onClick = {
                        showSearch = !showSearch
                        if (!showSearch) searchQuery = ""
                    },
                )
                HeaderActionButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = NewTodoColors.TextSecondary,
                    onClick = { onOpenSettings() },
                    tag = "settings_entry",
                )
            }

            if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("搜索列表") },
                    shape = RoundedCornerShape(AppStyle.radius(8.dp)),
                    colors = if (AppStyle.isSkin) OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NewTodoColors.Primary,
                        unfocusedBorderColor = NewTodoColors.Primary,
                        focusedLabelColor = NewTodoColors.Primary,
                        unfocusedLabelColor = NewTodoColors.Primary,
                        cursorColor = NewTodoColors.Primary,
                    ) else OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(if (AppStyle.isSkin) AppStyle.hairline else NewTodoColors.Divider))

        val visible = viewModel.lists.value.filter { list ->
            !list.isHidden &&
                (!hideEmpty || (viewModel.listTaskCounts.value[list.id] ?: 0) > 0) &&
                (searchQuery.isBlank() ||
                list.name.contains(searchQuery, ignoreCase = true) ||
                viewModel.allTasks.value.any { it.listId == list.id && it.title.contains(searchQuery, ignoreCase = true) })
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (visible.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = if (viewModel.lists.value.isEmpty()) Icons.Default.Menu else Icons.Default.Search,
                            contentDescription = null,
                            tint = NewTodoColors.Divider,
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (viewModel.lists.value.isEmpty()) "还没有列表，点击下方「新建列表」开始" else "没有匹配的列表",
                            fontSize = AppFont.Body,
                            color = NewTodoColors.TextSecondary,
                        )
                    }
                }
            } else {
                itemsIndexed(visible, key = { _, item -> item.id }) { index, list ->
                    val count = viewModel.listTaskCounts.value[list.id] ?: 0
                    ListRow(
                        list = list,
                        count = count,
                        index = index,
                        listSize = visible.size,
                        onClick = { onOpenList(list.id) },
                        onReorder = { from, to ->
                            if (from in visible.indices && to in visible.indices) {
                                val ids = visible.map { it.id }.toMutableList()
                                ids.add(to, ids.removeAt(from))
                                viewModel.applyListDisplayOrder(ids)
                            }
                        },
                        onPickEmoji = { emojiTargetId = list.id },
                    )
                }
            }
        }


        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(if (AppStyle.isSkin) AppStyle.hairline else NewTodoColors.Divider))
        // 与侧栏/抽屉同一条底栏：44dp 高、16dp 边距、整行悬停变深
        val addListInteraction = remember { MutableInteractionSource() }
        val addListHovered by addListInteraction.collectIsHoveredAsState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isDesktopPlatform) 44.dp else PhoneBottomBarHeight)
                .background(if (addListHovered) AppStyle.hoverFillStrong else Color.Transparent)
                .hoverable(addListInteraction)
                .clickable(
                    interactionSource = addListInteraction,
                    indication = null,
                ) { viewModel.addList("新列表") }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(if (isDesktopPlatform) 26.dp else 32.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (addListHovered) AppStyle.hoverText else NewTodoColors.TextPrimary,
                    modifier = Modifier.size(if (isDesktopPlatform) 20.dp else 22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "新建列表",
                fontSize = if (isDesktopPlatform) AppFont.Caption else PhoneListNameSize,
                color = if (addListHovered) AppStyle.hoverText else NewTodoColors.TextPrimary,
            )
        }
    }

    val emojiTarget = emojiTargetId
    SystemBackHandler(enabled = emojiTarget != null) { emojiTargetId = null }
    EmojiPickerDialog(
        visible = emojiTarget != null,
        onDismiss = { emojiTargetId = null },
        onPick = { emoji ->
            emojiTarget?.let { viewModel.setListIcon(it, emoji) }
            emojiTargetId = null
        },
        onClear = {
            emojiTarget?.let { viewModel.setListIcon(it, null) }
            emojiTargetId = null
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListRow(
    list: TodoList,
    count: Int,
    index: Int,
    listSize: Int,
    onClick: () -> Unit,
    onReorder: (Int, Int) -> Unit,
    onPickEmoji: () -> Unit = {},
    // 与侧栏、抽屉同一套标尺：名字 Body、计数 Caption、表情 16sp，行高同为 36dp
    nameSize: TextUnit = AppFont.Body,
    countSize: TextUnit = AppFont.Caption,
    emojiSize: TextUnit = 16.sp,
) {
    var dragOffset by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val rowHeight = if (isDesktopPlatform) 36.dp else PhoneNavRowHeight
    val actualNameSize = if (isDesktopPlatform) nameSize else PhoneListNameSize
    // 行是固定高，落点直接用同一个值换算；不要再从布局回调里取，取不到就会退化成 1px 一格
    val itemHeightPx = with(LocalDensity.current) { rowHeight.toPx() }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // 手势必须挂在「不会一起平移」的这一层：graphicsLayer 的 translation 会参与指针坐标换算，
            // 手势若在平移层内侧，鼠标位移会被行自身位移抵掉，跟着跟着就一顿一顿
            .rowDragGesture(
                // index 必须进 key：LazyColumn 复用时如果不重启手势，拖动结束读到的还是旧行号
                key = list.id to index,
                onStart = {
                    dragging = true
                    dragOffset = 0f
                },
                onDrag = { dy -> dragOffset += dy },
                onEnd = {
                    val to = (index + (dragOffset / itemHeightPx).roundToInt()).coerceIn(0, listSize - 1)
                    dragging = false
                    dragOffset = 0f
                    if (to != index) onReorder(index, to)
                },
                onCancel = {
                    dragging = false
                    dragOffset = 0f
                },
            )
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = if (dragging) dragOffset else 0f },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight)
                // 拖动时不再跟 hover 走：行跟着鼠标移动会让 hover 反复进出，底色一闪一闪像在抖
                .background(if (hovered && !dragging) AppStyle.hoverFill else Color.Transparent)
                .hoverable(interaction)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                ) { onClick() }
                .padding(horizontal = 16.dp)
                .testTag("list_row_${list.id}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconText = listIconText(list)
            // 图标块与侧栏/抽屉同一套：28dp 方框、8dp 圆角、悬停加深一档，点它换表情
            // 手机端放大到 32dp（To Do 列表行图标更大，28dp 在 52dp 行里偏小）
            val iconInteraction = remember { MutableInteractionSource() }
            val iconHovered by iconInteraction.collectIsHoveredAsState()
            val iconBoxSize = if (isDesktopPlatform) 28.dp else 32.dp
            val iconBoxModifier = Modifier
                .size(iconBoxSize)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    // 只认「鼠标真的压在这一格上」：整行 hover 不再给这一格垫色，
                    // 否则行底一层 + 格子一层，表情块会显出双层 hover
                    if (iconHovered) AppStyle.hoverFillStrong else Color.Transparent,
                )
                .hoverable(iconInteraction)
                .clickable(
                    interactionSource = iconInteraction,
                    indication = null,
                ) { onPickEmoji() }
            if (iconText != null) {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = if (isDesktopPlatform) emojiSize else 18.sp)
                }
            } else {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color(list.colorArgb),
                        modifier = Modifier.size(if (isDesktopPlatform) 20.dp else 22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = listNameText(list),
                fontSize = actualNameSize,
                color = NewTodoColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count > 0) {
                Text(text = "$count", fontSize = countSize, color = NewTodoColors.TextSecondary)
            }
        }
    }
}

// ---------------- 侧栏列表：拖拽共享状态 + 增强行（hover/右键/让位） ----------------

/**
 * 行级「按住一会再拖」的手势。
 *
 * 不用 detectDragGesturesAfterLongPress：它要等系统 longPressTimeout（桌面端给到 1s），
 * 按住半秒毫无反馈，手感上就是「长按没反应」。这里自己定 350ms：
 * 时间一到立刻进入拖拽状态（不依赖「必须先动一下」才有事件），进入后 consume 掉移动，
 * 父级滚动容器就不会一边拖一边滚。
 *
 * 长按期间移动超过 2 倍 slop 就放弃，交还给点击 / 滚动。
 */
private const val RowLongPressMillis = 350L

private suspend fun AwaitPointerEventScope.awaitRowDrag(
    onStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
) {
    val down = awaitFirstDown(requireUnconsumed = false)
    val startY = down.position.y
    var longPressed = false
    try {
        withTimeout(RowLongPressMillis) {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: return@withTimeout
                if (!change.pressed) return@withTimeout
                // 长按期间大幅移动：这多半是想滚列表，交还出去
                if (abs(change.position.y - startY) > viewConfiguration.touchSlop * 2f) return@withTimeout
            }
        }
    } catch (_: PointerEventTimeoutCancellationException) {
        longPressed = true
    } catch (_: CancellationException) {
        longPressed = true
    }
    if (!longPressed) {
        onCancel()
        return
    }
    onStart()
    var lastY = startY
    while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.firstOrNull { it.id == down.id } ?: break
        change.consume()
        if (!change.pressed) break
        val dy = change.position.y - lastY
        lastY = change.position.y
        if (dy != 0f) onDrag(dy)
    }
    onEnd()
}

fun Modifier.rowDragGesture(
    key: Any?,
    onStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
): Modifier = this.pointerInput(key) {
    awaitEachGesture {
        awaitRowDrag(onStart, onDrag, onEnd, onCancel)
    }
}

private class NavListDragState {
    var fromIndex by mutableStateOf(-1)
    var offset by mutableStateOf(0f)

}

/**
 * 任务列表的拖拽共享状态：让「别的卡片实时让位」成为可能。
 * 侧栏行早就有这套（NavListDragState），任务卡一直只是自己跟着鼠标走，
 * 松手后列表才重排，看上去就是「拖动过程中别人不动」。
 */
private class TaskDragState {
    var fromIndex by mutableStateOf(-1)
    var fromId by mutableStateOf<String?>(null)
    var offset by mutableStateOf(0f)

    fun reset() {
        fromIndex = -1
        fromId = null
        offset = 0f
    }
}

private val NavListRowHeight = 36.dp

// 表情池：只存 Unicode 码点（不打包任何表情图片，字形由系统字体绘制 → 无版权问题）。
// 全部为 Unicode ≤ 9.0（2017）码点，minSdk 26（安卓 8）自带的 Noto Color Emoji 均可渲染，
// 不会出现方块；新增时请勿引入 Unicode 11+ 的新表情（如 🥳🥺🫨），老安卓机会显示不出来。
private val EmojiPalette = listOf(
    "😀","😃","😄","😁","😆","😅","😂","🤣",
    "🙂","😉","😊","😍","🤩","😘","😋","😜",
    "🐶","🐱","🐭","🐹","🐰","🦊","🐻","🐼",
    "🐨","🐯","🦁","🐮","🐷","🐸","🐵","🐔",
    "🍎","🍊","🍋","🍇","🍓","🍒","🍑","🍍",
    "⚽","🏀","🏈","⚾","🎾","🏐","🎱","🏓",
    "📚","✏️","💡","🎯","🎨","🎵","🎮","🎁",
    "❤️","💛","💚","💙","💜","⭐","🌟","🔥",
    // 手势与人物
    "👍","👎","👌","✌️","👏","🙏","💪","🤝","🙋","🙌",
    // 表情补充
    "😎","😏","😔","😴","😷","🤗","🤔","🤓","🙄","😱",
    // 自然与天气
    "☀️","⛅","☔","❄️","🌈","🌙","🌸","🌼","🌻","🌲","🌵","🍁","⚡","🌊",
    // 食物与饮品
    "🍕","🍔","🍟","🌮","🍜","🍱","🍦","🍩","🍪","🍉","🍅","☕","🍵","🍺",
    // 出行与地点
    "🚀","✈️","🚗","🚕","🚌","🚢","🏠","🏢","🏥","🏫","⛽","🏆","🎿","🗺️",
    // 常用物品
    "🔑","🔒","📌","📎","📖","📝","📱","💻","⏰","⏳","📷","🎧","💰","💎","🔧",
    // 符号与标记
    "✅","❌","⚠️","❗","❓","➕","➖","🔔","🚩","🔺","🔻","⚪","⚫","♻️","✨","🎉","🎊","💬","🗑️","📊",
)

@Composable
private fun EmojiPickerDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
    onClear: () -> Unit,
) {
    if (!visible) return
    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = false, dismissOnClickOutside = false),
    ) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        val overlayAlpha by animateFloatAsState(
            targetValue = if (shown) 1f else 0f,
            animationSpec = tween(160),
        )
        val panelOffset by animateDpAsState(
            targetValue = if (shown) 0.dp else 12.dp,
            animationSpec = tween(160),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (if (AppStyle.isSkin) AppStyle.dialogScrim else 0.4f) * overlayAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = panelOffset)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { },
                // 底色跟风格走：皮肤下用一级表面，默认风格保持原来的浅底
                color = if (AppStyle.isSkin) AppStyle.surface else NewTodoColors.Background,
                shape = RoundedCornerShape(topStart = AppStyle.sheetRadius, topEnd = AppStyle.sheetRadius),
                border = if (AppStyle.isSkin) BorderStroke(AppStyle.dialogBorderWidth, AppStyle.dialogBorderColor) else null,
                shadowElevation = AppStyle.dialogElevation,
            ) {
                Column(modifier = Modifier.padding(if (AppStyle.isSkin) 20.dp else 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "选择表情包",
                            fontSize = AppFont.Title,
                            fontWeight = FontWeight.SemiBold,
                            color = CorpText,
                            fontFamily = AppStyle.titleFontFamily,
                        )
                        Spacer(Modifier.weight(1f))
                        if (AppStyle.isSkin) {
                            CorpLinkButton("清除") { onClear() }
                        } else {
                            TextButton(onClick = onClear) {
                                Text("清除表情包", color = NewTodoColors.TextPrimary)
                            }
                        }
                    }
                    // 手机端 7 列：8 列 × 40dp 在 360dp 屏上正好顶满、贴不住边
                    val emojiRows = remember { EmojiPalette.chunked(if (isDesktopPlatform) 8 else 7) }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isDesktopPlatform) 320.dp else 360.dp),
                    ) {
                        items(emojiRows) { rowItems ->
                            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { emoji ->
                                    EmojiCell(emoji = emoji, onPick = onPick)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 表情格子：和菜单项共用同一套悬停语言（简洁只变色、柔和/自然轻微上浮）
@Composable
private fun EmojiCell(emoji: String, onPick: (String) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val lift by animateDpAsState(
        targetValue = if (hovered) AppStyle.hoverLift else 0.dp,
        animationSpec = tween(120),
    )
    Box(
        modifier = Modifier
            // 手机端格子 40dp（8 列在 360dp 屏上仍排得下），36dp 在触屏上偏挤
            .size(if (isDesktopPlatform) 36.dp else 40.dp)
            .offset(y = -lift)
            .clip(RoundedCornerShape(AppStyle.radius(6.dp)))
            .background(if (hovered) AppStyle.hoverFill else Color.Transparent)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null) { onPick(emoji) },
        contentAlignment = Alignment.Center,
    ) {
        // emoji 是图形不是文字排版，不跟随 AppFont 标尺
        Text(emoji, fontSize = if (isDesktopPlatform) 22.sp else 24.sp)
    }
}

@Composable
private fun NavListRow(
    list: TodoList,
    count: Int,
    index: Int,
    listSize: Int,
    isSelected: Boolean,
    dragState: NavListDragState,
    onClick: () -> Unit,
    onReorder: (Int, Int) -> Unit,
    onRename: () -> Unit,
    onPickEmoji: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    nameSize: TextUnit,
    countSize: TextUnit,
    emojiSize: TextUnit,
) {
    var menu by remember { mutableStateOf(false) }
    val itemHeightPx = with(LocalDensity.current) { NavListRowHeight.toPx() }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    val isDragging = dragState.fromIndex == index
    // 极简风格选中态：列表色浅底 + 黑字 + 左侧竖条，黑底白字只留给拖拽
    val rowSelected = AppStyle.isSkin && (isSelected || menu)
    val rowHovered = AppStyle.isSkin && hovered && !rowSelected && !isDragging
    val rowTint = Color(list.colorArgb)
    val targetIndex = if (dragState.fromIndex < 0) -1
        else (dragState.fromIndex + (dragState.offset / itemHeightPx).roundToInt()).coerceIn(0, listSize - 1)

    val slotOffset = when {
        dragState.fromIndex < 0 || isDragging -> 0f
        dragState.fromIndex < index && index <= targetIndex -> -itemHeightPx
        dragState.fromIndex > index && index >= targetIndex -> itemHeightPx
        else -> 0f
    }
    val translateTarget = if (isDragging) dragState.offset else slotOffset
    val animatedTranslate by animateFloatAsState(
        targetValue = translateTarget,
        animationSpec = tween(durationMillis = if (isDragging) 0 else 150),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // 手势挂在平移层之外：graphicsLayer 的 translation 参与指针坐标换算，
            // 手势若在内侧，鼠标位移会被行自身位移抵掉，跟着跟着就一顿一顿
            .rowDragGesture(
                key = list.id to index,
                onStart = {
                    if (!list.pinned) {
                        dragState.fromIndex = index
                        dragState.offset = 0f
                    }
                },
                onDrag = { dy -> if (dragState.fromIndex >= 0) dragState.offset += dy },
                onEnd = {
                    val from = dragState.fromIndex
                    val to = (from + (dragState.offset / itemHeightPx).roundToInt())
                        .coerceIn(0, listSize - 1)
                    dragState.fromIndex = -1
                    dragState.offset = 0f
                    if (to != from && from >= 0) onReorder(from, to)
                },
                onCancel = {
                    dragState.fromIndex = -1
                    dragState.offset = 0f
                },
            )
            .zIndex(if (isDragging) 1f else 0f)
            // 拖动中直接用位移本身，不走动画：动画会给拖拽加一帧滞后，看着发飘
            .graphicsLayer {
                translationY = if (isDragging) dragState.offset else animatedTranslate
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(NavListRowHeight)
                .background(
                    when {
                        // 选中行的主题色必须垫到不透明侧栏底上：直接给 alpha 0.16 叠在白侧栏上会灰掉，
                        // 主题色本身的辨识度全丢（与 Sidebar 选中行同一套处理）
                        rowSelected -> mix(
                            AppStyle.sidebarBackground,
                            rowTint,
                            if (AppStyle.isOrganic) 0.20f else 0.14f,
                        )
                        rowHovered -> AppStyle.hoverFill
                        // 与宽屏侧栏选中行同色（主色浅底），不再另用一层灰
                        isSelected -> NewTodoColors.SelectedBackground
                        hovered || menu -> AppStyle.hoverFill
                        else -> Color.Transparent
                    },
                )
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) { onClick() }
                .pointerInput(list.id) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                menu = true
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
                .padding(horizontal = 16.dp)
                .testTag("nav_list_row_${list.id}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconText = listIconText(list)
            // 点这块可以换图标：单独给一块悬停底，和整行灰底叠出层次
            val iconInteraction = remember { MutableInteractionSource() }
            val iconHovered by iconInteraction.collectIsHoveredAsState()
            val iconBoxModifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    // 只认「鼠标真的压在这一格上」：整行 hover 不再给这一格垫色，
                    // 否则行底一层 + 格子一层，表情块会显出双层 hover
                    if (iconHovered) AppStyle.hoverFillStrong else Color.Transparent,
                )
                .hoverable(iconInteraction)
                .clickable(
                    interactionSource = iconInteraction,
                    indication = null,
                ) { onPickEmoji() }
            if (iconText != null) {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = if (isDesktopPlatform) emojiSize else 18.sp)
                }
            } else {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color(list.colorArgb),
                        modifier = Modifier.size(if (isDesktopPlatform) 20.dp else 22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = listNameText(list),
                fontSize = nameSize,
                fontWeight = if (rowSelected) FontWeight.SemiBold else null,
                color = NewTodoColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count > 0) {
                Text(
                    text = "$count",
                    fontSize = countSize,
                    color = NewTodoColors.TextSecondary,
                )
            }
        CorpMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    CorpMenuItem(text = "重命名") { menu = false; onRename() }
                    CorpMenuItem(text = if (list.pinned) "取消置顶" else "置顶") { menu = false; onTogglePin() }
                    CorpMenuItem(text = "复制列表") { menu = false; onDuplicate() }
                    CorpMenuItem(text = "归档") { menu = false; onArchive() }
                    CorpMenuDivider()
                    CorpMenuItem(text = "删除", destructive = true) { menu = false; onDelete() }
                }
        }
        // 选中标记：左侧主题色竖条
        if (rowSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(3.dp)
                    .background(rowTint),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskPage(
    viewModel: NewTodoViewModel,
    list: TodoList?,
    onBack: () -> Unit,
    onOpenTask: (String) -> Unit,
    onOpenSettings: () -> Unit = { },
) {
    val theme = resolveListTheme(list)
    val accent = theme?.let { Color(it.topColor) } ?: list?.let { Color(displayAccent(it.colorArgb)) } ?: NewTodoColors.Primary
    // 壁纸两种风格都保留；极简风格靠不透明白卡 + 黑边保证文字可读
    val photo = backgroundPainter(list?.background)
    // 只有深色的「纯色」主题才给系统标题栏上色（标题栏与深色底连成一片）；
    // 背景图、以及「纯色 + 字体」那一组浅底主题（isLight）一律交回系统默认，避免浅色页顶一条深色横条
    val tintCaption = theme != null && !theme.isLight
    LaunchedEffect(accent, photo, tintCaption) {
        WindowTint.update(accent, photo != null || !tintCaption)
    }
    val headerColor = when {
        photo != null -> NewTodoColors.White
        theme != null -> Color(theme.textColor)
        else -> NewTodoColors.White
    }
    // 背景色过渡：切换主题时平滑变色，避免一帧硬切闪烁
    val bgColor by animateColorAsState(
        targetValue = when {
            photo != null -> Color.Transparent
            theme != null -> if (theme.isLight) Color(theme.bottomColor) else Color(theme.topColor)
            else -> accent
        },
        animationSpec = tween(220),
    )
    val active = viewModel.tasks.filter { !it.completed }
    val done = viewModel.tasks.filter { it.completed }
    var showDone by rememberSaveable { mutableStateOf(false) }
    var moreMenu by rememberSaveable { mutableStateOf(false) }
    var planTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var moveTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDeleteTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var showRenameList by rememberSaveable { mutableStateOf(false) }
    var renameListText by rememberSaveable { mutableStateOf("") }
    var showThemePanel by rememberSaveable { mutableStateOf(false) }
    var showDeleteList by rememberSaveable { mutableStateOf(false) }
    var showEmojiPicker by rememberSaveable { mutableStateOf(false) }
    var sortMenu by rememberSaveable { mutableStateOf(false) }

    // 列表永远是自定义顺序（DB 的 order）；菜单里的排序只是「排一次」，不是持续模式
    val sortedActive = active
    var showDrawer by rememberSaveable { mutableStateOf(false) }
    // 两段列表各自的拖拽让位状态：进行中一段、已完成一段，索引互不干扰
    val activeDrag = remember { TaskDragState() }
    val doneDrag = remember { TaskDragState() }
    // 松手换位后让位状态不立刻清：等列表按新顺序真正重排了再清，邻居就不会「先弹回、再跳过去」
    val activeOrderKey = sortedActive.map { it.id }
    val doneOrderKey = done.map { it.id }
    LaunchedEffect(activeOrderKey) { activeDrag.reset() }
    LaunchedEffect(doneOrderKey) { doneDrag.reset() }

    // 壁纸页一律用浅色系统栏图标；纯色页按主题或主色的明暗决定
    val darkSystemBars = when {
        photo != null -> true
        theme != null -> !theme.isLight
        else -> accent.luminance() < 0.5f
    }
    ApplySystemBarIcons(darkBackground = darkSystemBars)

    Box(modifier = Modifier.fillMaxSize()) {
        if (photo != null) {
            Image(
                painter = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                // 整页（头部 + 任务区）统一跟随列表主题色，白卡在主题色底上浮起
                .background(SolidColor(if (photo != null) Color.Transparent else bgColor))
                // 背景图已铺满整屏，这里只让内容避开状态栏与导航栏
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)

            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 手机端返回键 44dp 触控盒自带 10dp 内缩，起点补 4dp 后图标仍落在 16dp
                        .padding(
                            start = if (isDesktopPlatform) 16.dp else 4.dp,
                            top = 8.dp,
                            end = 16.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isDesktopPlatform) {
                        // 任务页左上角汉堡：深色头部用白色提亮，浅色头部用灰底，两者都不发脏
                        val navHamburgerInteraction = remember { MutableInteractionSource() }
                        val navHamburgerHovered by navHamburgerInteraction.collectIsHoveredAsState()
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(HeaderActionRadius))
                                .background(
                                    when {
                                        !navHamburgerHovered -> Color.Transparent
                                        headerColor.luminance() > 0.5f -> Color.White.copy(alpha = 0.22f)
                                        else -> AppStyle.hoverFillStrong
                                    },
                                )
                                .hoverable(navHamburgerInteraction)
                                .clickable(
                                    interactionSource = navHamburgerInteraction,
                                    indication = null,
                                ) { showDrawer = true }
                                .testTag("nav_hamburger"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "列表",
                                tint = headerColor,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    } else {
                        val navBackInteraction = remember { MutableInteractionSource() }
                        val navBackHovered by navBackInteraction.collectIsHoveredAsState()
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                // 手机返回键 44dp（To Do 顶栏图标触控），桌面保持 30dp
                                .size(if (isDesktopPlatform) 30.dp else PhoneHeaderButton)
                                .clip(RoundedCornerShape(HeaderActionRadius))
                                .background(
                                    when {
                                        !navBackHovered -> Color.Transparent
                                        headerColor.luminance() > 0.5f -> Color.White.copy(alpha = 0.22f)
                                        else -> AppStyle.hoverFillStrong
                                    },
                                )
                                .hoverable(navBackInteraction)
                                .clickable(
                                    interactionSource = navBackInteraction,
                                    indication = null,
                                ) { onBack() },
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "返回",
                                tint = headerColor,
                                modifier = Modifier.size(if (isDesktopPlatform) 22.dp else 24.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 手机端表情/标题行：48dp 触控盒自带 12dp 内缩，起点补 4dp 后字形仍落在 16dp
                        .padding(
                            start = if (isDesktopPlatform) 16.dp else 4.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 20.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val iconEmoji = list?.let { listIconText(it) }
                    if (iconEmoji != null) {
                        // 这颗表情原来只有 clickable、没有任何悬停反馈，鼠标压上去像块死文字。
                        // 补成 36dp 方块 + 与头部其它按钮同一档的悬停底色，字形居中
                        val emojiInteraction = remember { MutableInteractionSource() }
                        val emojiHovered by emojiInteraction.collectIsHoveredAsState()
                        Box(
                            modifier = Modifier
                                .size(if (isDesktopPlatform) 36.dp else PhoneTouchTarget)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        !emojiHovered -> Color.Transparent
                                        headerColor.luminance() > 0.5f -> Color.White.copy(alpha = 0.22f)
                                        else -> AppStyle.hoverFillStrong
                                    },
                                )
                                .hoverable(emojiInteraction)
                                .clickable(
                                    interactionSource = emojiInteraction,
                                    indication = null,
                                ) { if (list != null) showEmojiPicker = true }
                                .testTag("nav_emoji"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = iconEmoji, fontSize = if (isDesktopPlatform) 20.sp else 24.sp)
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    val nameEmojiPrefix = list?.let { leadingEmoji(it.name) }
                    EditableListTitle(
                        title = list?.let { l -> listNameText(l).ifBlank { listIconText(l) ?: "未命名" } } ?: "列表",
                        onRename = { shown ->
                            val l = list
                            if (l != null) {
                                viewModel.renameList(l.id, if (nameEmojiPrefix != null) "$nameEmojiPrefix $shown" else shown)
                            }
                        },
                        fontSize = HeaderTitleSizePhone,
                        fontWeight = FontWeight.SemiBold,
                        color = headerColor,
                        modifier = Modifier.weight(1f),
                        tag = "app_title",
                    )
                    Box {
                        HeaderActionButton(
                            icon = Icons.Default.MoreVert,
                            contentDescription = "更多",
                            tint = headerColor,
                            onClick = { moreMenu = true },
                            tag = "list_menu_more",
                            iconSize = 22.dp,
                        )
                        CorpMenu(expanded = moreMenu, onDismissRequest = { moreMenu = false }) {
                            ListMoreMenuItems(
                                onRename = { moreMenu = false; renameListText = list?.name ?: ""; showRenameList = true },
                                onSort = { moreMenu = false; sortMenu = true },
                                onTheme = { moreMenu = false; showThemePanel = true },
                                onArchive = {
                                    moreMenu = false
                                    list?.let { viewModel.setListArchived(it.id, true) }
                                    // 手机：归档当前列表后回到列表页；桌面窄窗口：留在任务页，
                                    // 直接切到下一个列表（否则会整屏掉进列表页，像侧栏占满窗口）
                                    if (!isDesktopPlatform) onBack()
                                },
                                onDelete = { moreMenu = false; showDeleteList = true },
                            )
                        }
                        CorpMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            SortMenuItems(
                                onBack = { sortMenu = false; moreMenu = true },
                            ) { v ->
                                sortMenu = false
                                viewModel.sortTasksOnce(v)
                            }
                        }
                    }
                }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                .padding(horizontal = if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin),
                verticalArrangement = Arrangement.spacedBy(AppStyle.taskRowGap),
            ) {
                itemsIndexed(sortedActive, key = { _, t -> t.id }) { index, task ->
                    SwipeableTaskCard(
                        task = task,
                        onToggle = { viewModel.toggleTask(task.id) },
                        onStar = { viewModel.toggleStar(task.id) },
                        onDelete = {
                            if (viewModel.settings.data.value.confirmBeforeDelete) {
                                confirmDeleteTaskId = task.id
                            } else {
                                viewModel.deleteTask(task.id)
                            }
                        },
                        onOpen = { onOpenTask(task.id) },
                        onPlan = { planTaskId = task.id },
                        onRemind = { },
                        onMove = { moveTaskId = task.id },
                        onReorder = { delta -> viewModel.moveTaskToDisplayIndex(task.id, sortedActive.map { it.id }, (index + delta).coerceIn(0, sortedActive.size - 1)) },
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                        minHeight = if (isDesktopPlatform) CardHeightDesktop else PhoneTaskCardHeight,
                        paddingHorizontal = 0.dp,
                        verticalPadding = 0.dp,
                        textSize = if (isDesktopPlatform) TaskTextSizeDesktop else TaskTextSizePhone,
                        fillWallpaper = if (isDesktopPlatform) CardFillWallpaper else CardFillWallpaperPhone,
                        index = index,
                        listSize = sortedActive.size,
                        dragState = activeDrag,
                    )
                }
                if (done.isNotEmpty()) {
                    item {
                        CompletedPill(
                            count = done.size,
                            expanded = showDone,
                            onToggle = { showDone = !showDone },
                            onWallpaper = photo != null,
                            modifier = Modifier.padding(top = AppStyle.sectionGap, bottom = AppStyle.sectionGap),
                        )
                    }
                    if (showDone) {
                        itemsIndexed(done, key = { _, t -> t.id }) { index, task ->
                            SwipeableTaskCard(
                                task = task,
                                onToggle = { viewModel.toggleTask(task.id) },
                                onStar = { viewModel.toggleStar(task.id) },
                                onDelete = {
                                    if (viewModel.settings.data.value.confirmBeforeDelete) {
                                        confirmDeleteTaskId = task.id
                                    } else {
                                        viewModel.deleteTask(task.id)
                                    }
                                },
                                onOpen = { onOpenTask(task.id) },
                                onPlan = { planTaskId = task.id },
                                onRemind = { },
                                onMove = { moveTaskId = task.id },
                        onReorder = { delta -> viewModel.moveTaskToDisplayIndex(task.id, done.map { it.id }, (index + delta).coerceIn(0, done.size - 1)) },
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                                minHeight = if (isDesktopPlatform) CardHeightDesktop else PhoneTaskCardHeight,
                                paddingHorizontal = 0.dp,
                                verticalPadding = 0.dp,
                                textSize = if (isDesktopPlatform) TaskTextSizeDesktop else TaskTextSizePhone,
                                fillWallpaper = if (isDesktopPlatform) CardFillWallpaper else CardFillWallpaperPhone,
                                index = index,
                                listSize = done.size,
                                dragState = doneDrag,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin)
                    .padding(top = AppStyle.sectionGap, bottom = 48.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(CardRadius),
                    color = if (photo != null) AddBoxFillWallpaper else AddBoxFillSolid,
                    shadowElevation = if (AppStyle.isSkin && photo == null) AppStyle.taskElevation else 0.dp,
                    border = when {
                        AppStyle.isSkin -> BorderStroke(1.dp, AppStyle.taskBorderColor)
                        AppStyle.cardBorderWidth > 0.dp -> BorderStroke(AppStyle.cardBorderWidth, AppStyle.cardBorderColor)
                        else -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isDesktopPlatform) AddBoxHeight else PhoneAddBoxHeight),
                ) {
                    AddTaskInput(onAdd = { title -> viewModel.addTask(title) }, resetKey = viewModel.selectedListId.value)
                }
            }
        }

        if (showDrawer && isDesktopPlatform) {
            NavDrawer(
                viewModel = viewModel,
                onDismiss = { showDrawer = false },
                onOpenList = { id ->
                    viewModel.selectList(id)
                    showDrawer = false
                },
                onOpenSettings = onOpenSettings,
            )
        }
    }


    if (planTaskId != null) {
        val pid = planTaskId
        CorpDatePicker(
            initialSelected = viewModel.tasks.find { it.id == pid }?.dueDate,
            onDismiss = { planTaskId = null },
            onPick = { millis -> if (pid != null) viewModel.setDueDate(pid, millis) },
        )
    }

    if (confirmDeleteTaskId != null) {
        CorpDialog(
            title = "删除任务",
            text = "确定删除该任务？此操作不可恢复。",
            onDismiss = { confirmDeleteTaskId = null },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                val id = confirmDeleteTaskId
                if (id != null) viewModel.deleteTask(id)
                confirmDeleteTaskId = null
            },
        )
    }

    if (showRenameList && list != null) {
        CorpDialog(
            title = "重命名列表",
            onDismiss = { showRenameList = false },
            confirmLabel = "确定",
            confirmEnabled = renameListText.isNotBlank(),
            onConfirm = {
                viewModel.renameList(list.id, renameListText)
                showRenameList = false
            },
            content = {
                CorpInput(
                    value = renameListText,
                    onValueChange = { renameListText = it },
                    label = "列表名称",
                    tag = "rename_input",
                )
            },
        )
    }

    // 返回键层级：内层 BackHandler 后注册者优先于 NarrowRoot 的页面级返回，先关面板再退页面
    SystemBackHandler(enabled = showThemePanel && list != null) { showThemePanel = false }
    SystemBackHandler(enabled = showEmojiPicker && list != null) { showEmojiPicker = false }

    if (showThemePanel && list != null) {
        ThemePanel(
            list = list,
            onTheme = { viewModel.setListTheme(list.id, it) },
            onBackground = { viewModel.setListBackground(list.id, it) },
            onCustomColor = { viewModel.setListCustomColor(list.id, it) },
            onCustomTheme = { bg, tc -> viewModel.setListCustomTheme(list.id, bg, tc) },
            onDismiss = { showThemePanel = false },
        )
    }

    if (showDeleteList && list != null) {
        CorpDialog(
            title = "删除列表",
            text = "确定删除「${list.name}」及其全部任务？此操作不可恢复。",
            onDismiss = { showDeleteList = false },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                viewModel.deleteList(list.id)
                showDeleteList = false
                onBack()
            },
        )
    }

    EmojiPickerDialog(
        visible = showEmojiPicker && list != null,
        onDismiss = { showEmojiPicker = false },
        onPick = { emoji ->
            list?.let { viewModel.setListIcon(it.id, emoji) }
            showEmojiPicker = false
        },
        onClear = {
            list?.let { viewModel.setListIcon(it.id, null) }
            showEmojiPicker = false
        },
    )

    if (moveTaskId != null) {
        val tid = moveTaskId
        val currentListId = viewModel.tasks.find { it.id == tid }?.listId
        CorpDialog(
            title = "移动到列表",
            text = "选择要移动到的列表",
            onDismiss = { moveTaskId = null },
            content = {
                if (viewModel.lists.value.isEmpty()) {
                    Text("暂无列表", fontSize = AppFont.Body, color = CorpMuted)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        viewModel.lists.value.forEach { l ->
                            CorpMenuItem(
                                text = l.name,
                                selected = l.id == currentListId,
                                tag = "move_target_${l.id}",
                            ) {
                                if (tid != null) viewModel.moveTask(tid, l.id)
                                moveTaskId = null
                            }
                        }
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTaskCard(
    task: Task,
    onToggle: () -> Unit,
    onStar: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onPlan: () -> Unit,
    onRemind: () -> Unit,
    onMove: () -> Unit,
    onReorder: (Int) -> Unit = {},
    wallpaper: Boolean = false,
    minHeight: Dp = 44.dp,
    paddingHorizontal: Dp = 14.dp,
    verticalPadding: Dp = 4.dp,
    textSize: TextUnit = TaskTextSize,
    fillWallpaper: Color = CardFillWallpaper,
    dragEnabled: Boolean = true,
    hoverEffect: String = "brighten",
    index: Int = -1,
    listSize: Int = 0,
    dragState: TaskDragState? = null,
) {
    TaskCard(
        task = task,
        onToggle = onToggle,
        onStar = onStar,
        onDelete = onDelete,
        onOpen = onOpen,
        onPlan = onPlan,
        onRemind = onRemind,
        onMove = onMove,
        onReorder = onReorder,
        wallpaper = wallpaper,
        minHeight = minHeight,
        paddingHorizontal = paddingHorizontal,
        verticalPadding = verticalPadding,
        textSize = textSize,
        fillWallpaper = fillWallpaper,
        dragEnabled = dragEnabled,
        hoverEffect = hoverEffect,
        index = index,
        listSize = listSize,
        dragState = dragState,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskCard(
    task: Task,
    onToggle: () -> Unit,
    onStar: () -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onPlan: () -> Unit,
    onRemind: () -> Unit,
    onMove: () -> Unit,
    onReorder: (Int) -> Unit = {},
    wallpaper: Boolean = false,
    minHeight: Dp = 44.dp,
    paddingHorizontal: Dp = 14.dp,
    verticalPadding: Dp = 4.dp,
    textSize: TextUnit = TaskTextSize,
    fillWallpaper: Color = CardFillWallpaper,
    dragEnabled: Boolean = true,
    hoverEffect: String = "brighten",
    index: Int = -1,
    listSize: Int = 0,
    dragState: TaskDragState? = null,
) {
    var menu by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableStateOf(0f) }
    // 勾完的任务会立刻从「进行中」列表移除、整行被销毁，特效根本来不及播。
    // 所以先本地乐观切成完成态、播完整段时间轴，再提交数据。
    var pendingComplete by remember(task.id) { mutableStateOf(false) }
    val displayCompleted = task.completed || pendingComplete
    val fxScope = rememberCoroutineScope()
    var commitJob by remember(task.id) { mutableStateOf<Job?>(null) }
    // 统一时间轴 0→1：四套皮肤共用同一段进度，各自翻译成不同的完成语言
    val doneFx = remember { Animatable(0f) }
    val doneFxP = doneFx.value
    val fxAnimating = doneFxP > 0f && doneFxP < 1f
    val commitDelay = when {
        AppStyle.isPlain -> 180
        AppStyle.isSoft -> 420
        AppStyle.isOrganic -> 380
        else -> 300
    }
    val toggleTask: () -> Unit = {
        when {
            // 只是本地预演、数据还没提交：再点一次就是撤销预演，不碰数据
            pendingComplete -> {
                commitJob?.cancel()
                commitJob = null
                pendingComplete = false
                fxScope.launch { doneFx.snapTo(0f) }
            }
            // 真正的已完成：立即取消完成，不播特效
            displayCompleted -> onToggle()
            else -> {
                pendingComplete = true
                commitJob = fxScope.launch {
                    doneFx.snapTo(0f)
                    doneFx.animateTo(1f, tween(commitDelay, easing = FastOutSlowInEasing))
                    onToggle()
                }
            }
        }
    }
    // 行高必须与实际排列行距同源，否则行距一改，拖拽判定就会整体偏移
    val itemHeightPx = with(LocalDensity.current) { (minHeight + verticalPadding * 2 + AppStyle.taskRowGap).toPx() }
    // 实时让位：被拖的那张跟着指针走，它要跨过的卡片当场让出一格。
    // 让位量只在「跨过半格」时才变一次，所以用 derivedStateOf 包起来：
    // 鼠标每移动一像素不再触发整列重组，只有换槽的那一帧才重组，拖动不再发卡。
    val sharedFrom = dragState?.fromIndex ?: -1
    val slotOffset by remember(dragState, index, listSize, itemHeightPx) {
        derivedStateOf {
            val ds = dragState
            if (ds == null || ds.fromIndex < 0) {
                0f
            } else if (ds.fromId == task.id) {
                // 松手后到列表真正重排之间的几十毫秒，被拖的这张停在目标槽位，不要弹回原位
                if (dragging) 0f
                else {
                    val target = (ds.fromIndex + (ds.offset / itemHeightPx).roundToInt())
                        .coerceIn(0, (listSize - 1).coerceAtLeast(0))
                    (target - ds.fromIndex) * itemHeightPx
                }
            } else {
                val from = ds.fromIndex
                val target = (from + (ds.offset / itemHeightPx).roundToInt())
                    .coerceIn(0, (listSize - 1).coerceAtLeast(0))
                when {
                    from < index && index <= target -> -itemHeightPx
                    from > index && index >= target -> itemHeightPx
                    else -> 0f
                }
            }
        }
    }
    // 松手瞬间列表已经整体重排，让位不能再播「回到原位」的动画，否则会看到卡片弹一下；
    // 被拖的那张本身也不补间（它一直跟手指，落点只是把不足半格的零头取整）
    val animatedSlot = if (sharedFrom < 0 || dragState?.fromId == task.id) {
        0f
    } else {
        animateFloatAsState(
            targetValue = slotOffset,
            animationSpec = tween(durationMillis = 120),
            label = "task_slot",
        ).value
    }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    // 极简扁平风格：hover 用浅灰底，保留 1px 黑边；黑留给选中/拖拽等重状态
    val onDark = AppStyle.isSkin && dragging
    val onHover = hovered && !onDark
    // 悬浮语言：简洁零运动、柔和抬升带柔光、自然轻微上浮但不加投影
    val hoverLift by animateDpAsState(
        targetValue = if (onHover) AppStyle.hoverLift else 0.dp,
        animationSpec = tween(150),
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            // 手势挂在平移层之外：graphicsLayer 的 translation 会参与指针坐标换算，
            // 手势若在它内侧，鼠标位移会被行自身位移抵掉，跟着跟着就一顿一顿
            .then(
                if (dragEnabled) {
                    Modifier.rowDragGesture(
                        key = task.id,
                        onStart = {
                            dragging = true
                            dragOffset = 0f
                            dragState?.fromIndex = index
                            dragState?.fromId = task.id
                            dragState?.offset = 0f
                        },
                        onDrag = { dy ->
                            dragOffset += dy
                            dragState?.offset = dragOffset
                        },
                        onEnd = {
                            val delta = (dragOffset / itemHeightPx).roundToInt()
                            dragging = false
                            dragOffset = 0f
                            if (delta == 0) {
                                // 没换位：立刻清掉，让位的邻居马上归位
                                dragState?.reset()
                            } else {
                                // 换位了：保留让位状态，等列表真正重排后由列表清掉（见 TaskList 的 LaunchedEffect）。
                                // 现在就清的话，邻居会先弹回原位、再随重排又跳一次，看着像闪一下
                                dragState?.offset = delta * itemHeightPx
                                val ds = dragState
                                fxScope.launch {
                                    delay(800)
                                    // 兜底：写库失败或被过滤到落点相同导致顺序没变时，列表不会触发清理
                                    if (ds?.fromId == task.id) ds.reset()
                                }
                                onReorder(delta)
                            }
                        },
                        onCancel = {
                            dragging = false
                            dragOffset = 0f
                            dragState?.reset()
                        },
                    )
                } else {
                    Modifier
                },
            )
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer {
                // 拖拽时跟手指走；否则按风格的悬浮位移轻微抬起
                // 完成瞬间：柔和轻轻上浮一下，自然轻微下沉，其余不动
                val doneLift = if (dragging) 0f else when {
                    AppStyle.isSoft -> -2.dp.toPx() * sin(PI.toFloat() * doneFxP)
                    AppStyle.isOrganic -> 1.dp.toPx() * sin(PI.toFloat() * doneFxP)
                    else -> 0f
                }
                translationY = if (dragging) dragOffset else -hoverLift.toPx() + doneLift + animatedSlot
            },
    ) {
        Surface(
            shape = RoundedCornerShape(CardRadius),
            color = when {
                onDark -> NewTodoColors.Primary
                // hover 底叠在卡片自己的底色上：壁纸页是半透明白，不能换成不透明色
                onHover -> AppStyle.taskHoverOn(if (wallpaper) fillWallpaper else CardFillSolid)
                // 企业简洁：完成瞬间整行灰底一闪，这是这套风格唯一允许的「动」
                AppStyle.isPlain && !wallpaper && fxAnimating ->
                    lerp(CardFillSolid, Color(0xFFF3F4F6), 0.92f * sin(PI.toFloat() * doneFxP))
                // 自然有机：整行底色像纸张被按了一下，轻微加深再回
                AppStyle.isOrganic && !wallpaper && fxAnimating ->
                    lerp(CardFillSolid, Color(0xFFE7E5E4), 0.45f * sin(PI.toFloat() * doneFxP))
                wallpaper -> fillWallpaper
                else -> CardFillSolid
            },
            shadowElevation = when {
                // 拖拽：默认风格靠投影拎起来；新皮肤用加粗描边 + 柔光
                dragging && !AppStyle.isSkin -> 8.dp
                dragging -> AppStyle.taskElevation + 6.dp
                // hover：柔和在常态柔光上再叠一层；简洁/自然两档都是 0，等于没变化
                onHover -> AppStyle.taskElevation + AppStyle.hoverElevation
                // 皮肤下任务行用专属投影（柔和 2dp），不用 cardElevation 的 10dp 糊成一片
                AppStyle.isSkin && !wallpaper -> AppStyle.taskElevation
                else -> 0.dp
            },
            border = when {
                // 新皮肤：拖拽时加粗，常态按各自的任务行描边（柔和用可见的 slate 边）
                AppStyle.isSkin -> BorderStroke(
                    if (dragging) 2.dp else 1.dp,
                    if (dragging) NewTodoColors.Primary else AppStyle.taskBorderColor,
                )
                AppStyle.cardBorderWidth > 0.dp -> BorderStroke(AppStyle.cardBorderWidth, AppStyle.cardBorderColor)
                else -> null
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingHorizontal, vertical = verticalPadding)
                .testTag("task_row_${task.id}"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)

                    .hoverable(interactionSource)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) { onOpen() }
                    .pointerInput(task.id) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    menu = true
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    }
                    // 手机端：勾选圈触控盒 48dp 自带 14dp 内缩，行内只补 2dp，圈左缘落在 16dp
                    .padding(
                        horizontal = if (isDesktopPlatform) NewTodoSpacing.Md else 2.dp,
                        vertical = if (isDesktopPlatform) NewTodoSpacing.Xs else PhoneTaskCardPadV,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularCheckbox(
                    checked = displayCompleted,
                    onToggle = toggleTask,
                    hoverEffect = hoverEffect,
                    tag = "task_check_${task.id}",
                    dark = onDark,
                    fxp = doneFxP,
                )
                Spacer(Modifier.width(if (isDesktopPlatform) NewTodoSpacing.Md else 6.dp))
                // 长标题两行截断；一旦真的截断了，hover 弹浮层给出全文。
                // 用 Popup 而不是行内展开：LazyColumn 会裁掉溢出的内容，且行内容撑开会挤动相邻行。
                var titleOverflow by remember(task.id) { mutableStateOf(false) }
                var titleBoxSize by remember { mutableStateOf(IntSize.Zero) }
                // 完成不再用删除线：文字整体「退后一步」（变浅、缩一点、右让一点），
                // 把主要信号让给勾选圈和笔画勾。企业简洁保持零动画，瞬时切换。
                val textDuration = if (AppStyle.isPlain) 0 else 220
                val doneTextColor by animateColorAsState(
                    targetValue = when {
                        !displayCompleted -> NewTodoColors.TextPrimary
                        AppStyle.isOrganic -> AppStyle.textSecondary
                        else -> NewTodoColors.TextCompleted
                    },
                    animationSpec = tween(textDuration),
                    label = "done_text",
                )
                val doneShrink by animateFloatAsState(
                    targetValue = if (displayCompleted) 0.97f else 1f,
                    animationSpec = tween(textDuration),
                    label = "done_shrink",
                )
                val doneShift by animateFloatAsState(
                    targetValue = if (displayCompleted) 4f else 0f,
                    animationSpec = tween(textDuration),
                    label = "done_shift",
                )
                val doneFade by animateFloatAsState(
                    targetValue = if (displayCompleted) 0.84f else 1f,
                    animationSpec = tween(textDuration),
                    label = "done_fade",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { titleBoxSize = it.size },
                ) {
                    Text(
                        text = task.title,
                        fontSize = textSize,
                        color = if (onDark) Color.White else doneTextColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { titleOverflow = it.hasVisualOverflow },
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                // 只缩不重排：graphicsLayer 不参与测量，右移也就不会挤动行内其他元素
                                val shrink = if (onDark) 1f else doneShrink
                                scaleX = shrink
                                scaleY = shrink
                                translationX = if (onDark) 0f else doneShift.dp.toPx()
                                alpha = if (onDark) 1f else doneFade
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .testTag("task_title_${task.id}"),
                    )
                    if (AppStyle.isSkin && hovered && titleOverflow) {
                        Popup(
                            alignment = Alignment.TopStart,
                            // 贴着文字下沿 6dp，不压住当前行
                            offset = IntOffset(0, titleBoxSize.height + 6),
                            properties = PopupProperties(focusable = false),
                        ) {
                            val tipShape = RoundedCornerShape(AppStyle.radius(8.dp))
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 300.dp)
                                    .shadow(8.dp, tipShape, clip = false)
.background(AppStyle.surface, tipShape)
                                    .border(1.dp, AppStyle.taskBorderColor, tipShape)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = task.title,
                                    fontSize = AppFont.Caption,
                                    lineHeight = 19.sp,
                                    color = AppStyle.textPrimary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.width(NewTodoSpacing.Sm))
                val starInteraction = remember { MutableInteractionSource() }
                val starHovered by starInteraction.collectIsHoveredAsState()
                val starScale by animateFloatAsState(
                    targetValue = if (starHovered && hoverEffect == "brighten") 1.15f else 1f,
                    animationSpec = tween(150),
                )
                val starTint = when {
                    onDark && task.priority != 0 -> NewTodoColors.StarActive
                    onDark -> Color.White
                    task.priority != 0 -> NewTodoColors.StarActive
                    starHovered && hoverEffect == "brighten" -> NewTodoColors.TextSecondary
                    starHovered && hoverEffect == "outline" -> NewTodoColors.Primary
                    starHovered && hoverEffect == "tint" -> NewTodoColors.StarActive
                    else -> IconInactive
                }
                Box(
                    modifier = Modifier
                        // 手机端星标触控区 48dp、图标 20dp（To Do 同档）；桌面保持 24dp 紧凑
                        .size(if (isDesktopPlatform) 24.dp else PhoneTouchTarget)
                        .hoverable(starInteraction)
                        .clickable(interactionSource = starInteraction, indication = null) { onStar() }
                        .testTag("task_star_${task.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (task.priority != 0) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "标记重要",
                        tint = starTint,
                        modifier = Modifier
                            .size(if (isDesktopPlatform) 18.dp else PhoneStarIconSize)
                            .scale(starScale),
                    )
                }
            }
        }
        CorpMenu(expanded = menu, onDismissRequest = { menu = false }) {
            CorpMenuItem(text = if (displayCompleted) "标记为未完成" else "标记为已完成") { menu = false; toggleTask() }
            CorpMenuItem(text = "计划日期") { menu = false; onPlan() }
            CorpMenuItem(text = "提醒", enabled = false) { }
            CorpMenuItem(text = "重复", enabled = false) { }
            CorpMenuDivider()
            CorpMenuItem(text = "移动到列表") { menu = false; onMove() }
            CorpMenuItem(text = "删除任务", destructive = true) { menu = false; onDelete() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDetailPage(
    viewModel: NewTodoViewModel,
    task: Task,
    onBack: () -> Unit,
) {
    var title by rememberSaveable(task.id) { mutableStateOf(task.title) }
    var note by rememberSaveable(task.id) { mutableStateOf(task.note) }
    var dueDate by rememberSaveable(task.id) { mutableStateOf(task.dueDate) }
    var reminder by rememberSaveable(task.id) { mutableStateOf(task.reminder) }
    var showDatePicker by rememberSaveable(task.id) { mutableStateOf(false) }

    // 详情页不再继承列表主题：头部与设置页共用同一套「风格」几何 ——
    // 表面色底 + 1px 分区线 + 64dp 高。这样切到背景图列表再点进任务，
    // 顶部也不会还挂着列表主题色。
    ApplySystemBarIcons(darkBackground = false)

    Box(modifier = Modifier.fillMaxSize().background(AppStyle.pageBackground)) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            // 与设置页完全同构：表面色底、64dp 高、外边距 20 + 前导 8 + 控件 30 + 间距 12
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CorpCard)
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(
                        horizontal = if (AppStyle.isSkin) {
                            if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin
                        } else 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (AppStyle.isSkin) Spacer(Modifier.width(NewTodoSpacing.Sm))
                val backInteraction = remember { MutableInteractionSource() }
                val backHovered by backInteraction.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .size(
                            if (isDesktopPlatform) (if (AppStyle.isSkin) 30.dp else 40.dp) else PhoneHeaderButton,
                        )
                        .clip(RoundedCornerShape(AppStyle.radius(8.dp)))
                        .background(if (backHovered) CorpRowHover else Color.Transparent)
                        .clickable(interactionSource = backInteraction, indication = null) { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "返回",
                        tint = if (AppStyle.isSkin && backHovered) AppStyle.hoverText else CorpText,
                        modifier = Modifier.size(
                            if (isDesktopPlatform) (if (AppStyle.isSkin) 18.dp else 20.dp) else 24.dp,
                        ),
                    )
                }
                Spacer(Modifier.width(if (AppStyle.isSkin) NewTodoSpacing.Md else NewTodoSpacing.Sm))
                Text(
                    text = "任务详情",
                    fontSize = AppFont.Title,
                    fontWeight = FontWeight.SemiBold,
                    color = CorpText,
                    fontFamily = AppStyle.titleFontFamily,
                    modifier = Modifier.weight(1f),
                )
                // 保存从主色块上的白字改为风格内的链接按钮：位置仍在右上，但有了悬停反馈
                CorpLinkButton("保存") {
                    viewModel.updateTask(task.id, title, note, dueDate, reminder)
                    onBack()
                }
            }
            // 与设置页同一条分区线：皮肤走 hairline，默认风格走原 CorpDivider
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(if (AppStyle.isSkin) AppStyle.hairline else CorpDivider),
            )

            // 原来这里既没有 weight 也没有滚动：内容一超出 468 高的最小窗口就被直接裁掉，且滚不动
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (AppStyle.isSkin) {
                            if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin
                        } else 16.dp,
                        vertical = 16.dp,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 宽屏下限制可读宽度，否则一行文字横跨整屏
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CorpCard(title = "内容") {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            singleLine = true,
                            label = { Text("标题") },
                            shape = RoundedCornerShape(AppStyle.radius(8.dp)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                                unfocusedBorderColor = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                                focusedLabelColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                                unfocusedLabelColor = if (AppStyle.isSkin) AppStyle.textSecondary else NewTodoColors.TextSecondary,
                                focusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                unfocusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                cursorColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("备注") },
                            minLines = 4,
                            shape = RoundedCornerShape(AppStyle.radius(8.dp)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                                unfocusedBorderColor = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                                focusedLabelColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                                unfocusedLabelColor = if (AppStyle.isSkin) AppStyle.textSecondary else NewTodoColors.TextSecondary,
                                focusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                unfocusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                cursorColor = if (AppStyle.isSkin) AppStyle.accent else NewTodoColors.Primary,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    CorpCard(title = "计划") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text("到期日", fontSize = AppFont.Caption, color = CorpMuted)
                                Text(
                                    text = dueDate?.let { formatDate(it) } ?: "未设置",
                                    fontSize = AppFont.Body,
                                    color = CorpText,
                                )
                            }
                            if (dueDate != null) {
                                CorpLinkButton("清除") { dueDate = null }
                                Spacer(Modifier.width(4.dp))
                            }
                            CorpLinkButton("选择日期") { showDatePicker = true }
                        }
                    }

                    // 原来「提醒 / 重复 / 附件」各占一行、吃掉最窄窗口近四分之一高度；收成一句脚注
                    Text(
                        text = "提醒、重复与附件暂不支持",
                        fontSize = AppFont.Caption,
                        color = CorpMuted,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        CorpDatePicker(
            initialSelected = dueDate,
            onDismiss = { showDatePicker = false },
            onPick = { dueDate = it },
        )
    }

}

// ---------------- 宽屏侧栏 ----------------

@Composable
private fun Sidebar(viewModel: NewTodoViewModel, onOpenSettings: () -> Unit) {
    val hideEmpty = viewModel.settings.data.value.hideEmptyLists
    var showEmojiPicker by remember { mutableStateOf(false) }
    var emojiTargetId by remember { mutableStateOf<String?>(null) }
    // 与抽屉同一套搜索：宽屏侧栏原来根本没有搜索框
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(if (AppStyle.isSkin) AppStyle.sidebarBackground else NewTodoColors.SidebarBackground)
    ) {
        HeaderBar(
            title = "New Todo",
            backgroundColor = if (AppStyle.isSkin) AppStyle.sidebarBackground else NewTodoColors.SidebarBackground,
            titleColor = NewTodoColors.TextPrimary,
            titleTag = "app_title",
            // 与抽屉同一套头部标尺：图标 58.5dp、标题 23sp，宽屏窄屏看起来才是一套东西
            titleSize = 23.04.sp,
            // 侧栏列自己维持 16，与下方列表行的 16 对齐
            horizontalPadding = NewTodoSpacing.Lg,
            // 标题与齿轮跟着图标底边对齐，不再悬在图标中线
            rowAlignment = Alignment.Bottom,
            leading = {
                Image(
                    painter = appLogoPainter(viewModel),
                    contentDescription = "应用图标",
                    modifier = Modifier
                        .size(58.5.dp)
                        .align(Alignment.Bottom)
                        .testTag("app_icon"),
                )
            },
        ) {
            HeaderActionButton(
                icon = Icons.Default.Settings,
                contentDescription = "设置",
                tint = NewTodoColors.TextSecondary,
                onClick = { onOpenSettings() },
                tag = "settings_entry",
                // 与抽屉同一套位置：齿轮盒底直接压在图标/标题那条底线上，不再额外下移
                modifier = Modifier.align(Alignment.Bottom),
            )
        }

        // 搜索框：和抽屉里那个同尺寸、同描边、同悬停色，宽屏窄屏不再一个有一个没有
        val navSearchInteraction = remember { MutableInteractionSource() }
        val navSearchHovered by navSearchInteraction.collectIsHoveredAsState()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .height(36.dp)
                .background(
                    if (navSearchHovered) AppStyle.hoverFill else AppStyle.inputFill,
                    RoundedCornerShape(AppStyle.radius(4.dp)),
                )
                .hoverable(navSearchInteraction)
                .border(
                    width = 1.dp,
                    color = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                    shape = RoundedCornerShape(AppStyle.radius(4.dp)),
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                textStyle = TextStyle(fontSize = AppFont.Caption, color = NewTodoColors.TextPrimary),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text("搜索", fontSize = AppFont.Caption, color = NewTodoColors.TextSecondary)
                        }
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        val navLists = viewModel.lists.value.filter {
            !it.isHidden &&
                (!hideEmpty || (viewModel.listTaskCounts.value[it.id] ?: 0) > 0) &&
                (
                    searchQuery.isBlank() ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        viewModel.allTasks.value.any { t -> t.listId == it.id && t.title.contains(searchQuery, ignoreCase = true) }
                    )
        }
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(navLists, key = { _, item -> item.id }) { index, list ->
                val selected = list.id == viewModel.selectedListId.value
                val wantPlain = AppStyle.isSkin
                // 极简风格选中态：列表色浅底 + 黑字 + 左侧竖条，纯黑只留给拖拽
                val selPlain = wantPlain && selected
                val selTint = Color(list.colorArgb)
                val rowInteraction = remember { MutableInteractionSource() }
                val rowHovered by rowInteraction.collectIsHoveredAsState()
                val count = viewModel.listTaskCounts.value[list.id] ?: 0
                var dragging by remember { mutableStateOf(false) }
                var dragOffset by remember { mutableStateOf(0f) }
                // 拖动中冻结 hover：被拖的行跟着鼠标走，hover 会反复进出，背景一闪一闪
                val rowHoverPlain = rowHovered && !selected && !dragging
                // 行高固定 36dp，落点用同一个常量换算，不从布局回调里取
                val itemHeightPx = with(LocalDensity.current) { NavListRowHeight.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 手势挂在平移层之外：graphicsLayer 的 translation 会参与指针坐标换算，
                        // 手势若在它内侧，鼠标位移会被行自身位移抵掉，跟着跟着就一顿一顿
                        .rowDragGesture(
                            // index 必须进 key：LazyColumn 复用时手势不重启就会读到旧行号
                            key = list.id to index,
                            onStart = {
                                dragging = true
                                dragOffset = 0f
                            },
                            onDrag = { dy -> dragOffset += dy },
                            onEnd = {
                                val to = (index + (dragOffset / itemHeightPx).roundToInt())
                                    .coerceIn(0, navLists.size - 1)
                                dragging = false
                                dragOffset = 0f
                                // 用侧栏的显示顺序重排，而不是在 DB 的 order 序列里挪 delta 格：
                                // 有置顶项或隐藏/搜索过滤时，两套顺序并不一致，旧的 delta 会落到错误位置
                                if (to != index) {
                                    val ids = navLists.map { it.id }.toMutableList()
                                    ids.add(to, ids.removeAt(index))
                                    viewModel.applyListDisplayOrder(ids)
                                }
                            },
                            onCancel = {
                                dragging = false
                                dragOffset = 0f
                            },
                        )
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationY = if (dragging) dragOffset else 0f },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(NavListRowHeight)
                            .background(
                                when {
                                    // 选中：列表色 / 主色压到侧栏底上（不透明），柔和风格的纯白侧栏也看得清
                                    selPlain -> mix(
                                        AppStyle.sidebarBackground,
                                        selTint,
                                        if (AppStyle.isOrganic) 0.20f else 0.14f,
                                    )
                                    rowHoverPlain -> AppStyle.hoverFill
                                    selected -> NewTodoColors.SelectedBackground
                                    else -> Color.Transparent
                                },
                            )
                            .hoverable(rowInteraction)
                            .clickable(
                                interactionSource = rowInteraction,
                                indication = null,
                            ) { viewModel.selectList(list.id) }
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("list_row_${list.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val iconText = listIconText(list)
                        // 表情/默认图标这块 20dp 也要有独立的悬停反馈：
                        // 整行灰底之外，压到图标上再给一层，才看得出「点这里换图标」
                        val iconInteraction = remember { MutableInteractionSource() }
                        val iconHovered by iconInteraction.collectIsHoveredAsState()
                        val iconBoxModifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (iconHovered) AppStyle.hoverFillStrong else Color.Transparent)
                            .hoverable(iconInteraction)
                            .clickable(
                                interactionSource = iconInteraction,
                                indication = null,
                            ) {
                                emojiTargetId = list.id
                                showEmojiPicker = true
                            }
                        if (iconText != null) {
                            Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                                Text(text = iconText, fontSize = AppFont.Subtitle)
                            }
                        } else {
                            Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = null,
                                    tint = Color(list.colorArgb),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = listNameText(list),
                            color = NewTodoColors.TextPrimary,
                            fontSize = AppFont.Body,
                            fontWeight = if (selPlain) FontWeight.SemiBold else null,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (count > 0) {
                            Text(
                                text = "$count",
                                fontSize = AppFont.Caption,
                                color = NewTodoColors.TextSecondary,
                            )
                        }
                    }
                    // 选中标记：左侧主题色竖条（纯黑选中块已取消）
                    if (selPlain) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(3.dp)
                                .background(selTint),
                        )
                    }
                }
            }
        }

        // 与抽屉完全一致：列表区下面一条 1px 细线，再一条 44dp 的「新建列表」
        Box(
            modifier = Modifier
                .height(1.dp)
                .fillMaxWidth()
                .background(if (AppStyle.isSkin) AppStyle.hairline else NewTodoColors.Divider),
        )
        val addInteraction = remember { MutableInteractionSource() }
        val addHovered by addInteraction.collectIsHoveredAsState()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(if (addHovered) AppStyle.hoverFillStrong else Color.Transparent)
                .hoverable(addInteraction)
                .clickable(
                    interactionSource = addInteraction,
                    indication = null,
                ) { viewModel.addList("新列表") }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (addHovered) AppStyle.hoverText else NewTodoColors.TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "新建列表",
                fontSize = AppFont.Caption,
                color = if (addHovered) AppStyle.hoverText else NewTodoColors.TextPrimary,
            )
        }
    }

    SystemBackHandler(enabled = showEmojiPicker && emojiTargetId != null) { showEmojiPicker = false }
    EmojiPickerDialog(
        visible = showEmojiPicker && emojiTargetId != null,
        onDismiss = { showEmojiPicker = false },
        onPick = { emoji ->
            val id = emojiTargetId
            if (id != null) viewModel.setListIcon(id, emoji)
            showEmojiPicker = false
        },
        onClear = {
            val id = emojiTargetId
            if (id != null) viewModel.setListIcon(id, null)
            showEmojiPicker = false
        },
    )
}

// ---------------- 宽屏主内容 ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(viewModel: NewTodoViewModel, onOpenSettings: () -> Unit) {
    val list = viewModel.lists.value.find { it.id == viewModel.selectedListId.value }
    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    SystemBackHandler(enabled = selectedTaskId != null) { selectedTaskId = null }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showDone by rememberSaveable { mutableStateOf(false) }
    var moreMenu by rememberSaveable { mutableStateOf(false) }
    var planTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var moveTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDeleteTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var showRenameList by rememberSaveable { mutableStateOf(false) }
    var renameListText by rememberSaveable { mutableStateOf("") }
    var showThemePanel by rememberSaveable { mutableStateOf(false) }
    var showDeleteList by rememberSaveable { mutableStateOf(false) }
    var showEmojiPicker by rememberSaveable { mutableStateOf(false) }
    var sortMenu by rememberSaveable { mutableStateOf(false) }

    val theme = resolveListTheme(list)
    val accent = theme?.let { Color(it.topColor) } ?: list?.let { Color(displayAccent(it.colorArgb)) } ?: NewTodoColors.Primary
    // 壁纸两种风格都保留；极简风格靠不透明白卡 + 黑边保证文字可读
    val photo = backgroundPainter(list?.background)
    // 只有深色的「纯色」主题才给系统标题栏上色（标题栏与深色底连成一片）；
    // 背景图、以及「纯色 + 字体」那一组浅底主题（isLight）一律交回系统默认，避免浅色页顶一条深色横条
    val tintCaption = theme != null && !theme.isLight
    LaunchedEffect(accent, photo, tintCaption) {
        WindowTint.update(accent, photo != null || !tintCaption)
    }
    val headerColor = when {
        photo != null -> NewTodoColors.White
        theme != null -> Color(theme.textColor)
        else -> NewTodoColors.White
    }
    // 背景色过渡：切换主题时平滑变色，避免一帧硬切闪烁
    val bgColor by animateColorAsState(
        targetValue = when {
            photo != null -> Color.Transparent
            theme != null -> if (theme.isLight) Color(theme.bottomColor) else Color(theme.topColor)
            else -> accent
        },
        animationSpec = tween(220),
    )
    val titleText = if (list != null) {
        listNameText(list).ifBlank { listIconText(list) ?: "未命名" }
    } else {
        "New Todo"
    }
    // 就地改名时要把「显示时被剥掉的前导 emoji」拼回去，避免改一次名字丢了表情
    val titleEmojiPrefix = if (list != null && list.icon == null) leadingEmoji(list.name) else null
    val detailTask = selectedTaskId?.let { id -> viewModel.tasks.find { it.id == id } }

    if (detailTask != null) {
        TaskDetailPage(
            viewModel = viewModel,
            task = detailTask,
            onBack = { selectedTaskId = null },
        )
    } else if (list == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(NewTodoColors.Background),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = null,
                    tint = NewTodoColors.Divider,
                    modifier = Modifier.size(64.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text("还没有列表", fontSize = AppFont.Subtitle, color = NewTodoColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("在左侧「新建列表」开始", fontSize = AppFont.Caption, color = NewTodoColors.TextSecondary)
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            if (photo != null) {
                Image(
                    painter = photo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SolidColor(if (photo != null) Color.Transparent else bgColor))
        ) {
            HeaderBar(
                title = titleText,
                backgroundColor = when {
                    photo != null || theme != null -> Color.Transparent
                    else -> accent
                },
                titleColor = headerColor,
                titleTag = "list_title",
                // 整页同色（头部 + 任务区都跟随列表主题），不再用黑线切开
                showDivider = !AppStyle.isSkin,
                onRename = { shown ->
                    val l = list
                    if (l != null) {
                        viewModel.renameList(l.id, if (titleEmojiPrefix != null) "$titleEmojiPrefix $shown" else shown)
                    }
                },
                leading = {
                    val iconText = list?.let { listIconText(it) }
                    if (iconText != null) {
                        val emojiInteraction = remember { MutableInteractionSource() }
                        val emojiHovered by emojiInteraction.collectIsHoveredAsState()
                        // 与窄屏同一套：44dp 方块包住 34sp 字形，悬停底色和字形各自居中
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        !emojiHovered -> Color.Transparent
                                        headerColor.luminance() > 0.5f -> Color.White.copy(alpha = 0.22f)
                                        else -> AppStyle.hoverFillStrong
                                    },
                                )
                                .hoverable(emojiInteraction)
                                .clickable(
                                    interactionSource = emojiInteraction,
                                    indication = null,
                                ) { if (list != null) showEmojiPicker = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = iconText, fontSize = 34.sp)
                        }
                    }
                },
            ) {
                // 宽屏的搜索与设置在侧栏，内容区不再重复放一份
                Box {
                    HeaderActionButton(
                        icon = Icons.Default.MoreVert,
                        contentDescription = "更多",
                        tint = headerColor,
                        onClick = { moreMenu = true },
                        tag = "list_menu_more",
                        iconSize = 22.dp,
                    )
                    CorpMenu(expanded = moreMenu, onDismissRequest = { moreMenu = false }) {
                        ListMoreMenuItems(
                            onRename = { moreMenu = false; renameListText = list?.name ?: ""; showRenameList = true },
                            onSort = { moreMenu = false; sortMenu = true },
                            onTheme = { moreMenu = false; showThemePanel = true },
                            onArchive = { moreMenu = false; list?.let { viewModel.setListArchived(it.id, true) } },
                            onDelete = { moreMenu = false; showDeleteList = true },
                        )
                    }
                    CorpMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                        SortMenuItems(
                            onBack = { sortMenu = false; moreMenu = true },
                        ) { v ->
                            sortMenu = false
                            viewModel.sortTasksOnce(v)
                        }
                    }
                }
            }

            if (showSearch) {
                // 搜索框也要有悬停反馈：底色微变 + 描边加深
                val searchInteraction = remember { MutableInteractionSource() }
                val searchHovered by searchInteraction.collectIsHoveredAsState()
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("搜索任务") },
                    shape = RoundedCornerShape(AppStyle.radius(8.dp)),
                    interactionSource = searchInteraction,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NewTodoColors.Primary,
                        unfocusedBorderColor = if (searchHovered) AppStyle.controlBorderColor else if (AppStyle.isSkin) NewTodoColors.Primary else AppStyle.controlBorderColor,
                        focusedLabelColor = NewTodoColors.Primary,
                        unfocusedLabelColor = NewTodoColors.Primary,
                        cursorColor = NewTodoColors.Primary,
                        focusedContainerColor = AppStyle.inputFill,
                        unfocusedContainerColor = if (searchHovered) AppStyle.hoverFill else AppStyle.inputFill,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            val active = viewModel.tasks.filter { !it.completed }
            val done = viewModel.tasks.filter { it.completed }
            val filteredActive = if (searchQuery.isBlank()) active else active.filter { it.title.contains(searchQuery, ignoreCase = true) }
            val filteredDone = if (searchQuery.isBlank()) done else done.filter { it.title.contains(searchQuery, ignoreCase = true) }
            // 列表永远是自定义顺序（order），排序菜单只是排一次
            val sortedActive = filteredActive
            val activeDrag = remember { TaskDragState() }
            val doneDrag = remember { TaskDragState() }
            // 松手换位后让位状态等列表真正重排了再清（同窄屏）
            val wideActiveKey = sortedActive.map { it.id }
            val wideDoneKey = filteredDone.map { it.id }
            LaunchedEffect(wideActiveKey) { activeDrag.reset() }
            LaunchedEffect(wideDoneKey) { doneDrag.reset() }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                .padding(horizontal = if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin),
                verticalArrangement = Arrangement.spacedBy(AppStyle.taskRowGap),
            ) {
                itemsIndexed(sortedActive, key = { _, t -> t.id }) { index, task ->
                    SwipeableTaskCard(
                        task = task,
                        onToggle = { viewModel.toggleTask(task.id) },
                        onStar = { viewModel.toggleStar(task.id) },
                        onDelete = {
                            if (viewModel.settings.data.value.confirmBeforeDelete) {
                                confirmDeleteTaskId = task.id
                            } else {
                                viewModel.deleteTask(task.id)
                            }
                        },
                        onOpen = { selectedTaskId = task.id },
                        onPlan = { planTaskId = task.id },
                        onRemind = { },
                        onMove = { moveTaskId = task.id },
                        onReorder = { delta -> viewModel.moveTaskToDisplayIndex(task.id, sortedActive.map { it.id }, (index + delta).coerceIn(0, sortedActive.size - 1)) },
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                        minHeight = CardHeightDesktop,
                        // 与窄屏桌面端同参：卡不再额外内缩，左右边距只剩外层 CardMarginHorizontal
                        paddingHorizontal = 0.dp,
                        verticalPadding = 0.dp,
                        textSize = TaskTextSizeDesktop,
                        index = index,
                        listSize = sortedActive.size,
                        dragState = activeDrag,
                    )
                }
                if (filteredDone.isNotEmpty()) {
                    item {
                        CompletedPill(
                            count = filteredDone.size,
                            expanded = showDone,
                            onToggle = { showDone = !showDone },
                            onWallpaper = photo != null,
                            modifier = Modifier.padding(top = AppStyle.sectionGap, bottom = AppStyle.sectionGap),
                        )
                    }
                    if (showDone) {
                        itemsIndexed(filteredDone, key = { _, t -> t.id }) { index, task ->
                            SwipeableTaskCard(
                                task = task,
                                onToggle = { viewModel.toggleTask(task.id) },
                                onStar = { viewModel.toggleStar(task.id) },
                                onDelete = {
                                    if (viewModel.settings.data.value.confirmBeforeDelete) {
                                        confirmDeleteTaskId = task.id
                                    } else {
                                        viewModel.deleteTask(task.id)
                                    }
                                },
                                onOpen = { selectedTaskId = task.id },
                                onPlan = { planTaskId = task.id },
                                onRemind = { },
                                onMove = { moveTaskId = task.id },
                        onReorder = { delta -> viewModel.moveTaskToDisplayIndex(task.id, filteredDone.map { it.id }, (index + delta).coerceIn(0, filteredDone.size - 1)) },
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                                minHeight = CardHeightDesktop,
                                paddingHorizontal = 0.dp,
                                verticalPadding = 0.dp,
                                textSize = TaskTextSizeDesktop,
                                index = index,
                                listSize = filteredDone.size,
                                dragState = doneDrag,
                            )
                        }
                    }
                }
                if (sortedActive.isEmpty() && filteredDone.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = null,
                                tint = NewTodoColors.Divider,
                                modifier = Modifier.size(64.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) "没有匹配的任务" else "还没有任务，在下方添加",
                                fontSize = AppFont.Body,
                                color = NewTodoColors.TextSecondary,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CardMarginHorizontal)
                    // 与窄屏对齐：添加框距离窗口底部同样留 48dp
                    .padding(
                        top = if (AppStyle.isSkin) AppStyle.sectionGap else 0.dp,
                        bottom = 48.dp,
                    )
            ) {
                Surface(
                    shape = RoundedCornerShape(CardRadius),
                    color = if (photo != null) AddBoxFillWallpaper else AddBoxFillSolid,
                    shadowElevation = if (AppStyle.isSkin && photo == null) AppStyle.taskElevation else 0.dp,
                    border = when {
                        AppStyle.isSkin -> BorderStroke(1.dp, AppStyle.taskBorderColor)
                        AppStyle.cardBorderWidth > 0.dp -> BorderStroke(AppStyle.cardBorderWidth, AppStyle.cardBorderColor)
                        else -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isDesktopPlatform) AddBoxHeight else PhoneAddBoxHeight),
                ) {
                    AddTaskInput(onAdd = { title -> viewModel.addTask(title) }, resetKey = viewModel.selectedListId.value)
                }
            }

            }
        }
    }

    if (planTaskId != null) {
        val pid = planTaskId
        CorpDatePicker(
            initialSelected = viewModel.tasks.find { it.id == pid }?.dueDate,
            onDismiss = { planTaskId = null },
            onPick = { millis -> if (pid != null) viewModel.setDueDate(pid, millis) },
        )
    }

    if (moveTaskId != null) {
        val tid = moveTaskId
        val currentListId = viewModel.tasks.find { it.id == tid }?.listId
        CorpDialog(
            title = "移动到列表",
            text = "选择要移动到的列表",
            onDismiss = { moveTaskId = null },
            content = {
                if (viewModel.lists.value.isEmpty()) {
                    Text("暂无列表", fontSize = AppFont.Body, color = CorpMuted)
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        viewModel.lists.value.forEach { l ->
                            CorpMenuItem(
                                text = l.name,
                                selected = l.id == currentListId,
                                tag = "move_target_${l.id}",
                            ) {
                                if (tid != null) viewModel.moveTask(tid, l.id)
                                moveTaskId = null
                            }
                        }
                    }
                }
            },
        )
    }

    if (confirmDeleteTaskId != null) {
        CorpDialog(
            title = "删除任务",
            text = "确定删除该任务？此操作不可恢复。",
            onDismiss = { confirmDeleteTaskId = null },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                val id = confirmDeleteTaskId
                if (id != null) viewModel.deleteTask(id)
                confirmDeleteTaskId = null
            },
        )
    }

    if (showRenameList && list != null) {
        CorpDialog(
            title = "重命名列表",
            onDismiss = { showRenameList = false },
            confirmLabel = "确定",
            confirmEnabled = renameListText.isNotBlank(),
            onConfirm = {
                viewModel.renameList(list.id, renameListText)
                showRenameList = false
            },
            content = {
                CorpInput(
                    value = renameListText,
                    onValueChange = { renameListText = it },
                    label = "列表名称",
                    tag = "rename_input",
                )
            },
        )
    }

    // 返回键层级：内层 BackHandler 后注册者优先于 NarrowRoot 的页面级返回，先关面板再退页面
    SystemBackHandler(enabled = showThemePanel && list != null) { showThemePanel = false }
    SystemBackHandler(enabled = showEmojiPicker && list != null) { showEmojiPicker = false }

    if (showThemePanel && list != null) {
        ThemePanel(
            list = list,
            onTheme = { viewModel.setListTheme(list.id, it) },
            onBackground = { viewModel.setListBackground(list.id, it) },
            onCustomColor = { viewModel.setListCustomColor(list.id, it) },
            onCustomTheme = { bg, tc -> viewModel.setListCustomTheme(list.id, bg, tc) },
            onDismiss = { showThemePanel = false },
        )
    }

    if (showDeleteList && list != null) {
        CorpDialog(
            title = "删除列表",
            text = "确定删除「${list.name}」及其全部任务？此操作不可恢复。",
            onDismiss = { showDeleteList = false },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                viewModel.deleteList(list.id)
                showDeleteList = false
            },
        )
    }

    EmojiPickerDialog(
        visible = showEmojiPicker && list != null,
        onDismiss = { showEmojiPicker = false },
        onPick = { emoji ->
            list?.let { viewModel.setListIcon(it.id, emoji) }
            showEmojiPicker = false
        },
        onClear = {
            list?.let { viewModel.setListIcon(it.id, null) }
            showEmojiPicker = false
        },
    )
}

@Composable
private fun CircularCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    hoverEffect: String = "brighten",
    tag: String = "",
    /** 悬停在反色行（黑底）上时，勾选圈整体反成白线白底 */
    dark: Boolean = false,
    /** 由任务行给来的完成时间轴 0→1，四套皮肤各自翻译成不同的表现 */
    fxp: Float = 0f,
) {
    val plain = AppStyle.isSkin
    // 勾一律「写」出来，只是四套笔速不同：简洁最快、自然最慢
    val markDuration = when {
        AppStyle.isPlain -> 120
        AppStyle.isSoft -> 240
        AppStyle.isOrganic -> 300
        else -> 200
    }
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = markDuration, easing = FastOutSlowInEasing),
        label = "mark_write",
    )
    // 勾的出现方式：柔和带一点过冲，其余随即落笔
    val softPop by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = 700f),
        label = "mark_pop",
    )
    val markScale = if (AppStyle.isSoft) 0.55f + 0.45f * softPop else 1f
    // 圈本身要有明显回应：四套都给一次可见的胀缩，简洁那套压到最短最快
    val fxScale = when {
        fxp <= 0f || fxp >= 1f -> 1f
        AppStyle.isPlain -> 1f + 0.16f * sin(PI.toFloat() * fxp)
        AppStyle.isSoft -> 1f + 0.24f * sin(PI.toFloat() * fxp)
        AppStyle.isOrganic -> 1f + 0.12f * sin(PI.toFloat() * fxp)
        else -> 1f + 0.18f * sin(PI.toFloat() * fxp)
    }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val ringColor = when {
        dark && checked -> Color.White
        dark -> Color.White.copy(alpha = 0.85f)
        checked -> NewTodoColors.Primary
        // 皮肤下悬停统一给主色（原先只有 brighten 走次级文字色，柔和的浅灰圈几乎没有反馈）
        plain && hovered -> AppStyle.accent
        hovered && hoverEffect == "outline" -> NewTodoColors.Primary
        hovered && hoverEffect == "tint" -> NewTodoColors.Primary
        hovered && hoverEffect == "brighten" -> NewTodoColors.TextSecondary
        else -> IconInactive
    }
    val hoverScale by animateFloatAsState(
        // 新皮肤：悬停时轻微放大，给扁平勾选圈一点回应（自然风格放大更明显）
        targetValue = when {
            dark || !hovered -> 1f
            plain -> if (AppStyle.isOrganic) 1.14f else 1.08f
            hoverEffect == "brighten" -> 1.15f
            else -> 1f
        },
        animationSpec = tween(150),
    )
    val fillColor = when {
        dark && checked -> Color.White.copy(alpha = progress)
        dark -> Color.Transparent
        checked -> NewTodoColors.Primary.copy(alpha = progress)
        // 悬停底：压到不透明卡片色上，避免半透明主色在卡片上糊成灰
        plain && hovered -> if (AppStyle.isSoft) AppStyle.accent.copy(alpha = 0.16f) else AppStyle.accent.copy(alpha = 0.10f)
        hovered && hoverEffect == "tint" -> NewTodoColors.Primary.copy(alpha = 0.18f)
        hovered && hoverEffect == "brighten" -> Color.White.copy(alpha = 0.35f)
        hovered && hoverEffect == "outline" -> NewTodoColors.Primary.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    val markShape = RoundedCornerShape(AppStyle.radius(9.dp))
    val visualSize = if (isDesktopPlatform) 18.dp else PhoneCheckboxSize
    // 触控区放到移动端标准 48dp：圈只有 20dp，直接拿它当点击目标，手指按不准
    val touchSize = if (isDesktopPlatform) 18.dp else PhoneTouchTarget
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(touchSize)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null) { onToggle() }
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
    ) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(visualSize)
            .border(
                width = if (plain && hovered && !checked && !dark) 2.dp
                        else if (hovered && hoverEffect == "outline" && !dark) 2.dp else 1.5.dp,
                color = if (plain && hovered && !checked && !dark) AppStyle.accent else ringColor,
                shape = markShape,
            )
            .background(color = fillColor, shape = markShape)
            .scale(hoverScale * fxScale),
    ) {
        // 完成特效层：画布用 requiredSize 突破 18dp 约束，径向溢出在行内留白里，
        // 不影响布局与行高（行高 44dp，上下各留 13dp）。
        if (fxp > 0f && fxp < 1f) {
            val fxColor = if (dark) Color.White else NewTodoColors.Primary
            Canvas(Modifier.requiredSize(52.dp)) {
                val c = center
                val unit = size.minDimension / 52f
                val r0 = 9f * unit
                when {
                    // 企业简洁：一道很短的环，闪一下就走
                    AppStyle.isPlain -> {
                        drawCircle(
                            color = fxColor.copy(alpha = 0.38f * (1f - fxp)),
                            radius = r0 + 8f * unit * fxp,
                            center = c,
                            style = Stroke(width = 1.5f * unit),
                        )
                    }
                    // 柔和：更宽更淡的柔光环，扩散距离也更大
                    AppStyle.isSoft -> {
                        drawCircle(
                            color = fxColor.copy(alpha = 0.24f * (1f - fxp)),
                            radius = r0 + 14f * unit * fxp,
                            center = c,
                            style = Stroke(width = 4f * unit),
                        )
                    }
                    // 自然有机：墨渍渗开（实心淡墨 + 一圈细边），不是规整的涟漪
                    AppStyle.isOrganic -> {
                        drawCircle(
                            color = fxColor.copy(alpha = 0.16f * (1f - fxp)),
                            radius = r0 + 6f * unit * fxp,
                            center = c,
                        )
                        drawCircle(
                            color = fxColor.copy(alpha = 0.24f * (1f - fxp)),
                            radius = r0 + 10f * unit * fxp,
                            center = c,
                            style = Stroke(width = 1f * unit),
                        )
                    }
                    // 默认：一道清晰的主色环
                    else -> {
                        drawCircle(
                            color = fxColor.copy(alpha = 0.50f * (1f - fxp)),
                            radius = r0 + 9f * unit * fxp,
                            center = c,
                            style = Stroke(width = 1.6f * unit),
                        )
                    }
                }
            }
        }
        if (progress > 0.01f) {
            // 四套皮肤都改成「笔画写出」，只是笔速和笔宽不同：
            // 简洁 120ms 一笔落下，默认 200ms，柔和 240ms 带过冲，自然 300ms 慢慢写
            val markStroke = when {
                AppStyle.isPlain -> 2.2f
                AppStyle.isSoft -> 2.4f
                AppStyle.isOrganic -> 1.8f
                else -> 2.0f
            }
            Canvas(Modifier.size(visualSize).scale(markScale)) {
                val w = size.width
                val h = size.height
                val mark = Path().apply {
                    moveTo(w * 0.28f, h * 0.52f)
                    lineTo(w * 0.43f, h * 0.67f)
                    lineTo(w * 0.74f, h * 0.35f)
                }
                val measure = PathMeasure().apply { setPath(mark, false) }
                val head = Path()
                measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), head, true)
                drawPath(
                    path = head,
                    color = NewTodoColors.White,
                    style = Stroke(
                        width = markStroke.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
    }
}

// ---------------- 添加任务输入 ----------------

@Composable
private fun AddTaskInput(
    onAdd: (String) -> Unit,
    iconColor: Color = NewTodoColors.Primary,
    iconInactiveColor: Color = NewTodoColors.TextSecondary,
    inputTextColor: Color = NewTodoColors.TextPrimary,
    placeholderColor: Color = NewTodoColors.TextSecondary,
    resetKey: Any? = null,
) {
    var text by remember(resetKey) { mutableStateOf("") }
    // 添加任务整条也是一个可点区域：鼠标压上来给一层很淡的底，告诉用户「点这里就能写」
    val rowInteraction = remember { MutableInteractionSource() }
    val rowHovered by rowInteraction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (rowHovered) AppStyle.taskHoverOn(AddBoxFillSolid, 1f) else Color.Transparent,
                // 悬停底跟着卡片圆角走，否则方形底会在四角溢出
                RoundedCornerShape(CardRadius),
            )
            .hoverable(rowInteraction)
            .padding(
                start = if (isDesktopPlatform) 12.dp else 8.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                // 手机端加号的可点区域放到 40dp（图标本身 24dp），18dp 的小图标在触屏上按不中
                .size(if (isDesktopPlatform) 24.dp else 40.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = text.isNotBlank(),
                ) {
                    onAdd(text)
                    text = ""
                }
                .testTag("add_task_btn"),
            contentAlignment = Alignment.CenterStart,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "添加",
                tint = if (text.isNotBlank()) iconColor else iconInactiveColor,
                modifier = Modifier.size(if (isDesktopPlatform) 18.dp else 24.dp),
            )
        }
        // 任务标题起点 = 边距20 + 描边1 + 行内12 + 勾选圈24 + 12 = 69；
        // 这里 12 + 图标18 + 间距18 = 48，加边距与描边同样落在 69，输入框文字与任务标题共享同一条左缘
        // 手机端：8 + 40 + 8 = 56，与任务卡里的文字左缘（2 + 48 + 6 = 56）对齐
        Spacer(Modifier.width(if (isDesktopPlatform) (if (AppStyle.isSkin) 18.dp else 14.dp) else 8.dp))
        BasicTextField(
            value = text,
            onValueChange = { newValue ->
                if (newValue.contains('\n')) {
                    val clean = newValue.replace("\n", "")
                    if (clean.isNotBlank()) {
                        onAdd(clean)
                    }
                    text = ""
                } else {
                    text = newValue
                }
            },
            modifier = Modifier.weight(1f).testTag("add_task_input"),
            textStyle = TextStyle(fontSize = AppFont.Subtitle, color = inputTextColor, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) {
                        Text(
                            text = "添加到任务",
                            fontSize = AppFont.Subtitle,
                            color = placeholderColor,
                        )
                    }
                    innerTextField()
                }
            },
        )

    }
}

// ---------------- 共用头部组件 ----------------

// 单击改名标题：点标题就地变输入框 → 回车/失焦保存、Esc 取消、空名不保存；光标默认落在末尾
@Composable
private fun EditableListTitle(
    title: String,
    onRename: (String) -> Unit,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    color: Color,
    modifier: Modifier = Modifier,
    lineHeight: TextUnit = TextUnit.Unspecified,
    tag: String? = null,
) {
    var editing by remember { mutableStateOf(false) }
    // 用 TextFieldValue 而非 String：String 版本无法指定光标位置，安卓上光标会落在开头，
    // 输入字符被插到最前（实测 "Green" 输入 2 变成 "2Green"）
    var field by remember { mutableStateOf(TextFieldValue(title, TextRange(title.length))) }
    // 改名成功（title 变化）或切换列表后，草稿同步为最新名字；编辑中不打断输入
    LaunchedEffect(title) {
        if (!editing) field = TextFieldValue(title, TextRange(title.length))
    }
    val textInteraction = remember { MutableInteractionSource() }
    if (editing) {
        val requester = remember { FocusRequester() }
        // BasicTextField 刚进组合时 onFocusEvent 会先以 hasFocus=false 回调一次，
        // 若不记录「曾经拿到过焦点」，会立刻走失焦分支把编辑框关掉（表现为点一下闪没）
        var focusedOnce by remember { mutableStateOf(false) }
        BasicTextField(
            value = field,
            onValueChange = { field = it },
            singleLine = true,
            textStyle = TextStyle(fontSize = fontSize, fontWeight = fontWeight, color = color, fontFamily = AppStyle.titleFontFamily, lineHeight = lineHeight),
            // 光标跟随标题色：深色头部=白色（可读），浅色头部自动转深色，避免白底白光标看不见
            cursorBrush = SolidColor(color),
            modifier = modifier
                .focusRequester(requester)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.Escape -> {
                            editing = false
                            field = TextFieldValue(title, TextRange(title.length))
                            true
                        }
                        Key.Enter, Key.NumPadEnter -> {
                            editing = false
                            val name = field.text.trim()
                            if (name.isNotBlank() && name != title) onRename(name)
                            true
                        }
                        else -> false
                    }
                }
                .onFocusEvent { state ->
                    if (state.hasFocus) {
                        focusedOnce = true
                    } else if (focusedOnce && editing) {
                        // 拿到过焦点后再点别处失焦，才视为提交
                        focusedOnce = false
                        editing = false
                        val name = field.text.trim()
                        if (name.isNotBlank() && name != title) onRename(name)
                    }
                },
            decorationBox = { inner ->
                Column {
                    inner()
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(color.copy(alpha = 0.7f)),
                    )
                }
            },
        )
        // 等一帧再抢焦点：节点未 placed 时 requestFocus 会抛异常
        LaunchedEffect(Unit) {
            withFrameNanos { }
            runCatching { requester.requestFocus() }
        }
    } else {
        // 标题可点改名，hover 时给一块浅底（彩色头部上用白色提亮，避免灰块发脏）
        val titleHovered by textInteraction.collectIsHoveredAsState()
        val titleHoverBg = when {
            !titleHovered -> Color.Transparent
            color.luminance() > 0.5f -> Color.White.copy(alpha = 0.16f)
            else -> AppStyle.hoverFill
        }
        // 外层只负责吃 weight（撑满剩余宽度），内层 Text 自己按文字宽度取景：
        // 这样 hover 灰底与点击区都只包住文字本身，不会在标题后面拖一条通栏灰带
        Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
            Text(
                text = title,
                fontSize = fontSize,
                fontWeight = fontWeight,
                color = color,
                fontFamily = AppStyle.titleFontFamily,
                lineHeight = lineHeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(titleHoverBg)
                    .hoverable(textInteraction)
                    .clickable(interactionSource = textInteraction, indication = null) {
                        field = TextFieldValue(title, TextRange(title.length))
                        editing = true
                    }
                    .then(if (tag != null) Modifier.testTag(tag) else Modifier),
            )
        }
    }
}

@Composable
private fun HeaderBar(
    title: String,
    backgroundColor: Color,
    titleColor: Color,
    modifier: Modifier = Modifier,
    backgroundPhoto: DrawableResource? = null,
    titleTag: String? = null,
    titleSize: TextUnit = HeaderTitleSize,
    titleWeight: FontWeight = FontWeight.SemiBold,
    titleIcon: String? = null,
    showDivider: Boolean = true,
    onRename: ((String) -> Unit)? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    verticalPadding: Dp = NewTodoSpacing.Md,
    horizontalPadding: Dp? = null,
    /** 侧栏用它做「文字与齿轮贴着图标底边」的底对齐；其他头部保持垂直居中 */
    rowAlignment: Alignment.Vertical = Alignment.CenterVertically,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    // 侧栏是独立列，自己维持 16；列表页头部跟任务卡片一起走 20，两者不必强行统一
    val padH = horizontalPadding ?: if (AppStyle.isSkin) CardMarginHorizontal else NewTodoSpacing.Lg
    Column(modifier = modifier.fillMaxWidth()) {
        Box {
            if (backgroundPhoto != null) {
                Image(
                    painter = painterResource(backgroundPhoto),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(Modifier.matchParentSize().background(HeaderOverlay))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (backgroundPhoto == null) backgroundColor else Color.Transparent)
                    // 皮肤下头部左右边距与任务卡片一致（20），头部控件与内容共享同一条容器边
                    .padding(
                        horizontal = padH,
                        vertical = verticalPadding,
                    ),
                verticalAlignment = rowAlignment,
            ) {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(NewTodoSpacing.Md))
                }
                if (titleIcon != null) {
                    Text(
                        text = titleIcon,
                        fontSize = 20.sp,
                        modifier = Modifier.align(rowAlignment),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                if (onRename != null) {
                    EditableListTitle(
                        title = title,
                        onRename = onRename,
                        fontSize = titleSize,
                        fontWeight = titleWeight,
                        color = titleColor,
                        // 行高压紧到字号的 1.15 倍：默认行高在字形下留了半行空隙，
                        // 底对齐时会看起来"没贴到底"——压紧后文字底边才是真的贴着图标底边
                        modifier = Modifier
                            .weight(1f)
                            .align(rowAlignment),
                        lineHeight = titleSize * 1.15f,
                        tag = titleTag,
                    )
                } else {
                    Text(
                        text = title,
                        fontSize = titleSize,
                        fontWeight = titleWeight,
                        color = titleColor,
                        fontFamily = AppStyle.titleFontFamily,
                        lineHeight = titleSize * 1.15f,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .align(rowAlignment)
                            .then(if (titleTag != null) Modifier.testTag(titleTag) else Modifier),
                    )
                }
                trailing()
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        when {
                            // 极简风格：白底头部下沿用 1px 黑线，与卡片描边同色
                            AppStyle.isSkin && backgroundPhoto == null && titleColor != NewTodoColors.White -> AppStyle.hairline
                            backgroundPhoto != null || titleColor == NewTodoColors.White -> HeaderDivider
                            else -> NewTodoColors.Divider
                        }
                    ),
            )
        }
    }
}

@Composable
private fun HeaderActionButton(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    onClick: () -> Unit,
    tag: String? = null,
    background: Color = Color.Transparent,
    iconSize: Dp = 17.dp,
    // 侧栏需要把齿轮压到与图标同一条底边，所以外部要塞 RowScope 的 align
    modifier: Modifier = Modifier,
) {
    // 桌面端收小一档；手机端 44dp，贴近 To Do 的头部图标触控尺寸
    val boxSize = if (isDesktopPlatform) 30.dp else PhoneHeaderButton
    val actualIconSize = if (isDesktopPlatform) iconSize else maxOf(iconSize, 20.dp)
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    // 图标是白 => 头部是深色/壁纸，hover 只能用半透明白提亮，铺浅灰会把白图标吞掉；
    // 浅色头部（黑图标）用灰底。四条风格都要有反馈，不能再按 isSkin 分支漏掉默认风格。
    val fill = when {
        !hovered -> background
        tint.luminance() > 0.5f -> Color.White.copy(alpha = 0.16f)
        else -> AppStyle.hoverFill
    }
    // 新皮肤：hover 时圆角与图标一起「呼吸」，柔和风格放大更明显
    val iconScale by animateFloatAsState(
        targetValue = if (AppStyle.isSkin && hovered) 1.08f else 1f,
        animationSpec = tween(150),
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .padding(start = if (isDesktopPlatform) NewTodoSpacing.Sm else 2.dp)
            .size(boxSize)
            .clip(RoundedCornerShape(HeaderActionRadius))
            .background(fill)
            .hoverable(interaction)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) { onClick() },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(actualIconSize).scale(iconScale),
        )
    }
}

// ---------------- 已完成胶囊（两端共用） ----------------

@Composable
private fun CompletedPill(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onWallpaper: Boolean,
    modifier: Modifier = Modifier,
) {
    val plain = AppStyle.isSkin
    val fill = when {
        // 皮肤下胶囊与任务行同一级表面，靠描边而不是半透明白区分层次
        plain -> AppStyle.surface
        onWallpaper -> PillFillWallpaper
        else -> PillFillSolid
    }
    val textColor = when {
        plain -> AppStyle.textPrimary
        onWallpaper -> PillTextWallpaper
        else -> PillTextSolid
    }
    val pillShape = RoundedCornerShape(AppStyle.radius(PillHeight / 2))
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    // 柔和抬升、自然上浮，简洁与默认不动
    val pillLift by animateDpAsState(
        targetValue = if (plain && hovered) AppStyle.hoverLift else 0.dp,
        animationSpec = tween(150),
    )
    Row(
        modifier = modifier
            // 手机端胶囊抬到 40dp：31dp 在触屏上偏窄，点起来要瞄
            .heightIn(min = if (isDesktopPlatform) PillHeight else 40.dp)
            .graphicsLayer { translationY = -pillLift.toPx() }
            // 投影必须画在 clip 之前，否则会被裁掉
            .shadow(
                elevation = if (plain) (if (AppStyle.isSoft) 1.dp + AppStyle.hoverElevation else 0.dp) else 0.dp,
                shape = pillShape,
                clip = false,
            )
            // 已完成胶囊：浅色胶囊往上叠灰，深色胶囊（默认风格的主色胶囊）叠灰等于没变，
            // 只能直接压深一档，否则永远"太亮"
            .background(
                if (hovered) {
                    if (fill.luminance() < 0.5f) mix(fill, Color(0xFF000000), 0.30f)
                    else AppStyle.taskHoverOn(fill, 1.1f)
                } else fill,
                pillShape,
            )
            .border(if (plain) 1.dp else 0.dp, if (plain) AppStyle.taskBorderColor else Color.Transparent, pillShape)
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) { onToggle() }
            .padding(horizontal = if (isDesktopPlatform) NewTodoSpacing.Md else PhoneTaskCardPadH)
            .testTag("completed_pill"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = if (plain) AppStyle.textSecondary else textColor,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(NewTodoSpacing.Sm))
        Text(
            text = "已完成 $count",
            fontSize = AppFont.Body,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}

// ---------------- 汉堡抽屉（PC 端） ----------------

@Composable
private fun NavDrawer(
    viewModel: NewTodoViewModel,
    onDismiss: () -> Unit,
    onOpenList: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val hideEmpty = viewModel.settings.data.value.hideEmptyLists
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showRenameList by remember { mutableStateOf(false) }
    var renameListText by remember { mutableStateOf("") }
    var renameTargetId by remember { mutableStateOf<String?>(null) }
    var showDeleteList by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf<String?>(null) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var emojiTargetId by remember { mutableStateOf<String?>(null) }
    val navDrag = remember { NavListDragState() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = AppStyle.dialogScrim))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDismiss() }
            .testTag("nav_drawer"),
    ) {
        Row {
            Column(
                modifier = Modifier
                    .width(DrawerWidth)
                    .fillMaxHeight()
                    .background(if (AppStyle.isSkin) AppStyle.sidebarBackground else NewTodoColors.SidebarBackground)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { },
            ) {
                val closeInteraction = remember { MutableInteractionSource() }
                val closeHovered by closeInteraction.collectIsHoveredAsState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 8.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(HeaderActionRadius))
                            .background(
                                if (closeHovered) {
                                    if (AppStyle.isSkin) AppStyle.hoverFill else Color(0x14000000)
                                } else Color.Transparent
                            )
                            .hoverable(closeInteraction)
                            .clickable(
                                interactionSource = closeInteraction,
                                indication = null,
                            ) { onDismiss() }
                            .testTag("nav_close"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "关闭菜单",
                            tint = NewTodoColors.TextSecondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    // 抽屉头部：图标、标题、齿轮三者底边压同一条线（原来垂直居中，标题悬在图标腰部）
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Image(
                        painter = appLogoPainter(viewModel),
                        contentDescription = null,
                        modifier = Modifier
                            .size(58.5.dp)
                            .align(Alignment.Bottom),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "New Todo",
                        fontSize = 23.04.sp,
                        lineHeight = 23.04.sp * 1.15f,
                        color = NewTodoColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.Bottom),
                    )
                    Spacer(Modifier.weight(1f))
                    HeaderActionButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "设置",
                        tint = NewTodoColors.TextSecondary,
                        onClick = onOpenSettings,
                        tag = "nav_settings_entry",
                        modifier = Modifier.align(Alignment.Bottom),
                    )
                }
                // 抽屉里的搜索框：鼠标移上去底色加深一档，提示它是个可输入的框
                val navSearchInteraction = remember { MutableInteractionSource() }
                val navSearchHovered by navSearchInteraction.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .height(36.dp)
.background(if (navSearchHovered) AppStyle.hoverFill else AppStyle.inputFill, RoundedCornerShape(AppStyle.radius(4.dp)))
                        .hoverable(navSearchInteraction)
                        .border(
                            width = 1.dp,
                            color = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                            shape = RoundedCornerShape(AppStyle.radius(4.dp)),
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = AppFont.Caption, color = NewTodoColors.TextPrimary),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text("搜索", fontSize = AppFont.Caption, color = NewTodoColors.TextSecondary)
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val visible = viewModel.lists.value.filter { list ->
                    !list.isHidden &&
(!hideEmpty || (viewModel.listTaskCounts.value[list.id] ?: 0) > 0) &&
                        (searchQuery.isBlank() ||
                        list.name.contains(searchQuery, ignoreCase = true) ||
                        viewModel.allTasks.value.any { it.listId == list.id && it.title.contains(searchQuery, ignoreCase = true) })
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    visible.forEachIndexed { index, list ->
                        val count = viewModel.listTaskCounts.value[list.id] ?: 0
                        NavListRow(
                            list = list,
                            count = count,
                            index = index,
                            listSize = visible.size,
                            isSelected = list.id == viewModel.selectedListId.value,
                            dragState = navDrag,
                            onClick = { onOpenList(list.id) },
                            onReorder = { from, to ->
                                if (from in visible.indices && to in visible.indices) {
                                    val ids = visible.map { it.id }.toMutableList()
                                    ids.add(to, ids.removeAt(from))
                                    viewModel.applyListDisplayOrder(ids)
                                }
                            },
                            onRename = {
                                renameTargetId = list.id
                                renameListText = list.name
                                showRenameList = true
                            },
                            onPickEmoji = {
                                emojiTargetId = list.id
                                showEmojiPicker = true
                            },
                            onTogglePin = { viewModel.setListPinned(list.id, !list.pinned) },
                            onDuplicate = { viewModel.duplicateList(list.id) },
                            onArchive = {
                                if (list.id == viewModel.selectedListId.value) onDismiss()
                                viewModel.setListArchived(list.id, true)
                            },
                            onDelete = {
                                deleteTargetId = list.id
                                showDeleteList = true
                            },
                            nameSize = AppFont.Body,
                            countSize = AppFont.Caption,
                            emojiSize = 16.sp,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .height(1.dp)
                        .fillMaxWidth()
                        .background(if (AppStyle.isSkin) AppStyle.hairline else NewTodoColors.Divider),
                )
                val addListInteraction = remember { MutableInteractionSource() }
                val addListHovered by addListInteraction.collectIsHoveredAsState()
                val addListOnDark = addListHovered
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(if (addListOnDark) AppStyle.hoverFillStrong else Color.Transparent)
                        .hoverable(addListInteraction)
                        .clickable(
                            interactionSource = addListInteraction,
                            indication = null,
                        ) { viewModel.addList("新列表") { id -> onOpenList(id) } }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Add,
                            null,
                            tint = if (addListOnDark) AppStyle.hoverText else NewTodoColors.TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "新建列表",
                        fontSize = AppFont.Caption,
                        color = if (addListOnDark) AppStyle.hoverText else NewTodoColors.TextPrimary,
                    )
                }
            }
            // 极简扁平风格：抽屉与内容区之间用 1px 黑线划分
            if (AppStyle.isSkin) {
                Box(Modifier.width(1.dp).fillMaxHeight().background(AppStyle.hairline))
            }
        }
    }

    if (showRenameList && renameTargetId != null) {
        CorpDialog(
            title = "重命名列表",
            onDismiss = { showRenameList = false },
            confirmLabel = "确定",
            confirmEnabled = renameListText.isNotBlank(),
            onConfirm = {
                val id = renameTargetId
                if (id != null) viewModel.renameList(id, renameListText)
                showRenameList = false
            },
            content = {
                CorpInput(
                    value = renameListText,
                    onValueChange = { renameListText = it },
                    label = "列表名称",
                    tag = "rename_input",
                )
            },
        )
    }
    if (showDeleteList && deleteTargetId != null) {
        CorpDialog(
            title = "删除列表",
            text = "确定删除该列表及其全部任务？此操作不可恢复。",
            onDismiss = { showDeleteList = false },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                val id = deleteTargetId
                if (id != null) viewModel.deleteList(id)
                showDeleteList = false
            },
        )
    }
    SystemBackHandler(enabled = showEmojiPicker && emojiTargetId != null) { showEmojiPicker = false }
    EmojiPickerDialog(
        visible = showEmojiPicker && emojiTargetId != null,
        onDismiss = { showEmojiPicker = false },
        onPick = { emoji ->
            val id = emojiTargetId
            if (id != null) viewModel.setListIcon(id, emoji)
            showEmojiPicker = false
        },
        onClear = {
            val id = emojiTargetId
            if (id != null) viewModel.setListIcon(id, null)
            showEmojiPicker = false
        },
    )
}

// ---------------- Helpers ----------------

private fun formatDate(millis: Long): String {
    val c = java.util.Calendar.getInstance()
    c.timeInMillis = millis
    val month = c.get(java.util.Calendar.MONTH) + 1
    val day = c.get(java.util.Calendar.DAY_OF_MONTH)
    return "${month}月${day}日"
}
// ---------------- 主题面板 ----------------

@Composable
private fun ThemePanel(
    list: TodoList,
    onTheme: (String) -> Unit,
    onBackground: (String?) -> Unit,
    onCustomColor: (Long) -> Unit,
    onCustomTheme: (Long, Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var showCustomColor by remember { mutableStateOf(false) }
    var showCustomTheme by remember { mutableStateOf(false) }
    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = false, dismissOnClickOutside = false),
    ) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        val overlayAlpha by animateFloatAsState(
            targetValue = if (shown) 1f else 0f,
            animationSpec = tween(240),
        )
        val panelOffset by animateDpAsState(
            targetValue = if (shown) 0.dp else 16.dp,
            animationSpec = tween(240),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = AppStyle.dialogScrim * overlayAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    // 手机端面板抬到 72% 屏高：色块放大后一半屏高要滚很多
                    .fillMaxHeight(if (isDesktopPlatform) 0.5f else 0.72f)
                    .offset(y = panelOffset)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { },
                color = SoftCard,
                shape = RoundedCornerShape(topStart = AppStyle.sheetRadius, topEnd = AppStyle.sheetRadius),
                border = if (AppStyle.isSkin) BorderStroke(AppStyle.dialogBorderWidth, AppStyle.dialogBorderColor) else null,
                shadowElevation = AppStyle.dialogElevation,
            ) {
                Column(modifier = Modifier.testTag("theme_panel").fillMaxSize()) {
                    // 固定标题：不随下方内容滚动
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("选择主题", fontSize = AppFont.Title, fontWeight = FontWeight.SemiBold, color = SoftText)
                        Spacer(Modifier.weight(1f))
                        val closeInteraction = remember { MutableInteractionSource() }
                        val closeHovered by closeInteraction.collectIsHoveredAsState()
                        Box(
                            modifier = Modifier
                                .size(if (isDesktopPlatform) 36.dp else PhoneHeaderButton)
                                .clip(RoundedCornerShape(AppStyle.radius(18.dp)))
                                .background(
                                    if (closeHovered) {
                                        if (AppStyle.isSkin) AppStyle.hoverFill else Color(0x14000000)
                                    } else Color.Transparent,
                                )
                                .hoverable(closeInteraction)
                                .clickable(
                                    interactionSource = closeInteraction,
                                    indication = null,
                                ) { onDismiss() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "关闭",
                                tint = SoftMuted,
                                modifier = Modifier.size(if (isDesktopPlatform) 18.dp else 22.dp),
                            )
                        }
                    }
                    // 可滚动内容
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                    ) {
                        Text("纯色", fontSize = AppFont.Caption, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ListThemes.filter { !it.isLight }.forEach { t ->
                            val selected = list.themeId == t.id
                            val swatchShape = RoundedCornerShape(AppStyle.radius(10.dp))
                            Box(
                                modifier = Modifier
                                    // 手机端主题色块 36dp，30dp 在触屏上点不准
                                    .size(if (isDesktopPlatform) 30.dp else 36.dp).themeTileHover()
.background(Color(t.topColor), swatchShape)

                                    .border(
                                        width = themeSwatchBorderWidth(selected),
                                        color = themeSwatchBorderColor(selected),
                                        shape = swatchShape,
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) { onTheme(t.id) }
                                    .testTag("theme_color_${t.id}"),
                            )
                        }
                        // 自定义颜色：跟随预设色块自动换行
                        val customColorSelected = list.themeId == null && list.background == null &&
                            ListThemes.none { it.topColor == list.colorArgb }
                        Box(
                            modifier = Modifier
                                .size(30.dp).themeTileHover()
.background(if (customColorSelected) Color(list.colorArgb) else SoftCanvas, RoundedCornerShape(AppStyle.radius(10.dp)))

                                .border(
                                    width = themeSwatchBorderWidth(customColorSelected),
                                    color = themeSwatchBorderColor(customColorSelected),
                                    shape = RoundedCornerShape(AppStyle.radius(10.dp)),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { showCustomColor = true }
                                .testTag("theme_color_custom"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!customColorSelected) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "自定义颜色",
                                    tint = SoftMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("纯色 + 字体", fontSize = AppFont.Caption, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ListThemes.filter { it.isLight }.forEach { t ->
                            val selected = list.themeId == t.id
                            Box(
                                modifier = Modifier
                                    // 手机端主题色块 36dp，30dp 在触屏上点不准
                                    .size(if (isDesktopPlatform) 30.dp else 36.dp).themeTileHover()
.background(Color(t.bottomColor), RoundedCornerShape(AppStyle.radius(10.dp)))

                                    .border(
                                        width = themeSwatchBorderWidth(selected),
                                        color = themeSwatchBorderColor(selected),
                                        shape = RoundedCornerShape(AppStyle.radius(10.dp)),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) { onTheme(t.id) }
                                    .testTag("theme_color_${t.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                // 内圈显示字体色，让浅色块与深色块视觉体积一致（极简风格方角）
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            Color(t.topColor),
                                            RoundedCornerShape(AppStyle.radius(5.dp)),
                                        ),
                                )
                            }
                        }
                        // 自定义「纯色 + 字体」：背景色与文字色分别指定
                        val customFullSelected = list.themeId == null && list.textColor != null
                        Box(
                            modifier = Modifier
                                .size(30.dp).themeTileHover()
.background(if (customFullSelected) Color(list.colorArgb) else SoftCanvas, RoundedCornerShape(AppStyle.radius(10.dp)))

                                .border(
                                    width = themeSwatchBorderWidth(customFullSelected),
                                    color = themeSwatchBorderColor(customFullSelected),
                                    shape = RoundedCornerShape(AppStyle.radius(10.dp)),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { showCustomTheme = true }
                                .testTag("theme_color_custom_theme"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (customFullSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            Color(list.textColor!!),
                                            RoundedCornerShape(AppStyle.radius(5.dp)),
                                        ),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "自定义主题",
                                    tint = SoftMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    // 壁纸在两种风格下都可用，分组常显
                    Spacer(Modifier.height(16.dp))
                    Text("照片", fontSize = AppFont.Caption, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val customSelected = list.background?.startsWith("custom:") == true
                        val customPath = if (customSelected) list.background!!.removePrefix("custom:") else null
                        val customBitmap = if (customPath != null) remember(customPath) { fileImagePainter(customPath) } else null
                        ListBackgrounds.forEach { bg ->
                            val selected = list.background == bg.id
                            Image(
                                painter = painterResource(bg.thumb),
                                contentDescription = bg.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .themeTileHover()
                                    .clip(RoundedCornerShape(AppStyle.radius(10.dp)))
                                    .border(
                                        width = if (AppStyle.isSkin) 2.dp else if (selected) 3.dp else 0.dp,
                                        color = if (selected) if (AppStyle.isSkin) AppStyle.inkColor else SoftPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(AppStyle.radius(10.dp)),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) { onBackground(bg.id) }
                                    .testTag("theme_photo_${bg.id}"),
                            )
                        }
                        // 自定义加号：作为最后一个格子跟随图片自动换行，不另起一行
                        Box(
                            modifier = Modifier
                                .size(30.dp).themeTileHover()
.background(SoftCanvas, RoundedCornerShape(AppStyle.radius(10.dp)))

                                .border(
                                    width = themeSwatchBorderWidth(customSelected),
                                    color = themeSwatchBorderColor(customSelected),
                                    shape = RoundedCornerShape(AppStyle.radius(10.dp)),
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { pickCustomImageFile { path -> if (path != null) onBackground("custom:$path") } }
                                .testTag("theme_photo_custom"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (customBitmap != null) {
                                Image(
                                    painter = BitmapPainter(customBitmap),
                                    contentDescription = "自定义图片",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(AppStyle.radius(10.dp))),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "添加自定义图片",
                                    tint = SoftMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        // 自定义颜色面板：叠在遮罩层之上居中（预设色板 + HEX 输入）
        // 返回键先关子面板（在 ThemePanel 内部注册，优先于外层关整个面板的处理）
        SystemBackHandler(enabled = showCustomColor) { showCustomColor = false }
        if (showCustomColor) {
            var hexText by remember { mutableStateOf("#") }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (AppStyle.isSkin) AppStyle.dialogScrim else 0.30f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { showCustomColor = false },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth(0.86f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { },
                    color = SoftCard,
                    shape = RoundedCornerShape(AppStyle.sheetRadius),
                    border = if (AppStyle.isSkin) BorderStroke(AppStyle.dialogBorderWidth, AppStyle.dialogBorderColor) else null,
                    shadowElevation = AppStyle.dialogElevation,
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("自定义颜色", fontSize = AppFont.Title, fontWeight = FontWeight.SemiBold, color = SoftText)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CustomColorPalette.forEach { argb ->
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
.background(Color(argb), RoundedCornerShape(AppStyle.radius(13.dp)))
                                        .then(
                                            if (AppStyle.isSkin) Modifier.border(1.dp, AppStyle.controlBorderColor, RoundedCornerShape(AppStyle.radius(13.dp)))
                                            else Modifier
                                        )
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                        ) {
                                            hexText = "#" + argb.toString(16).takeLast(6).uppercase()
                                        }
                                        .testTag("custom_color_swatch_$argb"),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = hexText,
                            onValueChange = { hexText = it },
                            singleLine = true,
                            label = { Text("HEX，例如 #2C855F", fontSize = AppFont.Body) },
                            shape = RoundedCornerShape(AppStyle.radius(8.dp)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = if (AppStyle.isSkin) AppStyle.accent else SoftPrimary,
                                unfocusedBorderColor = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                                focusedLabelColor = if (AppStyle.isSkin) AppStyle.accent else SoftPrimary,
                                unfocusedLabelColor = if (AppStyle.isSkin) AppStyle.textSecondary else NewTodoColors.TextSecondary,
                                focusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                unfocusedTextColor = if (AppStyle.isSkin) AppStyle.textPrimary else NewTodoColors.TextPrimary,
                                cursorColor = if (AppStyle.isSkin) AppStyle.accent else SoftPrimary,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("custom_color_hex"),
                        )
                        val parsed = parseHexColor(hexText)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (parsed != null) "预览 $hexText" else "请输入 6 位 HEX（如 #2C855F）",
                                fontSize = AppFont.Caption,
                                color = SoftMuted,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { showCustomColor = false }) {
                                Text("取消", color = if (AppStyle.isSkin) AppStyle.inkColor else NewTodoColors.TextPrimary)
                            }
                            val okEnabled = parsed != null
                            Box(
                                modifier = Modifier
                                    .background(
                                        when {
                                            AppStyle.isSkin && okEnabled -> NewTodoColors.Primary
                                            AppStyle.isSkin -> AppStyle.surface
                                            okEnabled -> SoftPrimary
                                            else -> NewTodoColors.Divider
                                        }, RoundedCornerShape(AppStyle.radius(8.dp)))
                                    .then(
                                        // 主色填充态不再描边：强描边 + 主色底会显脏，只有禁用态才需要描边
                                        if (AppStyle.isSkin && !okEnabled) Modifier.border(
                                            1.dp,
                                            AppStyle.controlBorderColor,
                                            RoundedCornerShape(AppStyle.radius(8.dp)),
                                        ) else Modifier
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = okEnabled,
                                    ) {
                                        parsed?.let { onCustomColor(it) }
                                        showCustomColor = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    "确定",
                                    fontSize = AppFont.Body,
                                    color = if (AppStyle.isSkin) (if (okEnabled) Color.White else Color(0xFF8A8A8A)) else Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
        // 自定义「纯色 + 字体」面板：背景色与字体色分开设置
        SystemBackHandler(enabled = showCustomTheme) { showCustomTheme = false }
        if (showCustomTheme) {
            CustomThemeDialog(
                initialBackground = list.colorArgb,
                initialText = list.textColor ?: 0xFFFFFFFF,
                onDismiss = { showCustomTheme = false },
                onConfirm = { bg, tc ->
                    onCustomTheme(bg, tc)
                    showCustomTheme = false
                },
            )
        }
    }
    }
}

// 自定义颜色面板的预设色板 + HEX 解析
private val CustomColorPalette = listOf(
    0xFFFFFFFF, 0xFFF1F5F9, 0xFF94A3B8, 0xFF64748B, 0xFF1F2937, 0xFF000000,
    0xFFEF4444, 0xFFF97316, 0xFFF59E0B, 0xFFEAB308, 0xFF84CC16, 0xFF22C55E,
    0xFF10B981, 0xFF14B8A6, 0xFF06B6D4, 0xFF0EA5E9, 0xFF3B82F6, 0xFF6366F1,
    0xFF8B5CF6, 0xFFA855F7, 0xFFD946EF, 0xFFEC4899, 0xFFF43F5E, 0xFF2C855F,
)

private fun argbToHex(argb: Long): String = "#" + argb.toString(16).takeLast(6).uppercase()

/**
 * 自定义「纯色 + 字体」面板：背景色与字体色分别设置，带实时预览。
 * 点色板填充当前选中的那一行（背景 / 字体）。
 */
@Composable
private fun CustomThemeDialog(
    initialBackground: Long,
    initialText: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long) -> Unit,
) {
    var bgHex by remember { mutableStateOf(argbToHex(initialBackground)) }
    var textHex by remember { mutableStateOf(argbToHex(initialText)) }
    var activeRow by remember { mutableStateOf(0) } // 0 = 背景，1 = 字体
    val background = parseHexColor(bgHex)
    val textColor = parseHexColor(textHex)
    val ready = background != null && textColor != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (AppStyle.isSkin) AppStyle.dialogScrim else 0.30f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(0.9f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { },
            color = SoftCard,
            shape = RoundedCornerShape(AppStyle.sheetRadius),
            border = if (AppStyle.isSkin) BorderStroke(AppStyle.dialogBorderWidth, AppStyle.dialogBorderColor) else null,
            shadowElevation = AppStyle.dialogElevation,
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("自定义主题", fontSize = AppFont.Title, fontWeight = FontWeight.SemiBold, color = SoftText)
                Text("背景色与字体色分别设置", fontSize = AppFont.Caption, color = SoftMuted)

                ThemeColorRow(
                    label = "背景",
                    hex = bgHex,
                    color = background,
                    active = activeRow == 0,
                    onActivate = { activeRow = 0 },
                    onHexChange = { bgHex = it },
                    tag = "custom_theme_bg_hex",
                )
                ThemeColorRow(
                    label = "字体",
                    hex = textHex,
                    color = textColor,
                    active = activeRow == 1,
                    onActivate = { activeRow = 1 },
                    onHexChange = { textHex = it },
                    tag = "custom_theme_text_hex",
                )

                Text(
                    text = if (activeRow == 0) "点色块填充「背景」" else "点色块填充「字体」",
                    fontSize = AppFont.Micro,
                    color = SoftMuted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CustomColorPalette.forEach { argb ->
                        val dotShape = RoundedCornerShape(AppStyle.radius(12.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
.background(Color(argb), dotShape)
                                .border(1.dp, if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider, dotShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    if (activeRow == 0) bgHex = argbToHex(argb) else textHex = argbToHex(argb)
                                }
                                .testTag("custom_theme_swatch_$argb"),
                        )
                    }
                }

                // 实时预览
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
.background(background?.let { Color(it) } ?: Color.Transparent, RoundedCornerShape(AppStyle.radius(10.dp)))
                        .border(
                            1.dp,
                            if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                            RoundedCornerShape(AppStyle.radius(10.dp)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "待办事项预览",
                        fontSize = AppFont.Body,
                        fontWeight = FontWeight.Medium,
                        color = textColor?.let { Color(it) } ?: Color.White,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (ready) "" else "请输入 6 位 HEX",
                        fontSize = AppFont.Caption,
                        color = SoftMuted,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = if (AppStyle.isSkin) AppStyle.inkColor else NewTodoColors.TextPrimary)
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                when {
                                    AppStyle.isSkin && ready -> NewTodoColors.Primary
                                    AppStyle.isSkin -> AppStyle.surface
                                    ready -> SoftPrimary
                                    else -> NewTodoColors.Divider
                                }, RoundedCornerShape(AppStyle.radius(8.dp)))
                            .then(
                                if (AppStyle.isSkin) Modifier.border(
                                    1.dp,
                                    if (ready) Color.Transparent else AppStyle.controlBorderColor,
                                    RoundedCornerShape(AppStyle.radius(8.dp)),
                                ) else Modifier
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = ready,
                            ) {
                                if (background != null && textColor != null) onConfirm(background, textColor)
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "确定",
                            fontSize = AppFont.Body,
                            color = if (AppStyle.isSkin) (if (ready) Color.White else Color(0xFF8A8A8A)) else Color.White,
                        )
                    }
                }
            }
        }
    }
}

// 双色面板里的一行：标签 + 当前色圆点 + HEX 输入；点击整行切换为当前编辑对象
@Composable
private fun ThemeColorRow(
    label: String,
    hex: String,
    color: Long?,
    active: Boolean,
    onActivate: () -> Unit,
    onHexChange: (String) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (AppStyle.isSkin) (if (active) 2.dp else 1.dp) else if (active) 1.5.dp else 1.dp,
                color = if (AppStyle.isSkin) (if (active) AppStyle.accent else AppStyle.controlBorderColor)
                        else if (active) SoftPrimary else NewTodoColors.Divider,
                shape = RoundedCornerShape(AppStyle.radius(8.dp)),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onActivate() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
.background(color?.let { Color(it) } ?: Color.Transparent, RoundedCornerShape(AppStyle.radius(11.dp)))
                .border(
                    1.dp,
                    // 色点外环用中立边：色点自身的颜色才是信息，外环不该抢眼
                    if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                    RoundedCornerShape(AppStyle.radius(11.dp)),
                ),
        )
        Text(
            text = label,
            fontSize = AppFont.Caption,
            color = if (AppStyle.isSkin) (if (active) AppStyle.accent else AppStyle.textPrimary)
                    else if (active) SoftPrimary else SoftText,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
        )
        Spacer(Modifier.weight(1f))
        OutlinedTextField(
            value = hex,
            onValueChange = { onHexChange(it) },
            singleLine = true,
            textStyle = TextStyle(fontSize = AppFont.Caption, color = if (AppStyle.isSkin) AppStyle.textPrimary else SoftText),
            shape = RoundedCornerShape(AppStyle.radius(6.dp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (AppStyle.isSkin) AppStyle.accent else SoftPrimary,
                unfocusedBorderColor = if (AppStyle.isSkin) AppStyle.controlBorderColor else NewTodoColors.Divider,
                cursorColor = if (AppStyle.isSkin) AppStyle.accent else SoftPrimary,
                focusedContainerColor = AppStyle.inputFill,
                unfocusedContainerColor = AppStyle.inputFill,
            ),
            modifier = Modifier.width(112.dp).height(48.dp).testTag(tag),
        )
    }
}

private fun parseHexColor(text: String): Long? {
    val t = text.trim().removePrefix("#")
    if (t.length != 6) return null
    val v = t.toLongOrNull(16) ?: return null
    return 0xFF000000L or v
}

// ---------------- 设置页 ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPage(viewModel: NewTodoViewModel, onBack: () -> Unit) {
    val s = viewModel.settings.data.value
    var url by rememberSaveable { mutableStateOf(s.syncUrl) }
    var user by rememberSaveable { mutableStateOf(s.syncUsername) }
    var pass by rememberSaveable { mutableStateOf(s.syncPassword) }
    var savedMsg by rememberSaveable { mutableStateOf("") }
    var archiveDeleteId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(savedMsg) {
        if (savedMsg.isNotEmpty()) {
            kotlinx.coroutines.delay(3000)
            savedMsg = ""
        }
    }

    // 设置页是浅色底
    ApplySystemBarIcons(darkBackground = false)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppStyle.pageBackground)
            .navigationBarsPadding(),
    ) {
        // 顶部导航：白底、底部 1px 描边、无阴影
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CorpCard)
                // 白底铺到状态栏后面
                .statusBarsPadding()
                .height(64.dp)
                // 皮肤下与列表页头部共用同一套几何：外边距 20 + 控件前导 8 + 控件 30 + 间距 12，
                // 保证从列表进设置时返回按钮与标题不横跳
                .padding(
                    horizontal = if (AppStyle.isSkin) {
                        if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin
                    } else 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (AppStyle.isSkin) Spacer(Modifier.width(NewTodoSpacing.Sm))
            val backInteraction = remember { MutableInteractionSource() }
            val backHovered by backInteraction.collectIsHoveredAsState()
            Box(
                modifier = Modifier
                    .size(
                        if (isDesktopPlatform) (if (AppStyle.isSkin) 30.dp else 40.dp) else PhoneHeaderButton,
                    )
                    .clip(RoundedCornerShape(AppStyle.radius(8.dp)))
                    .background(if (backHovered) CorpRowHover else Color.Transparent)
                    .clickable(interactionSource = backInteraction, indication = null) { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = if (AppStyle.isSkin && backHovered) AppStyle.hoverText else CorpText,
                    modifier = Modifier.size(
                        if (isDesktopPlatform) (if (AppStyle.isSkin) 18.dp else 20.dp) else 24.dp,
                    ),
                )
            }
            Spacer(Modifier.width(if (AppStyle.isSkin) NewTodoSpacing.Md else NewTodoSpacing.Sm))
            Text(
                text = "设置",
                fontSize = AppFont.Title,
                fontWeight = FontWeight.SemiBold,
                color = CorpText,
                // 自然有机风格标题走衬线，与头部/列表标题保持一致；其余风格为 null = 系统无衬线
                fontFamily = AppStyle.titleFontFamily,
            )
        }
        // 头部与内容之间：极简风格用 1px 黑线分区，与其他头部保持一致
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(if (AppStyle.isSkin) AppStyle.hairline else CorpDivider),
        )

        // 单栏内容：上限 640dp，居中；皮肤下左右外距与列表页任务卡片一致（20）
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (AppStyle.isSkin) {
                        if (isDesktopPlatform) CardMarginHorizontal else PhonePageMargin
                    } else 16.dp,
                )
                // 顶部留白跟随卡片节奏：首卡与头部的距离 = 卡片之间的距离，滚动时节奏才不会断
                .padding(
                    top = AppStyle.settingsSectionGap,
                    bottom = 24.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            // 窄窗口（手机 / 桌面拖窄）时行内放不下「标签 + 控件」，这些行改成上下排
            val compact = maxWidth < 520.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppStyle.settingsSectionGap),
            ) {
                CorpCard(title = "常规") {
                    CorpSwitchRow(
                        label = "在顶部添加新任务",
                        checked = s.addNewTaskTop,
                        tag = "setting_switch_add_top",
                    ) {
                        viewModel.settings.update { it.copy(addNewTaskTop = !it.addNewTaskTop) }
                    }
                    CorpSwitchRow(
                        label = "点击星标后移至列表顶部",
                        checked = s.starTasksTop,
                        tag = "setting_switch_star_top",
                    ) {
                        viewModel.settings.update { it.copy(starTasksTop = !it.starTasksTop) }
                    }
                    CorpSwitchRow(
                        label = "删除前再次确认",
                        checked = s.confirmBeforeDelete,
                        tag = "setting_switch_confirm_delete",
                    ) {
                        viewModel.settings.update { it.copy(confirmBeforeDelete = !it.confirmBeforeDelete) }
                    }
                    CorpSwitchRow(
                        label = "隐藏空的列表",
                        checked = s.hideEmptyLists,
                        tag = "setting_switch_hide_empty",
                    ) {
                        viewModel.settings.update { it.copy(hideEmptyLists = !it.hideEmptyLists) }
                    }
                }

                CorpCard(title = "全局风格") {
                    // 四套风格各给一张缩略预览：直接看列表长什么样，比四个文字单选更贴题，
                    // 页面也因此只剩「开关」一种选择控件。点卡片即时生效。
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(
                            // 单表没有行内边距，预览需要自己让出上下呼吸，否则贴着区段带
                            vertical = if (AppStyle.settingsStructure == SettingsStructure.Sheet) 10.dp else 0.dp,
                        ),
                    ) {
                        StylePreviewGroup(
                            selected = s.uiStyle,
                            compact = compact,
                            onSelect = { style -> viewModel.settings.update { it.copy(uiStyle = style) } },
                        )
                    }
                }

                CorpCard(title = "全局特效") {
                    val swatchBlock: @Composable () -> Unit = {
                        CorpColorSwatches(
                            selectedHex = s.accentColor,
                            compact = compact,
                            onSelect = { hex -> viewModel.settings.update { it.copy(accentColor = hex) } },
                        )
                    }
                    if (!compact) {
                        CorpRow(label = "强调色调整") { swatchBlock() }
                    } else {
                        // 窄窗口色板比行宽，标签让到上一行，避免「强调色调整」被挤成竖排
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("强调色调整", fontSize = AppFont.Body, lineHeight = 20.sp, color = CorpText)
                            swatchBlock()
                        }
                    }
                    CorpRow(label = "自定义图标") {
                        CorpLinkButton(text = if (s.iconPath.isNullOrBlank()) "选择" else "更换") {
                            pickCustomImageFile { path ->
                                if (path != null) viewModel.settings.update { it.copy(iconPath = path) }
                            }
                        }
                        if (!s.iconPath.isNullOrBlank()) {
                            Spacer(Modifier.width(4.dp))
                            CorpLinkButton(text = "默认") {
                                viewModel.settings.update { it.copy(iconPath = null) }
                            }
                        }
                    }
                    // 字体家族枚举在 Windows 上首次约 2 秒，放到后台线程，先渲染其余内容
                    var systemFonts by remember { mutableStateOf<List<String>>(emptyList()) }
                    LaunchedEffect(Unit) {
                        systemFonts = withContext(Dispatchers.Default) { availableSystemFonts() }
                    }
                    CorpRow(label = "自定义字体") {
                        CorpSelectText(
                            value = s.fontFamily ?: "系统默认",
                            tag = "setting_font_family",
                            options = listOf("系统默认") + systemFonts.take(60),
                            onSelect = { f -> viewModel.settings.update { it.copy(fontFamily = if (f == "系统默认") null else f) } },
                        )
                    }
                    // 悬停特效：仅作用于勾选圈与星标
                    CorpRow(label = "悬停特效") {
                        CorpSelect(
                            value = when (s.hoverEffect) {
                                "outline" -> "描边高亮"
                                "tint" -> "颜色变化"
                                else -> "提亮"
                            },
                            tag = "setting_hover_effect",
                            options = listOf("提亮" to "brighten", "描边高亮" to "outline", "颜色变化" to "tint"),
                            onSelect = { v -> viewModel.settings.update { it.copy(hoverEffect = v) } },
                        )
                    }
                    if (!compact) {
                        // 宽窗口合成一行：标签左、滑杆中、百分比右（都在控件列上，行高仍是 40dp）
                        var fontScaleLocal by remember(s.fontScale) { mutableStateOf(s.fontScale) }
                        CorpRow(label = "字体大小") {
                            FontScaleSlider(
                                value = fontScaleLocal,
                                onValueChange = { fontScaleLocal = it },
                                onFinished = { viewModel.settings.update { it.copy(fontScale = fontScaleLocal) } },
                                modifier = Modifier.width(220.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${(fontScaleLocal * 100).toInt()}%",
                                fontSize = AppFont.Body,
                                fontWeight = FontWeight.SemiBold,
                                color = CorpPrimary,
                                modifier = Modifier.widthIn(min = 44.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                    } else {
                        // 窄窗口行里放不下三件：标签 + 百分比占一行，滑杆单独一行
                        var fontScaleLocal by remember(s.fontScale) { mutableStateOf(s.fontScale) }
                        CorpRow(label = "字体大小") {
                            Text(
                                text = "${(fontScaleLocal * 100).toInt()}%",
                                fontSize = AppFont.Body,
                                fontWeight = FontWeight.SemiBold,
                                color = CorpPrimary,
                                modifier = Modifier.widthIn(min = 44.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                        FontScaleSlider(
                            value = fontScaleLocal,
                            onValueChange = { fontScaleLocal = it },
                            onFinished = { viewModel.settings.update { it.copy(fontScale = fontScaleLocal) } },
                            modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 2.dp),
                        )
                    }
                }

                CorpCard(title = "归档列表") {
                    if (viewModel.archivedLists.value.isEmpty()) {
                        // 空状态与其它设置行同高，避免卡片只顶着一行小字显得塌
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (isDesktopPlatform) 36.dp else 48.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text("暂无归档列表", fontSize = AppFont.Body, color = CorpMuted)
                        }
                    } else {
                        viewModel.archivedLists.value.forEach { l ->
                            val taskCount = viewModel.allTasks.value.count { it.listId == l.id && it.deletionDate == null }
                            CorpRow(label = l.name, description = if (taskCount > 0) "$taskCount 个任务" else "空列表") {
                                CorpLinkButton(text = "恢复") {
                                    viewModel.setListArchived(l.id, false)
                                }
                                Spacer(Modifier.width(4.dp))
                                CorpLinkButton(text = "删除", danger = true) {
                                    archiveDeleteId = l.id
                                }
                            }
                        }
                    }
                }

                CorpCard(title = "数据导入和导出（CSV格式）") {
                    CorpRow(label = "导出 CSV") {
                        CorpLinkButton(text = "导出", tag = "setting_csv_export") {
                            pickCsvFolder(true) { dir ->
                                if (dir != null) viewModel.exportCsv(dir) { onCsvWorkFinished(true) }
                            }
                        }
                    }
                    CorpRow(label = "导入 CSV") {
                        CorpLinkButton(text = "导入", tag = "setting_csv_import") {
                            pickCsvFolder(false) { dir ->
                                if (dir != null) viewModel.importCsv(dir) { onCsvWorkFinished(false) }
                            }
                        }
                    }
                    val ioMsg = viewModel.ioMessage.value
                    if (ioMsg.isNotEmpty()) {
                        CorpHint(ioMsg)
                    }
                }

                CorpCard(title = "数据同步（WebDAV）") {
                    // 三个输入走设置行：label 在左、输入框在右，和其余设置行同一左缘同一条控件竖线
                    CorpRow(label = "地址") {
                        CorpField(
                            url,
                            { url = it },
                            placeholder = "https://…",
                            tag = "setting_webdav_url",
                            width = if (compact) 200.dp else 300.dp,
                            keyboardType = KeyboardType.Uri,
                        )
                    }
                    CorpRow(label = "账号") {
                        CorpField(
                            user,
                            { user = it },
                            placeholder = "未填写",
                            tag = "setting_webdav_user",
                            width = if (compact) 200.dp else 300.dp,
                            keyboardType = KeyboardType.Email,
                        )
                    }
                    CorpRow(label = "密码") {
                        CorpField(
                            pass,
                            { pass = it },
                            placeholder = "未填写",
                            tag = "setting_webdav_pass",
                            width = if (compact) 200.dp else 300.dp,
                            password = true,
                        )
                    }
                    // 两个动作不吃到行标签，直接贴控件右缘（与上面三个输入框的右边线对齐）
                    SettingRowShell {
                        Spacer(Modifier.weight(1f))
                        if (savedMsg.isNotEmpty()) {
                            CorpInlineStatus(text = savedMsg, icon = Icons.Default.Check, color = CorpSuccess)
                            Spacer(Modifier.width(16.dp))
                        }
                        CorpLinkButton(text = "保存") {
                            viewModel.updateSyncConfig(url, user, pass)
                            savedMsg = "已保存"
                        }
                        Spacer(Modifier.width(8.dp))
                        CorpLinkButton(
                            text = if (viewModel.isSyncing.value) "同步中…" else "立即同步",
                            enabled = !viewModel.isSyncing.value,
                        ) {
                            viewModel.updateSyncConfig(url, user, pass)
                            viewModel.sync()
                        }
                    }
                    val syncMsg = viewModel.syncStatus.value
                    if (syncMsg.isNotEmpty()) {
                        CorpHint("最近同步：$syncMsg")
                    }
                }

                CorpCard(title = "关于") {
                    // 图标与第一行文字顶对齐：下面多了仓库链接后，垂直居中会让图标悬在两行之间
                    Row(verticalAlignment = Alignment.Top) {
                        Image(
                            painter = appLogoPainter(viewModel),
                            contentDescription = "应用图标",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .testTag("about_app_icon"),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text("NEW Todo", fontSize = AppFont.Subtitle, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = CorpText)
                            Text("版本 $APP_VERSION · 多平台待办", fontSize = AppFont.Caption, lineHeight = 16.sp, color = CorpMuted)
                            // 仓库链接挂在版本行下方，与名称/版本同一左缘（flushStart 去掉链接自身的前导内边距）
                            CorpLinkButton(text = "Github地址", flushStart = true) { openExternalUrl(APP_REPO_URL) }
                        }
                    }
                }
            }
            }
        }
    }

    if (archiveDeleteId != null) {
        CorpDialog(
            title = "删除归档列表",
            text = "删除后其下所有任务也将一起删除，且不可恢复。确认删除？",
            onDismiss = { archiveDeleteId = null },
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                val id = archiveDeleteId
                if (id != null) viewModel.deleteList(id)
                archiveDeleteId = null
            },
        )
    }
}

// ---------------- 设置页 · Fluent（流利设计）token ----------------
// 这些 token 在「企业简洁风格」下切到极简扁平：纯黑白、直角、黑描边、零阴影
private val CorpPrimary: Color get() = AppAccent.color
private val CorpPrimaryHover: Color get() = AppAccent.hover
private val CorpCard: Color get() = AppStyle.cardBackground
private val CorpBorder = Color(0x4DFFFFFF)
// 分组内细线：比卡片黑框浅一档，靠明度差做层级（不抢卡片边框）
private val CorpDivider = Color(0xFFE5E5E5)
private val CorpInputBorder: Color get() = if (AppStyle.isSkin) AppStyle.controlBorderColor else Color(0xFFD1D1D1)
private val CorpText: Color get() = AppStyle.textPrimary
private val CorpMuted: Color get() = AppStyle.textSecondary
// hover 底色：默认风格 6% 黑；新皮肤按各自的主色/鼠尾草浅底
private val CorpRowHover: Color get() = AppStyle.hoverFill
private val CorpDisabled: Color get() = if (AppStyle.isSkin) Color(0xFF8A8A8A) else Color(0xFFA19F9D)
private val CorpDanger: Color get() = if (AppStyle.isSkin) Color(0xFFB45700) else Color(0xFFE81123)
private val CorpDangerHover: Color get() = if (AppStyle.isSkin) Color(0xFF8F4500) else Color(0xFFC50F1F)
private val CorpSuccess: Color get() = if (AppStyle.isSkin) Color(0xFF00785F) else Color(0xFF107C10)
private val CorpHintBg: Color get() = if (AppStyle.isSkin) AppStyle.surface else Color(0x0A000000)
private val CorpControlBorder: Color get() = if (AppStyle.isSkin) AppStyle.controlBorderColor else Color(0xFFB3B3B3)

// ---------------- 主题面板 · 柔和界面风 token ----------------
// 新皮肤下颜色收敛到各自前景色，圆角与阴影由 AppStyle 统一接管
private val SoftPrimary: Color get() = AppAccent.color
private val SoftText: Color get() = if (AppStyle.isSkin) AppStyle.textPrimary else Color(0xFF1F2937)
private val SoftMuted: Color get() = if (AppStyle.isSkin) AppStyle.textSecondary else Color(0xFF64748B)
private val SoftCard: Color get() = if (AppStyle.isSkin) AppStyle.surface else Color(0xFFFFFFFF)
private val SoftCanvas: Color get() = if (AppStyle.isSkin) AppStyle.inputFill else Color(0xFFF1F5F9)

// 主题面板里的色块 / 缩略图：hover 时轻微放大给出可点反馈。
// 纯色块上铺灰底会把颜色盖掉，所以这里用缩放代替灰底。
@Composable
private fun Modifier.themeTileHover(): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val tileScale by animateFloatAsState(
        targetValue = if (hovered) 1.22f else 1f,
        animationSpec = tween(140),
        label = "tile_hover",
    )
    return this.scale(tileScale).hoverable(interaction)
}

// 主题色块描边：新皮肤统一「选中主色环 / 未选中立灰边」，与主色色板、单选行保持同一套语言
private fun themeSwatchBorderColor(selected: Boolean): Color =
    if (AppStyle.isSkin) {
        if (selected) AppStyle.accent else AppStyle.controlBorderColor
    } else {
        if (selected) SoftPrimary else NewTodoColors.Divider
    }

private fun themeSwatchBorderWidth(selected: Boolean): Dp =
    if (AppStyle.isSkin) (if (selected) 2.dp else 1.dp) else (if (selected) 3.dp else 1.dp)

@Composable
private fun CorpCard(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    // 设置页按风格换骨架，而不是同一张卡片换颜色。
    // 四套共用同一套网格：标题同一左缘、控件同一右缘、行高同一档；
    // 差别只在「标题住哪、行靠什么分开、几张纸」。
    if (AppStyle.settingsStructure == SettingsStructure.Sheet) {
        SheetSection(title, subtitle, content)
        return
    }
    val shape = RoundedCornerShape(AppStyle.cardRadius)
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!AppStyle.settingsTitleInCard) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontSize = AppFont.Subtitle,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CorpText,
                )
                if (subtitle != null) {
                    Text(subtitle, fontSize = AppFont.Caption, lineHeight = 16.sp, color = CorpMuted)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(AppStyle.cardElevation, shape, clip = false)
                .background(AppStyle.cardBackground, shape)
                .border(AppStyle.cardBorderWidth, AppStyle.cardBorderColor, shape)
                .padding(AppStyle.settingsCardPadding),
        ) {
            if (AppStyle.settingsTitleInCard) {
                if (AppStyle.settingsStructure == SettingsStructure.Ledger) {
                    // 帐页：标题在卡内，衬线大字 + 一条短横当分节号
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Serif,
                        color = CorpText,
                    )
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            fontSize = AppFont.Caption,
                            lineHeight = 16.sp,
                            color = CorpMuted,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.width(28.dp).height(2.dp).background(AppStyle.accent.copy(alpha = 0.45f)))
                    Spacer(Modifier.height(14.dp))
                } else {
                    // 柔和：卡内小标题，无衬线、次级颜色，只负责把一组行圈起来
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CorpMuted,
                    )
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            fontSize = AppFont.Caption,
                            lineHeight = 16.sp,
                            color = CorpMuted,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppStyle.settingsRowGap),
            ) {
                content()
            }
        }
    }
}

// 企业简洁：整页一张方表。区段标题变成一条灰底带，行与行靠 1px 线切分，零投影
@Composable
private fun SheetSection(title: String, subtitle: String?, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(4.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppStyle.surface, shape)
            .border(1.dp, Color(0xFFE5E7EB), shape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppStyle.settingsBandFill)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = AppFont.Body,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF374151),
            )
            if (subtitle != null) {
                Text(subtitle, fontSize = AppFont.Caption, lineHeight = 16.sp, color = CorpMuted)
            }
        }
        // 第一行的顶线正好当区段带的下边线，这里不再单独画
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
            content()
        }
    }
}

// 行容器：四套结构复用同一套最小高度、可选的顶线、可选的整行 hover / 点击
@Composable
private fun SettingRowShell(
    hovered: Boolean = false,
    hoverEnabled: Boolean = false,
    interaction: MutableInteractionSource? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    restFill: Color = Color.Transparent,
    content: @Composable RowScope.() -> Unit,
) {
    val rule = AppStyle.settingsRule
    val minHeight = if (isDesktopPlatform) AppStyle.settingsRowHeight else 52.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .then(
                if (restFill != Color.Transparent || hoverEnabled) {
                    Modifier
                        .clip(RoundedCornerShape(AppStyle.rowHoverRadius))
                        .background(
                            when {
                                hoverEnabled && hovered -> AppStyle.rowHoverFill
                                else -> restFill
                            },
                        )
                } else {
                    Modifier
                },
            )
            .then(
                if (rule != Color.Transparent) {
                    Modifier.drawBehind {
                        val y = 0.5.dp.toPx()
                        drawLine(rule, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                    }
                } else {
                    Modifier
                },
            )
            .then(
                if (interaction != null) {
                    Modifier
                        .hoverable(interaction, enabled = enabled)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled,
                        ) { onClick?.invoke() }
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun CorpRow(label: String, description: String? = null, content: @Composable RowScope.() -> Unit) {
    SettingRowShell {
        SettingLabelBlock(label, description)
        if (AppStyle.settingsLabelColumn > 0.dp) Spacer(Modifier.weight(1f))
        content()
    }
}
// 设置行的标签块：四套结构共用同一份文字层级，只是外层容器不同
@Composable
private fun RowScope.SettingLabelBlock(
    label: String,
    description: String?,
    enabled: Boolean = true,
) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            fontSize = AppFont.Body,
            lineHeight = 20.sp,
            color = if (enabled) CorpText else CorpDisabled,
        )
        if (description != null) {
            Text(
                text = description,
                fontSize = AppFont.Caption,
                lineHeight = 16.sp,
                color = if (enabled) CorpMuted else CorpDisabled,
            )
        }
    }
}

@Composable
private fun CorpSwitchRow(
    label: String,
    description: String? = null,
    checked: Boolean,
    tag: String,
    enabled: Boolean = true,
    onToggle: () -> Unit,
) {
    // 整行可点：开关只有 40×22，单行文案后行里大片空白，只能精确点开关太小
    val rowInteraction = remember { MutableInteractionSource() }
    val rowHovered by rowInteraction.collectIsHoveredAsState()
    SettingRowShell(
        hovered = rowHovered,
        hoverEnabled = true,
        interaction = rowInteraction,
        onClick = onToggle,
        enabled = enabled,
    ) {
        SettingLabelBlock(label, description, enabled)
        if (AppStyle.settingsLabelColumn > 0.dp) Spacer(Modifier.weight(1f))
        MiniSwitch(checked = checked, enabled = enabled, tag = tag, onToggle = onToggle)
    }
}

// 设置页行内输入：BasicTextField 自绘 1px 边框，32dp 高、无浮动 label，
// 与 40dp 的设置行同一节奏（OutlinedTextField 的 56dp + 浮动 label 会顶破行高）
@Composable
private fun CorpField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    tag: String = "",
    password: Boolean = false,
    width: Dp = 220.dp,
    // 仅影响手机软键盘（桌面无软键盘）：地址用网址键盘、密码用密码键盘
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val shape = RoundedCornerShape(AppStyle.controlRadius)
    Box(
        modifier = Modifier
            .width(if (isDesktopPlatform) width else 200.dp)
            .height(if (isDesktopPlatform) 32.dp else 40.dp)
            .background(AppStyle.inputFill, shape)
            .border(
                1.dp,
                when {
                    focused -> CorpPrimary
                    hovered -> AppStyle.controlBorderColor
                    else -> CorpInputBorder
                },
                shape,
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontSize = AppFont.Body,
                color = CorpText,
                fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
            ),
            cursorBrush = SolidColor(CorpPrimary),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (password) KeyboardType.Password else keyboardType,
                capitalization = KeyboardCapitalization.None,
            ),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, fontSize = AppFont.Body, color = CorpMuted)
                    }
                    inner()
                }
            },
        )
    }
}

// 字体大小滑杆：14dp 滑块、6dp 轨道（简洁是 4dp 方轨 + 方块滑块）
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontScaleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sliderInteraction = remember { MutableInteractionSource() }
    val sliderColors = SliderDefaults.colors(
        thumbColor = if (AppStyle.isSkin) NewTodoColors.Primary else CorpPrimary,
        activeTrackColor = if (AppStyle.isSkin) NewTodoColors.Primary else CorpPrimary,
        inactiveTrackColor = if (AppStyle.isSkin) AppStyle.hairline else Color(0xFFE3E7EC),
    )
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onFinished,
        valueRange = 0.8f..1.4f,
        colors = sliderColors,
        interactionSource = sliderInteraction,
        thumb = { _ ->
            if (AppStyle.isPlain) {
                // 企业简洁：方块滑块，跟随主色
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(NewTodoColors.Primary)
                        .testTag("font_slider_thumb"),
                )
            } else {
                SliderDefaults.Thumb(interactionSource = sliderInteraction, thumbSize = DpSize(14.dp, 14.dp))
            }
        },
        track = { sliderState ->
            // Track 不吃 Slider 的 colors，必须显式传，否则轨道会退回 Material 默认的淡紫
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = sliderColors,
                modifier = Modifier.height(if (AppStyle.isPlain) 4.dp else 6.dp),
                thumbTrackGapSize = if (AppStyle.isPlain) 0.dp else 4.dp,
                trackInsideCornerSize = if (AppStyle.isPlain) 0.dp else 2.dp,
                drawStopIndicator = {},
            )
        },
        modifier = modifier
            .height(if (isDesktopPlatform) 28.dp else 40.dp)
            .testTag("setting_font_scale"),
    )
}

// 紧凑开关：桌面轨道 40×22、滑块 16；手机 48×28 / 22
// 三套皮肤各自一套开关语言，默认风格保持原样：
//   简洁  直角方框 + 墨色小方块，开启时黑白对切
//   柔和  胶囊轨道 + 白滑块带投影，读作「浮在轨道上」
//   自然  亚麻轨道 + 石色细边 + 米白滑块，开启时滑块勾一圈淡主色
@Composable
private fun MiniSwitch(checked: Boolean, enabled: Boolean, tag: String, onToggle: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val trackW = if (isDesktopPlatform) 40.dp else 48.dp
    val trackH = if (isDesktopPlatform) 22.dp else 28.dp
    // 简洁的滑块收进两圈，才看得出「一块墨色嵌在直角框里」
    val thumbSize = (if (isDesktopPlatform) 16.dp else 22.dp) - AppStyle.switchKnobInset
    val knobRadius = AppStyle.switchKnobRadius(thumbSize)
    val knobShape = RoundedCornerShape(knobRadius)
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackW - thumbSize - 2.dp else 2.dp,
        animationSpec = tween(140),
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> AppStyle.switchTrackDisabled
            // 选中统一跟随主色，四套风格一致
            checked -> AppStyle.accent
            hovered -> AppStyle.switchTrackOffHover
            else -> AppStyle.switchTrackOff
        },
        animationSpec = tween(140),
    )
    val shape = RoundedCornerShape(AppStyle.switchTrackRadius(trackH))
    Box(
        modifier = Modifier
            .size(width = trackW, height = trackH)
.background(trackColor, shape)
            .border(
                AppStyle.switchOffBorderWidth,
                // 选中后描边必须退出：主色轨道 + 浅灰描边会显得脏
                if (checked) Color.Transparent else AppStyle.controlBorderColor,
                shape,
            )
            .hoverable(interaction)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onToggle() },
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset, y = (trackH - thumbSize) / 2)
                .size(thumbSize)
                .shadow(AppStyle.switchKnobElevation, knobShape)
                .clip(knobShape)
                .background(if (!enabled) AppStyle.switchKnobDisabled else AppStyle.switchKnob(checked))
                .border(
                    if (checked) AppStyle.switchKnobOnRingWidth else 0.dp,
                    AppStyle.accent.copy(alpha = 0.45f),
                    knobShape,
                ),
        )
    }
}

// ---------------- 设置页 · 「全局风格」缩略预览 ----------------
// 四张缩略图各画一套「列表页」，让用户直接看外观，而不是读四个词。
// 页面从此只剩「开关」一种选择控件，形状语言不再打架。
@Composable
private fun StylePreviewGroup(selected: String, compact: Boolean, onSelect: (String) -> Unit) {
    val current = StylePreviews.firstOrNull { it.id == selected }?.id ?: "card"
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StylePreviews.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { spec ->
                        StylePreviewCard(
                            spec = spec,
                            selected = spec.id == current,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(spec.id) },
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StylePreviews.forEach { spec ->
                StylePreviewCard(
                    spec = spec,
                    selected = spec.id == current,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(spec.id) },
                )
            }
        }
    }
}

@Composable
private fun StylePreviewCard(
    spec: StylePreviewSpec,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val shape = RoundedCornerShape(spec.cardRadius)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isDesktopPlatform) 86.dp else 82.dp)
                .shadow(spec.elevation, shape, clip = false)
                .background(spec.background, shape)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = when {
                        selected -> AppStyle.accent
                        spec.borderWidth > 0.dp -> spec.borderColor
                        hovered -> AppStyle.accent.copy(alpha = 0.30f)
                        // 无边的风格（默认/柔和）平时留一条极浅的轮廓，缩略图才不会浮在卡上
                        else -> AppStyle.hairline.copy(alpha = 0.6f)
                    },
                    shape = shape,
                )
                .clip(shape)
                .hoverable(interaction)
                .clickable(interactionSource = interaction, indication = null) { onClick() }
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .testTag("setting_style_${spec.id}"),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                // 标题：一条深一点的短杠；自然风格多一道主色短横（跟设置页里的分节号一致）
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(30.dp)
                            .height(4.dp)
                            .background(spec.barColor.copy(alpha = 0.9f), RoundedCornerShape(2.dp)),
                    )
                    if (spec.serifTitle) {
                        Spacer(Modifier.width(5.dp))
                        Box(Modifier.width(12.dp).height(2.dp).background(AppStyle.accent.copy(alpha = 0.55f)))
                    }
                }
                repeat(3) { i ->
                    // 简洁风格的行线；其余三套靠行距分组，所以不留线
                    if (i > 0 && spec.ruleColor != Color.Transparent) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(spec.ruleColor))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).border(1.25.dp, spec.barColor, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Box(
                            Modifier
                                .width(if (i == 1) 48.dp else 34.dp)
                                .height(3.dp)
                                .background(spec.barColor, RoundedCornerShape(1.5.dp)),
                        )
                        Spacer(Modifier.weight(1f))
                        if (i == 2) {
                            // 迷你开关：轨道 + 内块，圆角跟着该风格走（简洁是直角）
                            Box(
                                Modifier
                                    .width(20.dp)
                                    .height(11.dp)
                                    .background(AppStyle.accent, RoundedCornerShape(spec.trackRadius)),
                            ) {
                                Box(
                                    Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 2.dp)
                                        .size(7.dp)
                                        .background(Color.White, RoundedCornerShape(spec.trackRadius)),
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = spec.label,
            fontSize = AppFont.Caption,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AppStyle.accent else CorpMuted,
        )
    }
}

@Composable
private fun CorpInput(value: String, onValueChange: (String) -> Unit, label: String, tag: String, password: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        label = { Text(label, fontSize = AppFont.Body) },
        textStyle = TextStyle(fontSize = AppFont.Body, color = CorpText, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(AppStyle.inputRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CorpPrimary,
            unfocusedBorderColor = CorpInputBorder,
            focusedLabelColor = CorpPrimary,
            unfocusedLabelColor = CorpMuted,
            cursorColor = CorpPrimary,
            focusedContainerColor = AppStyle.inputFill,
            unfocusedContainerColor = AppStyle.inputFill,
        ),
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

// 带描边与下拉箭头的选择控件（替代原先看起来像纯文本的下拉触发器）
@Composable
private fun CorpSelect(value: String, tag: String, options: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val selectShape = RoundedCornerShape(AppStyle.selectRadius)
    // 悬浮层级：柔和靠投影把选择框顶起来，简洁/自然只换底色与描边，不动投影
    val selectShadow by animateDpAsState(
        targetValue = if (hovered) AppStyle.selectElevationHover else AppStyle.selectElevation,
        animationSpec = tween(150),
    )
    Box {
        Row(
            modifier = Modifier
                .shadow(selectShadow, selectShape, clip = false)
                .clip(selectShape)
                // 底色跟随风格：简洁纯白、柔和灰白、自然米白，都不再硬编码 Color.White
                .background(if (hovered) AppStyle.selectFillHover else AppStyle.selectFill)
                .border(
                    AppStyle.selectBorderWidth,
                    if (hovered) AppStyle.selectBorderHover else AppStyle.selectBorder,
                    selectShape,
                )
                .clickable(interactionSource = interaction, indication = null) { expanded = true }
                .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp)
                .testTag(tag),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                fontSize = AppFont.Body,
                lineHeight = 20.sp,
                color = CorpText,
                modifier = Modifier.widthIn(max = 220.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = CorpMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        CorpMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (label, v) ->
                val selected = v == options.firstOrNull { it.first == value }?.second
                CorpMenuItem(
                    text = label,
                    selected = selected,
                    onClick = { expanded = false; onSelect(v) },
                )
            }
        }
    }
}

@Composable
private fun CorpSelectText(value: String, tag: String, options: List<String>, onSelect: (String) -> Unit) {
    CorpSelect(value = value, tag = tag, options = options.map { it to it }, onSelect = onSelect)
}

// 行内状态：小图标 + 文字（如“已保存”）
@Composable
private fun CorpInlineStatus(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = AppFont.Caption, fontWeight = FontWeight.Medium, color = color)
    }
}

// 说明/提示块：浅灰底、12sp 次级文字，与主内容区分
// 新皮肤：换成比卡片低一档的浅底 + 可见描边（原先是 surface 同色 + 透明边 → 整块消失）
@Composable
private fun CorpHint(text: String) {
    val shape = RoundedCornerShape(AppStyle.hintRadius)
    Text(
        text = text,
        fontSize = AppFont.Caption,
        lineHeight = 16.sp,
        color = CorpMuted,
        modifier = Modifier
            .fillMaxWidth()
.background(AppStyle.hintFill, shape)
            .border(AppStyle.hintBorderWidth, AppStyle.hintBorder, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

// 预设主色：Fluent 蓝（默认）、企业蓝（风格参考）、以及几个常见强调色
// 应用版本：必须与 desktop/build.gradle.kts 的 packageVersion、android/build.gradle.kts 的 versionName 一致
private const val APP_VERSION = "1.1.0"
// 应用仓库地址：关于卡片里的「GitHub」标签点击后跳转
private const val APP_REPO_URL = "https://github.com/heisenberggit/New-Todo"

private val AccentPresets: List<Pair<String, String>> = listOf(
    "#0078D4" to "Fluent 蓝",
    "#1E40AF" to "企业蓝",
    "#6366F1" to "靛紫",
    "#0EA5E9" to "天青",
    "#107C10" to "森林绿",
    "#D83B01" to "砖橙",
    "#C559F0" to "兰花紫",
)

// 颜色主题选择：一行色板（选中项带主色描边环）+ 自定义 HEX。
// 宽窗口色板与 HEX 同排（都在控件列上）；窄窗口（手机 / 桌面拖到最小）色板换行、
// HEX 落到下一行，否则 7 个色板 + 输入框会顶出卡片右边。
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CorpColorSwatches(selectedHex: String, compact: Boolean, onSelect: (String) -> Unit) {
    val isPreset = AccentPresets.any { it.first == selectedHex }
    var hexText by remember(selectedHex) { mutableStateOf(if (isPreset) "" else selectedHex.removePrefix("#")) }

    val swatches: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isDesktopPlatform) 10.dp else 12.dp),
        ) {
            AccentPresets.forEach { (hex, _) ->
                val c = Color(parseHexColor(hex)!!)
                val selected = hex == selectedHex
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val swatchShape = RoundedCornerShape(AppStyle.radius(15.dp))
                // 极简扁平风格不做缩放，只用最强的描边表达选中
                val scale by animateFloatAsState(
                    if (!AppStyle.isSkin && hovered && !selected) 1.1f else 1f,
                    animationSpec = tween(150),
                )
                Box(
                    modifier = Modifier
                        // 手机端色块 36dp（7 个仍排得下），30dp 在触屏上偏小
                        .size(if (isDesktopPlatform) 30.dp else 36.dp)
                        .scale(scale)
                        .border(
                            // 选中用主色环（与主题面板、单选行同一套语言），未选中给中立描边让色块不融进白底
                            width = if (AppStyle.isSkin) (if (selected) 2.dp else 1.dp) else 2.dp,
                            color = when {
                                AppStyle.isSkin -> if (selected) AppStyle.accent else AppStyle.controlBorderColor
                                selected -> c
                                else -> Color.Transparent
                            },
                            shape = swatchShape,
                        )
                        .padding(if (AppStyle.isSkin) 2.dp else 3.dp)
                        .clip(swatchShape)
                        .background(c)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(hex) }
                        .testTag("setting_accent_$hex"),
                )
            }
        }
    }

    val hexField: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("#", fontSize = AppFont.Body, color = CorpMuted)
            Spacer(Modifier.width(6.dp))
            CorpField(
                value = hexText,
                onValueChange = { input ->
                    val filtered = input.filter { it in "0123456789abcdefABCDEF" }.take(6)
                    hexText = filtered
                    if (filtered.length == 6) onSelect("#" + filtered.uppercase())
                },
                placeholder = "自定义",
                tag = "setting_accent_hex",
                width = if (compact) 96.dp else 108.dp,
            )
        }
    }

    if (!compact) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            swatches()
            hexField()
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { swatches() }
            hexField()
        }
    }
}

@Composable
private fun CorpPrimaryButton(text: String, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val plain = AppStyle.isSkin
    // 新皮肤：柔和/自然 hover 轻微上浮、按下缩到 0.98；企业简洁零运动
    val lift by animateDpAsState(
        targetValue = if (hovered && !pressed && enabled) -AppStyle.hoverLift else 0.dp,
        animationSpec = tween(150),
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(150),
    )
    val fill = when {
        !enabled -> if (plain) AppStyle.hairline else CorpDisabled
        pressed -> if (danger) CorpDangerHover else CorpPrimaryHover
        danger -> if (hovered) CorpDangerHover else CorpDanger
        else -> if (hovered) CorpPrimaryHover else CorpPrimary
    }
    val contentColor = when {
        !enabled -> if (plain) Color(0xFF8A8A8A) else Color.White
        else -> Color.White
    }
    val shape = RoundedCornerShape(AppStyle.controlRadius)
    Box(
        modifier = Modifier
            .offset(y = lift)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = when {
                    // 新皮肤：简洁/自然靠描边分层不投影；柔和给柔光，符合「浮起」的语言
                    plain -> if (!enabled) 0.dp
                        else if (AppStyle.isSoft) (if (hovered) 8.dp else 4.dp)
                        else 0.dp
                    hovered && enabled -> 4.dp
                    else -> 2.dp
                },
                shape = shape,
                clip = false,
            )
.background(fill, shape)
            .border(
                // 柔和已有 4/8dp 投影，再叠 1px 边就是双线；阴影负责抬升，边只给扁平风格
                width = if (plain && !AppStyle.isSoft) AppStyle.strongBorderWidth else 0.dp,
                color = AppStyle.controlBorderColor,
                shape = shape,
            )
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            // 手机端主按钮最小 48dp 高、字号抬到正文级（To Do 的底部动作按钮同档）
            .then(if (isDesktopPlatform) Modifier else Modifier.heightIn(min = 48.dp))
            .padding(
                horizontal = if (isDesktopPlatform) 16.dp else 20.dp,
                vertical = if (isDesktopPlatform) 7.dp else 0.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = if (isDesktopPlatform) AppFont.Caption else AppFont.Body,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
        )
    }
}

// 次要按钮：白底 + 1px 描边，用于「取消」等非主行动
// 新皮肤：柔和风给一层轻阴影代替硬边，简洁/自然给可见描边
@Composable
private fun CorpSecondaryButton(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val plain = AppStyle.isSkin
    val shape = RoundedCornerShape(AppStyle.controlRadius)
    // 与主按钮共用同一套悬浮语言：柔和/自然抬起，简洁与默认不动
    val lift by animateDpAsState(
        targetValue = if (hovered) -AppStyle.hoverLift else 0.dp,
        animationSpec = tween(150),
    )
    Box(
        modifier = Modifier
            .offset(y = lift)
            .shadow(
                elevation = if (plain && AppStyle.isSoft) (if (hovered) 3.dp else 1.dp) else 0.dp,
                shape = shape,
                clip = false,
            )
            .background(
                when {
                    plain && hovered -> AppStyle.hoverFill
                    plain -> AppStyle.surface
                    hovered -> CorpHintBg
                    else -> Color.White
                }, shape)
            .border(
                // 柔和靠 1/3dp 投影分层，再留描边就是「灰边 + 白边」双线
                width = if (plain && AppStyle.isSoft) 0.dp else 1.dp,
                color = if (plain) AppStyle.controlBorderColor else Color(0xFFD1D1D1),
                shape = shape,
            )
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .then(if (isDesktopPlatform) Modifier else Modifier.heightIn(min = 48.dp))
            .padding(
                horizontal = if (isDesktopPlatform) 16.dp else 20.dp,
                vertical = if (isDesktopPlatform) 6.dp else 0.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = if (isDesktopPlatform) AppFont.Caption else AppFont.Body,
            fontWeight = FontWeight.Medium,
            color = CorpText,
        )
    }
}

// 行尾文字动作。三套皮肤三种语言，默认风格保持原样：
//   简洁  常态墨色纯文字，hover 才出现下划线（表格里的行内操作）
//   柔和  淡主色胶囊，hover 加深，靠底色说明「这块能点」
//   自然  主色文字常驻细下划线，hover 颜色压深（像写在纸上的一处指引）
@Composable
private fun CorpLinkButton(text: String, enabled: Boolean = true, danger: Boolean = false, flushStart: Boolean = false, tag: String = "", onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val skin = AppStyle.isSkin
    val baseColor = if (danger) CorpDanger else CorpPrimary
    Text(
        text = text,
        fontSize = if (isDesktopPlatform) AppFont.Caption else AppFont.Body,
        fontWeight = FontWeight.Medium,
        color = when {
            !enabled -> CorpDisabled
            danger -> if (hovered) CorpDangerHover else CorpDanger
            !skin -> baseColor
            hovered -> AppStyle.linkTextHover
            else -> AppStyle.linkText
        },
        textDecoration = when {
            !enabled || danger -> null
            AppStyle.linkUnderlineAlways -> TextDecoration.Underline
            AppStyle.linkUnderlineOnHover && hovered -> TextDecoration.Underline
            else -> null
        },
        modifier = Modifier
            .clip(RoundedCornerShape(AppStyle.linkRadius))
            .background(
                when {
                    !enabled -> Color.Transparent
                    skin -> if (hovered) AppStyle.linkPillFillHover else AppStyle.linkPillFill
                    hovered -> CorpRowHover
                    else -> Color.Transparent
                },
            )
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .padding(
                // flushStart：用于「挂在一段文字下方」的链接，去掉前导内边距才能和上方文字同一左缘
                start = if (flushStart) 0.dp else if (isDesktopPlatform) 10.dp else 14.dp,
                end = if (isDesktopPlatform) 10.dp else 14.dp,
                top = if (isDesktopPlatform) 7.dp else 10.dp,
                bottom = if (isDesktopPlatform) 7.dp else 10.dp,
            ),
    )
}

// ---------------- 菜单（右键 / 更多 / 排序）· 与设置页同一套卡片语言 ----------------
private val CorpMenuBorder: Color get() = if (AppStyle.isSkin) AppStyle.controlBorderColor else Color(0xFFE5E7EB)

// 弹层定位到锚点下方左对齐，并夹在窗口内
private object BelowAnchorPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = anchorBounds.left.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val y = anchorBounds.bottom.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        return IntOffset(x, y)
    }
}

// 浮层：三套风格共用同一套结构，差异全部来自 token（阴影/描边/圆角/内边距）与入场动画
@Composable
private fun CorpMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    if (!expanded) return
    // 默认与企业简洁瞬开（企业软件不该有弹跳）；柔和淡入上移，自然再叠一点缩放
    val animateIn = AppStyle.isSoft || AppStyle.isOrganic
    var shown by remember { mutableStateOf(!animateIn) }
    LaunchedEffect(Unit) { shown = true }
    val dur = if (AppStyle.isOrganic) 200 else 160
    val enterAlpha by animateFloatAsState(if (shown) 1f else 0f, animationSpec = tween(dur))
    val enterOffset by animateDpAsState(if (shown) 0.dp else 6.dp, animationSpec = tween(dur))
    val enterScale by animateFloatAsState(
        if (shown) 1f else if (AppStyle.isOrganic) 0.98f else 1f,
        animationSpec = tween(dur),
    )
    Popup(
        popupPositionProvider = BelowAnchorPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                // 所有菜单同一个宽度：不再用 IntrinsicSize.Max 让内容撑开
                .width(AppStyle.menuWidth)
                .graphicsLayer {
                    this.alpha = enterAlpha
                    translationY = enterOffset.toPx()
                    scaleX = enterScale
                    scaleY = enterScale
                }
                .shadow(
                    elevation = AppStyle.menuElevation,
                    shape = RoundedCornerShape(AppStyle.menuRadius),
                    clip = false,
                )
.background(AppStyle.surface, RoundedCornerShape(AppStyle.menuRadius))
                .border(
                    width = AppStyle.menuBorderWidth,
                    color = AppStyle.menuBorderColor,
                    shape = RoundedCornerShape(AppStyle.menuRadius),
                )
                .padding(AppStyle.menuPadding),
            content = content,
        )
    }
}

// 菜单项：四套风格各有自己的前导标记 ——
// 默认内缩竖条 / 简洁通高竖线（表格行首）/ 柔和圆点 / 自然短横笔。
// selected 用于单选菜单（排序）：右侧对勾 + 加粗；destructive 红字并置于分隔线之后
@Composable
private fun CorpMenuItem(
    text: String,
    destructive: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    muted: Boolean = false,
    leadingIcon: ImageVector? = null,
    tag: String? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val active = (hovered || selected) && enabled
    val marker = AppStyle.menuMarker
    val itemShape = RoundedCornerShape(AppStyle.radius(6.dp))

    // 悬浮语言：简洁零运动、柔和抬升、自然轻微上浮。
    // 菜单项内不再叠投影：行只有 34dp 高、又被菜单内边距包围，
    // 2dp 投影只会把行的边缘糊成一圈灰，和悬停底色抢视觉。
    val lift by animateDpAsState(
        targetValue = if (hovered && enabled) AppStyle.hoverLift else 0.dp,
        animationSpec = tween(150),
    )
    // 圆点与横笔在 hover/选中时长大，让「鼠标移上去」这件事有可见结果
    val dotSize by animateDpAsState(
        targetValue = if (marker == MenuMarker.Dot && active) 8.dp else 6.dp,
        animationSpec = tween(150),
    )
    // 横笔悬停时从 8 长到 10：原来长到 12 会顶到文字起点（x=20）
    val penWidth by animateDpAsState(
        targetValue = if (marker == MenuMarker.Pen && active) 10.dp else 8.dp,
        animationSpec = tween(150),
    )
    val markerColor = if (active) AppStyle.accent else Color.Transparent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            // 高度用 min 而不是固定值：字体放大到 140% 时不会裁掉文字
            // 手机端菜单项抬到 48dp（To Do 菜单同档），32dp 在触屏上太窄
            .heightIn(min = if (isDesktopPlatform) AppStyle.menuItemHeight else 48.dp)
            .graphicsLayer {
                translationY = -lift.toPx()
                shape = itemShape
                clip = false
            }
            .clip(itemShape)
            .background(
                when {
                    hovered && enabled -> AppStyle.hoverFill
                    // 选中项给极浅主色底，与 hover 区分开（排序菜单里当前项要站得住）
                    selected -> AppStyle.activeFill
                    else -> Color.Transparent
                },
            )
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.CenterStart,
    ) {
        // 标记层铺满整行：用 matchParentSize 拿到确定高度，通高竖线才能画到头
        Box(Modifier.matchParentSize()) {
            when (marker) {
                MenuMarker.Rule -> Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(markerColor),
                )
                MenuMarker.Bar -> Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp)
                        .size(3.dp, 16.dp)
                        .background(markerColor, RoundedCornerShape(AppStyle.radius(1.5.dp))),
                )
                MenuMarker.Dot -> Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp)
                        .size(dotSize)
                        .background(markerColor, CircleShape),
                )
                // 横笔起点固定 4dp，最长 14dp 收住：文字从 20dp 起，悬停时仍留 6dp 净空
                MenuMarker.Pen -> Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp)
                        .size(penWidth, 2.dp)
                        .background(markerColor, RoundedCornerShape(1.dp)),
                )
            }
        }
        Row(
            // 文字起点 20dp：给标记留出 16dp 的净空槽，避免圆点/横笔长大时贴住文字
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = when {
                        !enabled -> CorpDisabled
                        muted -> CorpMuted
                        else -> CorpText
                    },
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontSize = AppFont.Body,
                lineHeight = 20.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = when {
                    !enabled -> CorpDisabled
                    destructive -> CorpDanger
                    selected -> AppStyle.accent
                    muted -> CorpMuted
                    else -> CorpText
                },
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = AppStyle.accent,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

// 菜单分组分隔线：简洁画通栏硬线（表格语言）、柔和改用留白、自然与默认内缩
@Composable
private fun CorpMenuDivider() {
    // 柔和不画线：菜单本来就靠阴影和大圆角分层，再加一条线会把它读成表格
    if (AppStyle.isSoft) {
        Spacer(Modifier.height(8.dp))
        return
    }
    val inset = when {
        AppStyle.isPlain -> 0.dp
        AppStyle.isOrganic -> 8.dp
        else -> 6.dp
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = inset, vertical = 4.dp)
            .height(1.dp)
            .background(if (AppStyle.isSkin) AppStyle.hairline else CorpDivider),
    )
}

// ---------------- 对话框 · 与设置页/菜单同一套卡片语言 ----------------
// 不用 Material AlertDialog：它在桌面端每次弹出都新建窗口（1–2 秒）。
// 这里用同窗口 Popup 遮罩 + 居中白卡（1px 描边、8dp 圆角、轻阴影、20dp 内边距），
// 层级：标题 16/600 → 正文 14 石板灰 → 内容（输入框等）→ 右下按钮组（次按钮 + 主按钮，危险用红）。
@Composable
private fun CorpDialog(
    title: String,
    onDismiss: () -> Unit,
    text: String? = null,
    confirmLabel: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissLabel: String = "取消",
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true, dismissOnClickOutside = true),
    ) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { shown = true }
        val overlayAlpha by animateFloatAsState(if (shown) 1f else 0f, animationSpec = tween(160))
        val cardOffset by animateDpAsState(if (shown) 0.dp else 10.dp, animationSpec = tween(160))
        // 弹窗内边距与行距跟着皮肤节奏走：简洁紧凑、自然宽松，避免三套皮肤只有配色不同
        val dialogPad = when {
            AppStyle.isPlain -> 18.dp
            AppStyle.isOrganic -> 24.dp
            else -> 20.dp
        }
        val dialogGap = when {
            AppStyle.isPlain -> 10.dp
            AppStyle.isOrganic -> 14.dp
            else -> 12.dp
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = AppStyle.dialogScrim * overlayAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(0.88f)
                    .offset(y = cardOffset)
                    .graphicsLayer { alpha = overlayAlpha }
                    .shadow(elevation = AppStyle.dialogElevation, shape = RoundedCornerShape(AppStyle.sheetRadius), clip = false)
.background(AppStyle.surface, RoundedCornerShape(AppStyle.sheetRadius))
                    .border(AppStyle.dialogBorderWidth, AppStyle.dialogBorderColor, RoundedCornerShape(AppStyle.sheetRadius))
                    // 吞掉卡内点击，避免冒泡到遮罩把弹窗关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { }
                    .padding(dialogPad),
                verticalArrangement = Arrangement.spacedBy(dialogGap),
            ) {
                Text(title, fontSize = AppFont.Subtitle, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = CorpText)
                if (text != null) {
                    Text(text, fontSize = AppFont.Body, lineHeight = 22.sp, color = CorpMuted)
                }
                content?.invoke(this)
                if (confirmLabel != null) {
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CorpSecondaryButton(text = dismissLabel, onClick = onDismiss)
                        Spacer(Modifier.width(8.dp))
                        CorpPrimaryButton(
                            text = confirmLabel,
                            enabled = confirmEnabled,
                            danger = destructive,
                        ) { onConfirm?.invoke() }
                    }
                }
            }
        }
    }
}

// 统一风格的日期选择：同窗口 Popup 遮罩 + 居中白卡。
// 不用 Material DatePickerDialog：它在桌面端每次弹出都新建窗口（1–2 秒），与 AlertDialog 同病。
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CorpDatePicker(initialSelected: Long?, onDismiss: () -> Unit, onPick: (Long?) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialSelected)
    Popup(
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true, dismissOnClickOutside = true),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (AppStyle.isSkin) AppStyle.dialogScrim else 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .shadow(elevation = AppStyle.dialogElevation, shape = RoundedCornerShape(AppStyle.sheetRadius), clip = false)
.background(AppStyle.surface, RoundedCornerShape(AppStyle.sheetRadius))
                    .border(
                        if (AppStyle.isCard) 1.dp else AppStyle.dialogBorderWidth,
                        if (AppStyle.isCard) CorpMenuBorder else AppStyle.dialogBorderColor,
                        RoundedCornerShape(AppStyle.sheetRadius),
                    )
                    // 吞掉卡内点击，避免冒泡到遮罩把弹窗关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { }
                    .padding(bottom = 12.dp),
            ) {
                DatePicker(
                    state = state,
                    colors = DatePickerDefaults.colors(
                        containerColor = AppStyle.surface,
                        titleContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF6E6E6E),
                        headlineContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF2A2A2A),
                        weekdayContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF4A4A4A),
                        subheadContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF2A2A2A),
                        yearContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF2A2A2A),
                        currentYearContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF6E6E6E),
                        selectedYearContentColor = Color.White,
                        selectedYearContainerColor = if (AppStyle.isSkin) NewTodoColors.Primary else Color(0xFF2A2A2A),
                        dayContentColor = if (AppStyle.isSkin) AppStyle.inkColor else Color(0xFF2A2A2A),
                        selectedDayContainerColor = if (AppStyle.isSkin) NewTodoColors.Primary else Color(0xFF2A2A2A),
                        selectedDayContentColor = Color.White,
                        todayContentColor = if (AppStyle.isSkin) AppStyle.inkColor else NewTodoColors.TextPrimary,
                        todayDateBorderColor = AppStyle.controlBorderColor,
                        dividerColor = if (AppStyle.isSkin) AppStyle.hairline else NewTodoColors.Divider,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CorpSecondaryButton(text = "取消", onClick = onDismiss)
                    Spacer(Modifier.width(8.dp))
                    CorpPrimaryButton("确定") {
                        onPick(state.selectedDateMillis)
                        onDismiss()
                    }
                }
            }
        }
    }
}

// 列表「更多」菜单内容（窄屏任务页 / 宽屏主内容共用）
@Composable
private fun ListMoreMenuItems(
    onRename: () -> Unit,
    onSort: () -> Unit,
    onTheme: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
) {
    CorpMenuItem(text = "重命名", tag = "menu_rename", onClick = onRename)
    CorpMenuItem(text = "排序", tag = "menu_sort", onClick = onSort)
    CorpMenuItem(text = "更改主题", tag = "menu_theme", onClick = onTheme)
    CorpMenuDivider()
    CorpMenuItem(text = "归档列表", tag = "menu_archive", onClick = onArchive)
    CorpMenuItem(text = "删除列表", destructive = true, tag = "menu_delete", onClick = onDelete)
}

// 排序单选菜单内容：顶部「返回」回到「更多」菜单，下方为单选（当前项打勾）
@Composable
private fun SortMenuItems(onBack: () -> Unit, onSelect: (String) -> Unit) {
    CorpMenuItem(
        text = "返回",
        muted = true,
        leadingIcon = Icons.Default.ArrowBack,
        tag = "sort_back",
        onClick = onBack,
    )
    CorpMenuDivider()
    // 排序是「排一次」的动作，不是持续模式，所以没有选中态
    listOf("created" to "创建时间", "name" to "名称", "priority" to "重要程度").forEach { (v, label) ->
        CorpMenuItem(
            text = label,
            tag = when (v) {
                "created" -> "sort_created"
                "name" -> "sort_name"
                else -> "sort_priority"
            },
            onClick = { onSelect(v) },
        )
    }
}
