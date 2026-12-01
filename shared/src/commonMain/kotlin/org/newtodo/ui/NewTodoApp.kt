package org.newtodo.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.DpSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale

import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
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
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.newtodo.ListThemes
import org.newtodo.NewTodoViewModel
import org.newtodo.SystemBackHandler
import org.newtodo.findListTheme
import org.newtodo.isDesktopPlatform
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
// 历史版本内置的背景图已于 2026-12-01 移出仓库，来源与许可见 CREDITS.md。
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

// 旧背景 id 迁移表：历史内置的 9 张背景图已移除，已有数据库里若仍存着旧 id，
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

@Composable
fun NewTodoApp(viewModel: NewTodoViewModel) {
    val settings = viewModel.settings.data.value
    // 全局主色：与设置同步（首帧即生效，避免启动闪旧色）
    if (AppAccent.hex != settings.accentColor) {
        AppAccent.apply(settings.accentColor)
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
    Row(modifier = Modifier.fillMaxSize().background(NewTodoColors.Background)) {
        Sidebar(viewModel = viewModel, onOpenSettings = { showSettings = true })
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
            accent = list?.let { Color(it.colorArgb) } ?: NewTodoColors.Primary,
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
    val hideEmpty = viewModel.settings.data.value.hideEmptyLists

    Column(modifier = Modifier.fillMaxSize().background(NewTodoColors.Background)) {
        if (isDesktopPlatform) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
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
                    text = "To do",
                    fontSize = 20.sp,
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(NewTodoColors.HoverBackground)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = NewTodoColors.TextPrimary),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (searchQuery.isEmpty()) {
                                Text("搜索", fontSize = 14.sp, color = NewTodoColors.TextSecondary)
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            HeaderBar(
                title = "To do",
                backgroundColor = NewTodoColors.Background,
                titleColor = NewTodoColors.TextPrimary,
                titleTag = "app_title",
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
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(NewTodoColors.Divider))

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
                            fontSize = 14.sp,
                            color = NewTodoColors.TextSecondary,
                        )
                    }
                }
            } else {
                items(visible, key = { it.id }) { list ->
                    val count = viewModel.listTaskCounts.value[list.id] ?: 0
                    ListRow(
                        list = list,
                        count = count,
                        onClick = { onOpenList(list.id) },
                        onMove = { delta -> viewModel.moveList(list.id, delta) },
                    )
                }
            }
        }


        Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(NewTodoColors.Divider))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { viewModel.addList("新列表") }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = NewTodoColors.Primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "新建列表", fontSize = 14.sp, color = NewTodoColors.Primary)
            }
        }
    }





}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListRow(
    list: TodoList,
    count: Int,
    onClick: () -> Unit,
    onMove: (Int) -> Unit,
    nameSize: TextUnit = 16.sp,
    countSize: TextUnit = 15.sp,
    emojiSize: TextUnit = 18.sp,
) {
    var dragOffset by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val itemHeightPx = with(LocalDensity.current) { 36.dp.toPx() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = if (dragging) dragOffset else 0f },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onClick() }
                .pointerInput(list.id) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { _ ->
                            dragging = true
                            dragOffset = 0f
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            dragOffset += amount.y
                        },
                        onDragEnd = {
                            val delta = (dragOffset / itemHeightPx).roundToInt()
                            dragging = false
                            dragOffset = 0f
                            if (delta != 0) onMove(delta)
                        },
                        onDragCancel = {
                            dragging = false
                            dragOffset = 0f
                        },
                    )
                }
                .padding(horizontal = 16.dp)
                .testTag("list_row_${list.id}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconFromName = list.icon == null && leadingEmoji(list.name) != null
            val iconText = list.icon ?: leadingEmoji(list.name)
            if (iconText != null) {
                Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = emojiSize)
                }
            } else {
                Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color(list.colorArgb),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (iconFromName) nameWithoutLeadingEmoji(list.name) else list.name,
                fontSize = nameSize,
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

private class NavListDragState {
    var fromIndex by mutableStateOf(-1)
    var offset by mutableStateOf(0f)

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
                .background(Color.Black.copy(alpha = 0.4f * overlayAlpha))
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
                color = NewTodoColors.Background,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                shadowElevation = 8.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("选择表情包", fontSize = 18.sp, color = NewTodoColors.TextPrimary)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onClear) { Text("清除表情包") }
                    }
                    val emojiRows = remember { EmojiPalette.chunked(8) }
                    LazyColumn(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                        items(emojiRows) { rowItems ->
                            Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                            ) { onPick(emoji) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(emoji, fontSize = 22.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer { translationY = animatedTranslate },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(NavListRowHeight)
                .background(if (isSelected) Color(0x1A000000) else if (hovered || menu) Color(0x14000000) else Color.Transparent)
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) { onClick() }
                .pointerInput(list.id) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            if (!list.pinned) {

                                dragState.fromIndex = index
                                dragState.offset = 0f
                            }
                        },
                        onDrag = { change, amount -> change.consume(); dragState.offset += amount.y },
                        onDragEnd = {
                            val from = dragState.fromIndex
                            val to = (from + (dragState.offset / itemHeightPx).roundToInt())
                                .coerceIn(0, listSize - 1)
                            dragState.fromIndex = -1
                            dragState.offset = 0f
                            if (to != from && from >= 0) onReorder(from, to)
                        },
                        onDragCancel = {
                            dragState.fromIndex = -1
                            dragState.offset = 0f
                        },
                    )
                }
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
            val iconFromName = list.icon == null && leadingEmoji(list.name) != null
            val iconText = list.icon ?: leadingEmoji(list.name)
            val iconBoxModifier = Modifier
                .width(26.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onPickEmoji() }
            if (iconText != null) {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Text(text = iconText, fontSize = emojiSize)
                }
            } else {
                Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color(list.colorArgb),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (iconFromName) nameWithoutLeadingEmoji(list.name) else list.name,
                fontSize = nameSize,
                color = NewTodoColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count > 0) {
                Text(text = "$count", fontSize = countSize, color = NewTodoColors.TextSecondary)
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
    val theme = findListTheme(list?.themeId)
    val accent = theme?.let { Color(it.topColor) } ?: list?.let { Color(displayAccent(it.colorArgb)) } ?: NewTodoColors.Primary
    val photo = backgroundPainter(list?.background)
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

    val starTop = viewModel.settings.data.value.starTasksTop
    val sortMode = viewModel.settings.data.value.taskSort
    val baseSorted = when (sortMode) {
        "created" -> active.sortedBy { it.createdAt }
        "name" -> active.sortedBy { it.title.lowercase() }
        "priority" -> active.sortedByDescending { it.priority }
        else -> active
    }
    val sortedActive = if (starTop && sortMode != "priority") baseSorted.sortedByDescending { it.priority } else baseSorted
    var showDrawer by rememberSaveable { mutableStateOf(false) }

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
            Column(
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 8.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isDesktopPlatform) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(HeaderActionRadius))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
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
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(HeaderActionRadius))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { onBack() },
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "返回",
                                tint = headerColor,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val iconEmoji = list?.icon ?: list?.let { leadingEmoji(it.name) }
                    if (iconEmoji != null) {
                        Text(
                            text = iconEmoji,
                            fontSize = 20.sp,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { if (list != null) showEmojiPicker = true },
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    val nameEmojiPrefix = list?.let { leadingEmoji(it.name) }
                    EditableListTitle(
                        title = list?.let { nameWithoutLeadingEmoji(it.name) } ?: "列表",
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
                                    onBack()
                                },
                                onDelete = { moreMenu = false; showDeleteList = true },
                            )
                        }
                        CorpMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            SortMenuItems(
                                current = viewModel.settings.data.value.taskSort,
                                onBack = { sortMenu = false; moreMenu = true },
                            ) { v ->
                                sortMenu = false
                                viewModel.settings.update { it.copy(taskSort = v) }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = CardMarginHorizontal),
                verticalArrangement = Arrangement.spacedBy(CardGap),
            ) {
                items(sortedActive, key = { it.id }) { task ->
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
                        onReorder = { delta -> viewModel.moveTaskOrder(task.id, delta) },
                        dragEnabled = sortMode == "manual",
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                        minHeight = if (isDesktopPlatform) CardHeightDesktop else 68.dp,
                        paddingHorizontal = if (isDesktopPlatform) 0.dp else 8.dp,
                        verticalPadding = if (isDesktopPlatform) 0.dp else 1.5.dp,
                        textSize = if (isDesktopPlatform) TaskTextSizeDesktop else TaskTextSizePhone,
                        fillWallpaper = if (isDesktopPlatform) CardFillWallpaper else CardFillWallpaperPhone,
                    )
                }
                if (done.isNotEmpty()) {
                    item {
                        CompletedPill(
                            count = done.size,
                            expanded = showDone,
                            onToggle = { showDone = !showDone },
                            onWallpaper = photo != null,
                            modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                        )
                    }
                    if (showDone) {
                        items(done, key = { it.id }) { task ->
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
                        onReorder = { delta -> viewModel.moveTaskOrder(task.id, delta) },
                        dragEnabled = sortMode == "manual",
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                                minHeight = if (isDesktopPlatform) CardHeightDesktop else 68.dp,
                                paddingHorizontal = if (isDesktopPlatform) 0.dp else 8.dp,
                                verticalPadding = if (isDesktopPlatform) 0.dp else 1.5.dp,
                                textSize = if (isDesktopPlatform) TaskTextSizeDesktop else TaskTextSizePhone,
                                fillWallpaper = if (isDesktopPlatform) CardFillWallpaper else CardFillWallpaperPhone,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CardMarginHorizontal)
                    .padding(top = 8.dp, bottom = 48.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(CardRadius),
                    color = if (photo != null) AddBoxFillWallpaper else AddBoxFillSolid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AddBoxHeight),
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
                    Text("暂无列表", fontSize = 14.sp, color = CorpMuted)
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
) {
    var menu by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragOffset by remember { mutableStateOf(0f) }
    val itemHeightPx = with(LocalDensity.current) { (minHeight + verticalPadding * 2 + CardGap).toPx() }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = if (dragging) dragOffset else 0f },
    ) {
        Surface(
            shape = RoundedCornerShape(CardRadius),
            color = if (wallpaper) fillWallpaper else CardFillSolid,
            shadowElevation = if (dragging) 8.dp else 0.dp,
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
                    .pointerInput(task.id, dragEnabled) {
                        if (dragEnabled) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { dragging = true; dragOffset = 0f },
                                onDrag = { change, amount -> change.consume(); dragOffset += amount.y },
                                onDragEnd = {
                                    val delta = (dragOffset / itemHeightPx).roundToInt()
                                    dragging = false; dragOffset = 0f
                                    if (delta != 0) onReorder(delta)
                                },
                                onDragCancel = { dragging = false; dragOffset = 0f },
                            )
                        }
                    }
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
                    .padding(horizontal = NewTodoSpacing.Md, vertical = NewTodoSpacing.Xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularCheckbox(checked = task.completed, onToggle = onToggle, hoverEffect = hoverEffect, tag = "task_check_${task.id}")
                Spacer(Modifier.width(NewTodoSpacing.Md))
                Text(
                    text = task.title,
                    fontSize = textSize,
                    color = if (task.completed) NewTodoColors.TextCompleted else NewTodoColors.TextPrimary,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).testTag("task_title_${task.id}"),
                )
                Spacer(Modifier.width(NewTodoSpacing.Sm))
                val starInteraction = remember { MutableInteractionSource() }
                val starHovered by starInteraction.collectIsHoveredAsState()
                val starScale by animateFloatAsState(
                    targetValue = if (starHovered && hoverEffect == "brighten") 1.15f else 1f,
                    animationSpec = tween(150),
                )
                val starTint = when {
                    task.priority != 0 -> NewTodoColors.StarActive
                    starHovered && hoverEffect == "brighten" -> NewTodoColors.TextSecondary
                    starHovered && hoverEffect == "outline" -> NewTodoColors.Primary
                    starHovered && hoverEffect == "tint" -> NewTodoColors.StarActive
                    else -> IconInactive
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .hoverable(starInteraction)
                        .clickable(interactionSource = starInteraction, indication = null) { onStar() }
                        .testTag("task_star_${task.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (task.priority != 0) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "标记重要",
                        tint = starTint,
                        modifier = Modifier.size(18.dp).scale(starScale),
                    )
                }
            }
        }
        CorpMenu(expanded = menu, onDismissRequest = { menu = false }) {
            CorpMenuItem(text = if (task.completed) "标记为未完成" else "标记为已完成") { menu = false; onToggle() }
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
    accent: Color,
    onBack: () -> Unit,
) {
    var title by rememberSaveable(task.id) { mutableStateOf(task.title) }
    var note by rememberSaveable(task.id) { mutableStateOf(task.note) }
    var dueDate by rememberSaveable(task.id) { mutableStateOf(task.dueDate) }
    var reminder by rememberSaveable(task.id) { mutableStateOf(task.reminder) }
    var showDatePicker by rememberSaveable(task.id) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(NewTodoColors.Background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(accent)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = NewTodoColors.White,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onBack() }.padding(8.dp).size(24.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "任务详情",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = NewTodoColors.White,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
                viewModel.updateTask(task.id, title, note, dueDate, reminder)
                onBack()
            }) { Text("保存", color = NewTodoColors.White) }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                label = { Text("标题") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "到期日：" + (dueDate?.let { formatDate(it) } ?: "无"),
                    fontSize = 15.sp,
                    color = NewTodoColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { showDatePicker = true }) { Text("选择日期") }
                if (dueDate != null) {
                    TextButton(onClick = { dueDate = null }) { Text("清除") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, null, tint = NewTodoColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "提醒：暂不支持",
                    fontSize = 15.sp,
                    color = NewTodoColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Repeat, null, tint = NewTodoColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("重复：暂不支持", fontSize = 15.sp, color = NewTodoColors.TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AttachFile, null, tint = NewTodoColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("添加附件：暂不支持", fontSize = 15.sp, color = NewTodoColors.TextSecondary)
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

    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(NewTodoColors.SidebarBackground)
    ) {
        HeaderBar(
            title = "To do",
            backgroundColor = NewTodoColors.SidebarBackground,
            titleColor = NewTodoColors.TextPrimary,
            titleTag = "app_title",
            leading = {
                Image(
                    painter = appLogoPainter(viewModel),
                    contentDescription = "应用图标",
                    modifier = Modifier.size(40.dp).testTag("app_icon"),
                )
            },
        ) {
            HeaderActionButton(
                icon = Icons.Default.Settings,
                contentDescription = "设置",
                tint = NewTodoColors.TextSecondary,
                onClick = { onOpenSettings() },
                tag = "settings_entry",
            )
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(viewModel.lists.value.filter { !it.isHidden && (!hideEmpty || (viewModel.listTaskCounts.value[it.id] ?: 0) > 0) }, key = { it.id }) { list ->
                val selected = list.id == viewModel.selectedListId.value
                val count = viewModel.listTaskCounts.value[list.id] ?: 0
                var dragging by remember { mutableStateOf(false) }
                var dragOffset by remember { mutableStateOf(0f) }
val itemHeightPx = with(LocalDensity.current) { 36.dp.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationY = if (dragging) dragOffset else 0f },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (selected) NewTodoColors.SelectedBackground else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { viewModel.selectList(list.id) }
                            .pointerInput(list.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { _ -> dragging = true; dragOffset = 0f },
                                    onDrag = { change, amount -> change.consume(); dragOffset += amount.y },
                                    onDragEnd = {
                                        val delta = (dragOffset / itemHeightPx).roundToInt()
                                        dragging = false; dragOffset = 0f
                                        if (delta != 0) viewModel.moveList(list.id, delta)
                                    },
                                    onDragCancel = { dragging = false; dragOffset = 0f },
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("list_row_${list.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val iconFromName = list.icon == null && leadingEmoji(list.name) != null
                        val iconText = list.icon ?: leadingEmoji(list.name)
                        val iconBoxModifier = Modifier
                            .width(20.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                emojiTargetId = list.id
                                showEmojiPicker = true
                            }
                        if (iconText != null) {
                            Box(modifier = iconBoxModifier, contentAlignment = Alignment.Center) {
                                Text(text = iconText, fontSize = 15.sp)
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
                            text = if (iconFromName) nameWithoutLeadingEmoji(list.name) else list.name,
                            color = NewTodoColors.TextPrimary,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (count > 0) {
                            Text(
                                text = "$count",
                                fontSize = 12.sp,
                                color = NewTodoColors.TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { viewModel.addList("新列表") }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = NewTodoColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(text = "添加列表", fontSize = 14.sp, color = NewTodoColors.TextSecondary)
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

    val theme = findListTheme(list?.themeId)
    val accent = theme?.let { Color(it.topColor) } ?: list?.let { Color(displayAccent(it.colorArgb)) } ?: NewTodoColors.Primary
    val photo = backgroundPainter(list?.background)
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
    val titleText = if (list != null && list.icon == null && leadingEmoji(list.name) != null) {
        nameWithoutLeadingEmoji(list.name)
    } else {
        list?.name ?: "New Todo"
    }
    // 就地改名时要把「显示时被剥掉的前导 emoji」拼回去，避免改一次名字丢了表情
    val titleEmojiPrefix = if (list != null && list.icon == null) leadingEmoji(list.name) else null
    val detailTask = selectedTaskId?.let { id -> viewModel.tasks.find { it.id == id } }

    if (detailTask != null) {
        TaskDetailPage(
            viewModel = viewModel,
            task = detailTask,
            accent = accent,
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
                Text("还没有列表", fontSize = 16.sp, color = NewTodoColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("在左侧「添加列表」开始", fontSize = 13.sp, color = NewTodoColors.TextSecondary)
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
                backgroundColor = if (photo != null || theme != null) Color.Transparent else accent,
                titleColor = headerColor,
                titleTag = "list_title",
                onRename = { shown ->
                    val l = list
                    if (l != null) {
                        viewModel.renameList(l.id, if (titleEmojiPrefix != null) "$titleEmojiPrefix $shown" else shown)
                    }
                },
                leading = {
                    val iconText = list?.icon ?: list?.let { leadingEmoji(it.name) }
                    if (iconText != null) {
                        Text(
                            text = iconText,
                            fontSize = 34.sp,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { if (list != null) showEmojiPicker = true },
                        )
                    }
                },
            ) {
                HeaderActionButton(
                    icon = Icons.Default.Search,
                    contentDescription = "搜索",
                    tint = headerColor,
                    onClick = {
                        if (showSearch) searchQuery = ""
                        showSearch = !showSearch
                    },
                    background = Color.White.copy(alpha = 0.2f),
                )
                HeaderActionButton(
                    icon = Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = headerColor,
                    onClick = { onOpenSettings() },
                    tag = "settings_entry",
                    background = Color.White.copy(alpha = 0.2f),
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
                            onArchive = { moreMenu = false; list?.let { viewModel.setListArchived(it.id, true) } },
                            onDelete = { moreMenu = false; showDeleteList = true },
                        )
                    }
                    CorpMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                        SortMenuItems(
                            current = viewModel.settings.data.value.taskSort,
                            onBack = { sortMenu = false; moreMenu = true },
                        ) { v ->
                            sortMenu = false
                            viewModel.settings.update { it.copy(taskSort = v) }
                        }
                    }
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = { Text("搜索任务") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            val active = viewModel.tasks.filter { !it.completed }
            val done = viewModel.tasks.filter { it.completed }
            val filteredActive = if (searchQuery.isBlank()) active else active.filter { it.title.contains(searchQuery, ignoreCase = true) }
            val filteredDone = if (searchQuery.isBlank()) done else done.filter { it.title.contains(searchQuery, ignoreCase = true) }
            val starTop = viewModel.settings.data.value.starTasksTop
            val sortMode = viewModel.settings.data.value.taskSort
            val baseSorted = when (sortMode) {
                "created" -> filteredActive.sortedBy { it.createdAt }
                "name" -> filteredActive.sortedBy { it.title.lowercase() }
                "priority" -> filteredActive.sortedByDescending { it.priority }
                else -> filteredActive
            }
            val sortedActive = if (starTop && sortMode != "priority") baseSorted.sortedByDescending { it.priority } else baseSorted

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = CardMarginHorizontal),
                verticalArrangement = Arrangement.spacedBy(CardGap),
            ) {
                items(sortedActive, key = { it.id }) { task ->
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
                        onReorder = { delta -> viewModel.moveTaskOrder(task.id, delta) },
                        dragEnabled = sortMode == "manual",
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                        minHeight = CardHeightDesktop,
                        paddingHorizontal = 18.dp,
                    )
                }
                if (filteredDone.isNotEmpty()) {
                    item {
                        Column {
                            CompletedPill(
                                count = filteredDone.size,
                                expanded = showDone,
                                onToggle = { showDone = !showDone },
                                onWallpaper = photo != null,
                                modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(if (photo != null) HeaderDivider else NewTodoColors.Divider),
                            )
                        }
                    }
                    if (showDone) {
                        items(filteredDone, key = { it.id }) { task ->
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
                        onReorder = { delta -> viewModel.moveTaskOrder(task.id, delta) },
                        dragEnabled = sortMode == "manual",
                        hoverEffect = viewModel.settings.data.value.hoverEffect,
                        wallpaper = photo != null,
                                minHeight = CardHeightDesktop,
                                paddingHorizontal = 18.dp,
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
                                fontSize = 14.sp,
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
            ) {
                Surface(
                    shape = RoundedCornerShape(CardRadius),
                    color = if (photo != null) AddBoxFillWallpaper else AddBoxFillSolid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AddBoxHeight),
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
                    Text("暂无列表", fontSize = 14.sp, color = CorpMuted)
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
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
    )
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val ringColor = when {
        checked -> NewTodoColors.Primary
        hovered && hoverEffect == "outline" -> NewTodoColors.Primary
        hovered && hoverEffect == "tint" -> NewTodoColors.Primary
        hovered && hoverEffect == "brighten" -> NewTodoColors.TextSecondary
        else -> IconInactive
    }
    val hoverScale by animateFloatAsState(
        targetValue = if (hovered && hoverEffect == "brighten") 1.15f else 1f,
        animationSpec = tween(150),
    )
    val fillColor = when {
        checked -> NewTodoColors.Primary.copy(alpha = progress)
        hovered && hoverEffect == "tint" -> NewTodoColors.Primary.copy(alpha = 0.18f)
        hovered && hoverEffect == "brighten" -> Color.White.copy(alpha = 0.35f)
        hovered && hoverEffect == "outline" -> NewTodoColors.Primary.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(18.dp)
            .border(
                width = if (hovered && hoverEffect == "outline") 2.dp else 1.5.dp,
                color = ringColor,
                shape = CircleShape,
            )
            .background(color = fillColor, shape = CircleShape)
            .scale(hoverScale)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null) { onToggle() }
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
    ) {
        if (progress > 0.01f) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = NewTodoColors.White.copy(alpha = progress),
                modifier = Modifier
                    .size(11.dp)
                    .scale(0.6f + 0.4f * progress),
            )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "添加",
            tint = if (text.isNotBlank()) iconColor else iconInactiveColor,
            modifier = Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = text.isNotBlank(),
                ) {
                    onAdd(text)
                    text = ""
                }
                .size(18.dp)
                .testTag("add_task_btn"),
        )
        Spacer(Modifier.width(14.dp))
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
            textStyle = TextStyle(fontSize = 15.sp, color = inputTextColor, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) {
                        Text(
                            text = "添加到任务",
                            fontSize = 15.sp,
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
            textStyle = TextStyle(fontSize = fontSize, fontWeight = fontWeight, color = color),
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
        Text(
            text = title,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(interactionSource = textInteraction, indication = null) {
                    field = TextFieldValue(title, TextRange(title.length))
                    editing = true
                }
                .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        )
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
    leading: (@Composable () -> Unit)? = null,
    verticalPadding: Dp = NewTodoSpacing.Md,
    trailing: @Composable RowScope.() -> Unit = {},
) {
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
                    .padding(horizontal = NewTodoSpacing.Lg, vertical = verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(NewTodoSpacing.Md))
                }
                if (titleIcon != null) {
                    Text(
                        text = titleIcon,
                        fontSize = 20.sp,
                        modifier = Modifier.align(Alignment.CenterVertically),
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
                        modifier = Modifier.weight(1f),
                        tag = titleTag,
                    )
                } else {
                    Text(
                        text = title,
                        fontSize = titleSize,
                        fontWeight = titleWeight,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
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
                        if (backgroundPhoto != null || titleColor == NewTodoColors.White) HeaderDivider
                        else NewTodoColors.Divider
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
    iconSize: Dp = 18.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(start = NewTodoSpacing.Sm)
            .size(32.dp)
            .clip(RoundedCornerShape(HeaderActionRadius))
            .background(background)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() },
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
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
    val fill = if (onWallpaper) PillFillWallpaper else PillFillSolid
    val textColor = if (onWallpaper) PillTextWallpaper else PillTextSolid
    Row(
        modifier = modifier
            .heightIn(min = PillHeight)
            .clip(RoundedCornerShape(percent = 50))
            .background(fill)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onToggle() }
            .padding(horizontal = NewTodoSpacing.Md)
            .testTag("completed_pill"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(NewTodoSpacing.Sm))
        Text(
            text = "已完成 $count",
            fontSize = 14.sp,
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
            .background(Color(0x66000000))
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
                    .background(NewTodoColors.SidebarBackground)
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
                            .background(if (closeHovered) Color(0x14000000) else Color.Transparent)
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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = appLogoPainter(viewModel),
                        contentDescription = null,
                        modifier = Modifier.size(58.5.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = "New Todo", fontSize = 23.04.sp, color = NewTodoColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    HeaderActionButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "设置",
                        tint = NewTodoColors.TextSecondary,
                        onClick = onOpenSettings,
                        tag = "nav_settings_entry",
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .border(1.dp, NewTodoColors.Divider, RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = NewTodoColors.TextPrimary),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text("搜索", fontSize = 13.sp, color = NewTodoColors.TextSecondary)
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
                                    viewModel.reorderList(visible[from].id, visible[to].id)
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
                            nameSize = 14.sp,
                            countSize = 13.sp,
                            emojiSize = 16.sp,
                        )
                    }
                }
                Box(modifier = Modifier.height(1.dp).fillMaxWidth().background(NewTodoColors.Divider))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { viewModel.addList("新列表") { id -> onOpenList(id) } }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, null, tint = NewTodoColors.TextPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("新建列表", fontSize = 13.sp, color = NewTodoColors.TextPrimary)
                }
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
    onDismiss: () -> Unit,
) {
    var showCustomColor by remember { mutableStateOf(false) }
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
                .background(Color.Black.copy(alpha = 0.45f * overlayAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .offset(y = panelOffset)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { },
                color = SoftCard,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 16.dp,
            ) {
                Column(modifier = Modifier.testTag("theme_panel").fillMaxSize()) {
                    // 固定标题：不随下方内容滚动
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("选择主题", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = SoftText)
                        Spacer(Modifier.weight(1f))
                        val closeInteraction = remember { MutableInteractionSource() }
                        val closeHovered by closeInteraction.collectIsHoveredAsState()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (closeHovered) Color(0x14000000) else Color.Transparent)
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
                                modifier = Modifier.size(18.dp),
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
                        Text("纯色", fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ListThemes.filter { !it.isLight }.forEach { t ->
                            val selected = list.themeId == t.id
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(t.topColor))
                                    .border(
                                        width = if (selected) 3.dp else 0.dp,
                                        color = if (selected) SoftPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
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
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (customColorSelected) Color(list.colorArgb) else SoftCanvas)
                                .border(
                                    width = if (customColorSelected) 3.dp else 1.dp,
                                    color = if (customColorSelected) SoftPrimary else NewTodoColors.Divider,
                                    shape = RoundedCornerShape(10.dp),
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
                    Text("纯色 + 字体", fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ListThemes.filter { it.isLight }.forEach { t ->
                            val selected = list.themeId == t.id
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(t.bottomColor))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) SoftPrimary else NewTodoColors.Divider,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) { onTheme(t.id) }
                                    .testTag("theme_color_${t.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                // 内圈显示字体色，让浅色块与深色块视觉体积一致
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(Color(t.topColor), CircleShape),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("照片", fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.24.sp, color = SoftMuted)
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = if (selected) 3.dp else 0.dp,
                                        color = if (selected) SoftPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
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
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftCanvas)
                                .border(
                                    width = if (customSelected) 3.dp else 1.dp,
                                    color = if (customSelected) SoftPrimary else NewTodoColors.Divider,
                                    shape = RoundedCornerShape(10.dp),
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
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)),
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
                    .background(Color.Black.copy(alpha = 0.30f))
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
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 12.dp,
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("自定义颜色", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = SoftText)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CustomColorPalette.forEach { argb ->
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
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
                            label = { Text("HEX，例如 #2C855F", fontSize = 14.sp) },
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SoftPrimary,
                                unfocusedBorderColor = NewTodoColors.Divider,
                                focusedLabelColor = SoftPrimary,
                                cursorColor = SoftPrimary,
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
                                fontSize = 12.sp,
                                color = SoftMuted,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { showCustomColor = false }) { Text("取消") }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (parsed != null) SoftPrimary else NewTodoColors.Divider)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = parsed != null,
                                    ) {
                                        parsed?.let { onCustomColor(it) }
                                        showCustomColor = false
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text("确定", fontSize = 14.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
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

    Column(modifier = Modifier.fillMaxSize().background(CorpCanvas)) {
        // 顶部导航：白底、底部 1px 描边、无阴影
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(CorpCard)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val backInteraction = remember { MutableInteractionSource() }
            val backHovered by backInteraction.collectIsHoveredAsState()
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (backHovered) CorpRowHover else Color.Transparent)
                    .clickable(interactionSource = backInteraction, indication = null) { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = CorpText,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "设置",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = CorpText,
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CorpDivider))

        // 单栏内容：上限 640dp，居中，卡片间距 20dp
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                CorpCard(title = "常规", subtitle = "任务与列表的默认行为") {
                    CorpSwitchRow(
                        label = "在顶部添加新任务",
                        description = "仅在手动排序下生效",
                        checked = s.addNewTaskTop,
                        tag = "setting_switch_add_top",
                        enabled = s.taskSort == "manual",
                    ) {
                        viewModel.settings.update { it.copy(addNewTaskTop = !it.addNewTaskTop) }
                    }
                    CorpSwitchRow(
                        label = "将带有星标的任务移至顶部",
                        description = "重要任务始终排在列表最前",
                        checked = s.starTasksTop,
                        tag = "setting_switch_star_top",
                    ) {
                        viewModel.settings.update { it.copy(starTasksTop = !it.starTasksTop) }
                    }
                    CorpSwitchRow("在删除前确认", "删除任务或列表前弹出确认提示", s.confirmBeforeDelete, "setting_switch_confirm_delete") {
                        viewModel.settings.update { it.copy(confirmBeforeDelete = !it.confirmBeforeDelete) }
                    }
                    CorpSwitchRow("自动隐藏空的自定义列表", "空列表不再出现在侧栏", s.hideEmptyLists, "setting_switch_hide_empty") {
                        viewModel.settings.update { it.copy(hideEmptyLists = !it.hideEmptyLists) }
                    }
                }

                CorpCard(title = "WebDAV 同步", subtitle = "在桌面端与安卓端之间同步列表和任务") {
                    CorpInput(url, { url = it }, label = "地址", tag = "setting_webdav_url")
                    CorpInput(user, { user = it }, label = "账号", tag = "setting_webdav_user")
                    CorpInput(pass, { pass = it }, label = "密码", tag = "setting_webdav_pass", password = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CorpPrimaryButton("保存") {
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
                        if (savedMsg.isNotEmpty()) {
                            Spacer(Modifier.width(12.dp))
                            CorpInlineStatus(text = savedMsg, icon = Icons.Default.Check, color = CorpSuccess)
                        }
                    }
                    CorpHint("地址需以 .zip 或 .prop 结尾；账号与密码仅保存在本机设置文件中。")
                    val syncMsg = viewModel.syncStatus.value
                    if (syncMsg.isNotEmpty()) {
                        CorpHint("最近同步：$syncMsg")
                    }
                }

                CorpCard(title = "自定义", subtitle = "主色、应用图标、字体与悬停效果") {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("颜色主题", fontSize = 14.sp, lineHeight = 20.sp, color = CorpText)
                            Text("全局按钮、链接、开关与勾选圈的强调色", fontSize = 12.sp, lineHeight = 16.sp, color = CorpMuted)
                        }
                    }
                    CorpColorSwatches(
                        selectedHex = s.accentColor,
                        onSelect = { hex -> viewModel.settings.update { it.copy(accentColor = hex) } },
                    )
                    CorpRow(
                        label = "自定义图标",
                        description = if (isDesktopPlatform) "界面图标立即生效，窗口图标重启后生效" else "界面图标立即生效；桌面启动器图标暂不支持",
                    ) {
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
                    val systemFonts = remember { availableSystemFonts() }
                    CorpRow(label = "自定义字体", description = "应用于全部界面文字") {
                        CorpSelectText(
                            value = s.fontFamily ?: "系统默认",
                            tag = "setting_font_family",
                            options = listOf("系统默认") + systemFonts.take(60),
                            onSelect = { f -> viewModel.settings.update { it.copy(fontFamily = if (f == "系统默认") null else f) } },
                        )
                    }
                    // 悬停特效：仅作用于勾选圈与星标
                    CorpRow(label = "悬停特效", description = "鼠标移到勾选圈与星标上时的反馈") {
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
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("字体大小", fontSize = 14.sp, lineHeight = 22.sp, color = CorpText)
                                Text("缩放全部界面文字", fontSize = 12.sp, lineHeight = 16.sp, color = CorpMuted)
                            }
                            Text(
                                text = "${(s.fontScale * 100).toInt()}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CorpPrimary,
                                modifier = Modifier.widthIn(min = 44.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                        var fontScaleLocal by remember(s.fontScale) { mutableStateOf(s.fontScale) }
                        val fontSliderInteraction = remember { MutableInteractionSource() }
                        // 紧凑滑杆：14dp 滑块、6dp 轨道、28dp 行高（默认 20dp 滑块 / 16dp 轨道 / 48dp 行高过大）
                        Slider(
                            value = fontScaleLocal,
                            onValueChange = { fontScaleLocal = it },
                            onValueChangeFinished = { viewModel.settings.update { it.copy(fontScale = fontScaleLocal) } },
                            valueRange = 0.8f..1.4f,
                            colors = SliderDefaults.colors(
                                thumbColor = CorpPrimary,
                                activeTrackColor = CorpPrimary,
                                inactiveTrackColor = CorpBorder,
                            ),
                            interactionSource = fontSliderInteraction,
                            thumb = { SliderDefaults.Thumb(interactionSource = fontSliderInteraction, thumbSize = DpSize(14.dp, 14.dp)) },
                            track = { SliderDefaults.Track(sliderState = it, modifier = Modifier.height(6.dp), thumbTrackGapSize = 4.dp, trackInsideCornerSize = 2.dp, drawStopIndicator = {}) },
                            modifier = Modifier.fillMaxWidth().height(28.dp).testTag("setting_font_scale"),
                        )
                    }
                }

                CorpCard(title = "已归档列表", subtitle = "恢复或永久删除已归档的列表") {
                    if (viewModel.archivedLists.value.isEmpty()) {
                        Text("暂无归档列表", fontSize = 14.sp, color = CorpMuted)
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

                CorpCard(title = "数据", subtitle = "以 CSV 格式备份或迁移任务") {
                    CorpClickRow(text = "导出 CSV", description = "将全部列表与任务保存为 CSV 文件", tag = "setting_csv_export") {
                        pickCsvFolder(true) { dir ->
                            if (dir != null) viewModel.exportCsv(dir) { onCsvWorkFinished(true) }
                        }
                    }
                    CorpClickRow(text = "导入 CSV", description = "从 CSV 文件恢复数据", tag = "setting_csv_import") {
                        pickCsvFolder(false) { dir ->
                            if (dir != null) viewModel.importCsv(dir) { onCsvWorkFinished(false) }
                        }
                    }
                    val ioMsg = viewModel.ioMessage.value
                    if (ioMsg.isNotEmpty()) {
                        CorpHint(ioMsg)
                    }
                }

                CorpCard(title = "关于") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CorpPrimary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("NEW Todo", fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = CorpText)
                            Text("版本 1.0 · 多平台待办", fontSize = 12.sp, lineHeight = 16.sp, color = CorpMuted)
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

// ---------------- 设置页 token ----------------
private val CorpPrimary: Color get() = AppAccent.color
private val CorpPrimaryHover: Color get() = AppAccent.hover
private val CorpCanvas = Color(0xFFF3F2F1)
private val CorpCard = Color(0xE6FFFFFF)
private val CorpBorder = Color(0x4DFFFFFF)
private val CorpDivider = Color(0xFFE5E5E5)
private val CorpInputBorder = Color(0xFFD1D1D1)
private val CorpText = Color(0xFF201F1E)
private val CorpMuted = Color(0xFF605E5C)
// 6% 黑：在白色卡片上可见（原 50% 白在白底上不可见）
private val CorpRowHover = Color(0x0F000000)
private val CorpDisabled = Color(0xFFA19F9D)
private val CorpDanger = Color(0xFFE81123)
private val CorpDangerHover = Color(0xFFC50F1F)
private val CorpSuccess = Color(0xFF107C10)
private val CorpHintBg = Color(0x0A000000)
private val CorpControlBorder = Color(0xFFB3B3B3)

// ---------------- 主题面板 · 柔和界面风 token ----------------
private val SoftPrimary = Color(0xFF6366F1)
private val SoftText = Color(0xFF1F2937)
private val SoftMuted = Color(0xFF64748B)
private val SoftCard = Color(0xFFFFFFFF)
private val SoftCanvas = Color(0xFFF1F5F9)

@Composable
private fun CorpCard(title: String, subtitle: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(8.dp), clip = false)
            .clip(RoundedCornerShape(8.dp))
            .background(CorpCard)
            .border(1.dp, CorpBorder, RoundedCornerShape(8.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = CorpText,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = CorpMuted,
                )
            }
        }
        content()
    }
}

@Composable
private fun CorpRow(label: String, description: String? = null, content: @Composable RowScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = CorpText,
            )
            if (description != null) {
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = CorpMuted,
                )
            }
        }
        content()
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
    Row(modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (enabled) CorpText else CorpDisabled,
            )
            if (description != null) {
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = if (enabled) CorpMuted else CorpDisabled,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CorpPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = CorpInputBorder,
            ),
            modifier = Modifier.testTag(tag),
        )
    }
}

@Composable
private fun CorpInput(value: String, onValueChange: (String) -> Unit, label: String, tag: String, password: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        label = { Text(label, fontSize = 14.sp) },
        textStyle = TextStyle(fontSize = 14.sp, color = CorpText, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(2.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CorpPrimary,
            unfocusedBorderColor = CorpInputBorder,
            focusedLabelColor = CorpPrimary,
            unfocusedLabelColor = CorpMuted,
            cursorColor = CorpPrimary,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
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
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White)
                .border(1.dp, if (hovered) CorpControlBorder else CorpInputBorder, RoundedCornerShape(4.dp))
                .clickable(interactionSource = interaction, indication = null) { expanded = true }
                .padding(start = 12.dp, end = 8.dp, top = 7.dp, bottom = 7.dp)
                .testTag(tag),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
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
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = color)
    }
}

// 说明/提示块：浅灰底、12sp 次级文字，与主内容区分
@Composable
private fun CorpHint(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = CorpMuted,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(CorpHintBg)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}

// 预设主色：主题蓝（默认）、企业蓝、以及几个常见强调色
private val AccentPresets: List<Pair<String, String>> = listOf(
    "#0078D4" to "主题蓝",
    "#1E40AF" to "企业蓝",
    "#6366F1" to "靛紫",
    "#0EA5E9" to "天青",
    "#107C10" to "森林绿",
    "#D83B01" to "砖橙",
    "#C559F0" to "兰花紫",
)

// 颜色主题选择：一行色板（选中项带同色描边环）+ 下一行自定义 HEX 输入
@Composable
private fun CorpColorSwatches(selectedHex: String, onSelect: (String) -> Unit) {
    val isPreset = AccentPresets.any { it.first == selectedHex }
    var hexText by remember(selectedHex) { mutableStateOf(if (isPreset) "" else selectedHex.removePrefix("#")) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AccentPresets.forEach { (hex, _) ->
                val c = Color(parseHexColor(hex)!!)
                val selected = hex == selectedHex
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val scale by animateFloatAsState(if (hovered && !selected) 1.1f else 1f, animationSpec = tween(150))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .border(2.dp, if (selected) c else Color.Transparent, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(c)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(hex) }
                        .testTag("setting_accent_$hex"),
                )
            }
        }
        OutlinedTextField(
            value = hexText,
            onValueChange = { input ->
                val filtered = input.filter { it in "0123456789abcdefABCDEF" }.take(6)
                hexText = filtered
                if (filtered.length == 6) onSelect("#" + filtered.uppercase())
            },
            singleLine = true,
            label = { Text("自定义 HEX", fontSize = 12.sp) },
            placeholder = { Text("例如 1E40AF", fontSize = 12.sp, color = CorpMuted) },
            textStyle = TextStyle(fontSize = 13.sp, color = CorpText, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CorpPrimary,
                unfocusedBorderColor = CorpInputBorder,
                focusedLabelColor = CorpPrimary,
                unfocusedLabelColor = CorpMuted,
                cursorColor = CorpPrimary,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
            ),
            modifier = Modifier.width(180.dp).testTag("setting_accent_hex"),
        )
    }
}

@Composable
private fun CorpPrimaryButton(text: String, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val lift by animateDpAsState(
        targetValue = if (hovered && !pressed && enabled) (-2).dp else 0.dp,
        animationSpec = tween(150),
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(150),
    )
    val fill = when {
        !enabled -> CorpDisabled
        danger && hovered -> CorpDangerHover
        danger -> CorpDanger
        hovered -> CorpPrimaryHover
        else -> CorpPrimary
    }
    Box(
        modifier = Modifier
            .offset(y = lift)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = if (hovered && enabled) 4.dp else 2.dp,
                shape = RoundedCornerShape(4.dp),
                clip = false,
            )
            .clip(RoundedCornerShape(4.dp))
            .background(fill)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

// 次要按钮：白底 + 1px 描边，用于「取消」等非主行动
@Composable
private fun CorpSecondaryButton(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (hovered) CorpHintBg else Color.White)
            .border(1.dp, if (hovered) CorpControlBorder else CorpInputBorder, RoundedCornerShape(4.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CorpText)
    }
}

@Composable
private fun CorpLinkButton(text: String, enabled: Boolean = true, danger: Boolean = false, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val baseColor = if (danger) CorpDanger else CorpPrimary
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = if (enabled) baseColor else CorpDisabled,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (hovered && enabled) CorpRowHover else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun CorpClickRow(text: String, description: String? = null, tag: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (hovered) CorpRowHover else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(text, fontSize = 14.sp, lineHeight = 20.sp, color = CorpText)
            if (description != null) {
                Text(description, fontSize = 12.sp, lineHeight = 16.sp, color = CorpMuted)
            }
        }
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = CorpMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}

// ---------------- 菜单（右键 / 更多 / 排序）· 与设置页同一套卡片语言 ----------------
private val CorpMenuBorder = Color(0xFFE5E7EB)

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

// 白卡 + 1px 浅描边 + 8dp 圆角 + 轻阴影，内边距 6dp；点击外部 / Esc 关闭
@Composable
private fun CorpMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    if (!expanded) return
    Popup(
        popupPositionProvider = BelowAnchorPositionProvider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(8.dp), clip = false)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, CorpMenuBorder, RoundedCornerShape(8.dp))
                .padding(6.dp),
            content = content,
        )
    }
}

// 菜单项：32dp 高、6dp 圆角、hover 浅灰底 + 左侧 3dp 主色指示条；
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (hovered && enabled) CorpRowHover else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .padding(start = 6.dp, end = 8.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .background(if (hovered && enabled) CorpPrimary else Color.Transparent, RoundedCornerShape(1.5.dp)),
        )
        if (leadingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (!enabled) CorpDisabled else if (muted) CorpMuted else CorpText,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
        } else {
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                !enabled -> CorpDisabled
                destructive -> CorpDanger
                selected -> CorpPrimary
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
                tint = CorpPrimary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

// 菜单分组分隔线：危险操作与常规操作之间
@Composable
private fun CorpMenuDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(1.dp)
            .background(CorpDivider),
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f * overlayAlpha))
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
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(8.dp), clip = false)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.dp, CorpMenuBorder, RoundedCornerShape(8.dp))
                    // 吞掉卡内点击，避免冒泡到遮罩把弹窗关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = CorpText)
                if (text != null) {
                    Text(text, fontSize = 14.sp, lineHeight = 22.sp, color = CorpMuted)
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
                .background(Color.Black.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .border(1.dp, CorpMenuBorder, RoundedCornerShape(8.dp))
                    // 吞掉卡内点击，避免冒泡到遮罩把弹窗关掉
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { }
                    .padding(bottom = 12.dp),
            ) {
                DatePicker(
                    state = state,
                    colors = DatePickerDefaults.colors(containerColor = Color.White),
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
private fun SortMenuItems(current: String, onBack: () -> Unit, onSelect: (String) -> Unit) {
    CorpMenuItem(
        text = "返回",
        muted = true,
        leadingIcon = Icons.Default.ArrowBack,
        tag = "sort_back",
        onClick = onBack,
    )
    CorpMenuDivider()
    listOf("created" to "创建时间", "name" to "名称", "priority" to "重要程度", "manual" to "手动排序").forEach { (v, label) ->
        CorpMenuItem(
            text = label,
            selected = current == v,
            tag = when (v) {
                "created" -> "sort_created"
                "name" -> "sort_name"
                "priority" -> "sort_priority"
                else -> "sort_manual"
            },
            onClick = { onSelect(v) },
        )
    }
}