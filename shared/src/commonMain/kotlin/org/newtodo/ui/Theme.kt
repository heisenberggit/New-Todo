package org.newtodo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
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
    // 微软 To Do 主题蓝（现由 AppAccent 驱动，设置页可改）
    val Primary: Color get() = AppAccent.color
    val PrimaryDark: Color get() = AppAccent.dark
    // 背景
    val Background = Color(0xFFFFFFFF)
    val PageBackground = Color(0xFFF3F2F1)
    val CardBackground = Color(0xFFFFFFFF)
    val SidebarBackground = Color(0xFFFAF9F8)
    val SelectedBackground: Color get() = AppAccent.tint
    val HoverBackground = Color(0xFFF3F2F1)
    // 文字：随皮肤切换（企业简洁 gray-900 / 柔和 #1f2937 / 自然深棕）
    val TextPrimary: Color get() = AppStyle.textPrimary
    val TextSecondary: Color get() = AppStyle.textSecondary
    val TextCompleted: Color get() = AppStyle.textCompleted
    // 分隔线 / 边框：随皮肤切换
    val Divider: Color get() = AppStyle.hairline
    val CheckboxBorder: Color get() = AppStyle.controlBorderColor
    // 星标
    val Star = Color(0xFFBDBDBD)
    val StarActive = Color(0xFFF1B400)
    val White = Color(0xFFFFFFFF)
}

// 未激活的图标（未勾选圈、未星标）：不再压成纯黑，跟随皮肤的弱化前景
val IconInactive: Color
    get() = AppStyle.iconInactive

// ---------------- 全局界面风格 ----------------
/**
 * 四套界面语言，全局单选（对齐 StyleKit 的四套规范）：
 * - Card：圆角卡片 + 投影，默认风格
 * - Plain：企业简洁（Corporate Clean，主色让位给「颜色主题」）
 * - Soft：柔和界面（Soft UI，靛蓝让位给「颜色主题」，大圆角 + 柔光）
 * - Organic：自然有机（Natural Organic，暖米 + 深棕 + 衬线标题）
 */
enum class UiStyle(val id: String) {
    Card("card"),
    Plain("plain"),
    Soft("soft"),
    Organic("organic");

    companion object {
        fun from(id: String?): UiStyle = entries.firstOrNull { it.id == id } ?: Card
    }
}

/**
 * 菜单项左侧标记的形态。四套风格各用一种，
 * 让「鼠标移上去」这个动作在三套皮肤下产生不同结果。
 *
 * - [Bar]  内缩竖条（默认风格，保持原样）
 * - [Rule] 通高竖线、贴左边缘，像表格行首
 * - [Dot]  圆点，hover 时放大
 * - [Pen]  短横笔，hover 时拉长
 */
enum class MenuMarker { Bar, Rule, Dot, Pen }

/**
 * 设置页的布局骨架。只用于设置页，四套风格各用一种结构：
 *
 * - [Card]   默认：区段标题在卡外，一叠圆角卡，行间靠少量空气分开
 * - [Sheet]  企业简洁：整页一张方表，标题变成灰色区段带，行靠 1px 线切分
 * - [Soft]   柔和：标题在卡内（灰色小标题），一叠悬浮圆角卡，行高抬到 44
 * - [Ledger] 自然：标题在卡内（衬线 + 短横），标签占固定 150dp 列，像账页
 */
enum class SettingsStructure { Card, Sheet, Soft, Ledger }

object AppStyle {
    /** 当前风格；改动后所有读取该值的地方自动重组 */
    var mode: UiStyle by mutableStateOf(UiStyle.Card)
        private set

    fun apply(id: String?) {
        mode = UiStyle.from(id)
    }

    val isCard: Boolean get() = mode == UiStyle.Card
    /** 企业简洁（Corporate Clean） */
    val isPlain: Boolean get() = mode == UiStyle.Plain
    val isSoft: Boolean get() = mode == UiStyle.Soft
    val isOrganic: Boolean get() = mode == UiStyle.Organic

    /** 非默认皮肤的公共结构分支：企业简洁 / 柔和 / 自然共用一套「新皮肤」结构 */
    val isSkin: Boolean get() = !isCard

    // ---------------- 圆角 ----------------
    /** 零散小元素按比例放大：柔和 ×2、自然 ×2.5 */
    fun radius(base: Dp): Dp = when (mode) {
        UiStyle.Card -> base
        UiStyle.Plain -> base
        UiStyle.Soft -> base * 2f
        UiStyle.Organic -> base * 2.5f
    }

    val cardRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 10.dp
            UiStyle.Plain -> 12.dp
            UiStyle.Soft -> 24.dp
            UiStyle.Organic -> 32.dp
        }
    val controlRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 8.dp
            UiStyle.Plain -> 8.dp
            UiStyle.Soft -> 16.dp
            // 自然有机：输入与按钮 rounded-full
            UiStyle.Organic -> 999.dp
        }
    val sheetRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 16.dp
            UiStyle.Plain -> 12.dp
            UiStyle.Soft -> 24.dp
            UiStyle.Organic -> 32.dp
        }
    val chipRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 10.dp
            UiStyle.Plain -> 8.dp
            UiStyle.Soft -> 999.dp
            UiStyle.Organic -> 999.dp
        }

    /**
     * 浮层（右键菜单 / 更多菜单）圆角。
     * 企业简洁必须比默认更锋利（原来给到 10dp，比默认 8dp 还圆，与「刀切」语言相反）。
     */
    val menuRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 8.dp
            UiStyle.Plain -> 5.dp
            UiStyle.Soft -> 16.dp
            UiStyle.Organic -> 20.dp
        }

    // ---------------- 浮层菜单结构 ----------------
    /** 菜单投影：简洁几乎扁平、柔和靠柔光托起、自然要一层薄影 */
    val menuElevation: Dp
        get() = when (mode) {
            UiStyle.Card -> 6.dp
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 12.dp
            UiStyle.Organic -> 4.dp
        }

    /** 菜单描边：柔和不用边（全靠阴影分层），其余用一条硬边 */
    val menuBorderWidth: Dp
        get() = when (mode) {
            UiStyle.Card -> 1.dp
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 0.dp
            UiStyle.Organic -> 1.dp
        }
    val menuBorderColor: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFE5E7EB)
            UiStyle.Plain -> Color(0xFFD1D5DB)
            UiStyle.Soft -> Color(0x00000000)
            UiStyle.Organic -> Color(0xFFDDD8D2)
        }

    /** 菜单容器内边距：企业简洁最紧，其余留呼吸 */
    val menuPadding: Dp
        get() = when (mode) {
            UiStyle.Card -> 6.dp
            UiStyle.Plain -> 4.dp
            UiStyle.Soft -> 6.dp
            UiStyle.Organic -> 6.dp
        }

    /** 菜单项高度下限。用 heightIn 而不是 height，字体放大到 140% 时不会裁字 */
    val menuItemHeight: Dp
        get() = when (mode) {
            UiStyle.Card -> 32.dp
            UiStyle.Plain -> 30.dp
            UiStyle.Soft -> 34.dp
            UiStyle.Organic -> 34.dp
        }

    /**
     * 菜单固定列宽：所有菜单取同一个值，不再交给内容撑开。
     *
     * 基准是最长的一条文案「移动到列表 / 标记为已完成」（6 个汉字），
     * 左右留白取等值，所以文字在菜单里是真正居中的：
     *
     *   左 = 容器内边距 + 标记槽 20 ；右 = 同样的 20 + 容器内边距
     *   宽 = 内边距 × 2 + 20 + 6 × 正文字号 + 20
     *
     * 汉字在正文字号下宽度正好 1em，所以 6 字宽 = 6 × Body。
     * 结果：企业简洁 132 / 默认与柔和 136 / 自然有机 142，比原来的 160 收窄，
     * 但四套菜单仍然同宽（之前是 IntrinsicSize.Max，3 字菜单会窄一大截）。
     */
    val menuWidth: Dp
        get() = menuPadding * 2 + 20.dp + (6 * AppFont.Body.value).dp + 20.dp

    /**
     * 每套风格的「前导标记」语言：
     * 默认竖条 / 简洁通高竖线 / 柔和圆点 / 自然横笔。
     * 这是菜单在静置状态下唯一能一眼区分风格的部位。
     */
    val menuMarker: MenuMarker
        get() = when (mode) {
            UiStyle.Card -> MenuMarker.Bar
            UiStyle.Plain -> MenuMarker.Rule
            UiStyle.Soft -> MenuMarker.Dot
            UiStyle.Organic -> MenuMarker.Pen
        }

    // ---------------- 表面 ----------------
    /** 页面画布 */
    val pageBackground: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFFAF9F8)
            UiStyle.Plain -> Color(0xFFF8FAFC)
            UiStyle.Soft -> Color(0xFFF1F5F9)
            UiStyle.Organic -> Color(0xFFFAF6F1)
        }

    /** 侧栏 / 抽屉底 */
    val sidebarBackground: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFFAF9F8)
            UiStyle.Plain -> Color(0xFFFFFFFF)
            UiStyle.Soft -> Color(0xFFFFFFFF)
            UiStyle.Organic -> Color(0xFFF5EFE7)
        }

    /** 卡片 / 头部等一级表面 */
    val surface: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFFFFFFF)
            UiStyle.Plain -> Color(0xFFFFFFFF)
            UiStyle.Soft -> Color(0xFFFFFFFF)
            // 自然有机：卡片与画布同色（tokens: bg-[#faf6f1]），靠石色描边分层
            UiStyle.Organic -> Color(0xFFFAF6F1)
        }

    val cardBackground: Color get() = surface

    /** 输入框 / 搜索框填充：默认纯白，企业简洁 gray-50，柔和 gray-50，自然纯白 */
    val inputFill: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFFFFFFF)
            UiStyle.Plain -> Color(0xFFF9FAFB)
            UiStyle.Soft -> Color(0xFFF9FAFB)
            UiStyle.Organic -> Color(0xFFFFFFFF)
        }

    // ---------------- 文字 ----------------
    val textPrimary: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFF201F1E)
            UiStyle.Plain -> Color(0xFF111827)
            UiStyle.Soft -> Color(0xFF1F2937)
            UiStyle.Organic -> Color(0xFF292524)
        }
    val textSecondary: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFF605E5C)
            UiStyle.Plain -> Color(0xFF4B5563)
            UiStyle.Soft -> Color(0xFF4B5563)
            UiStyle.Organic -> Color(0xFF57534E)
        }
    val textCompleted: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFF6B6B6B)
            UiStyle.Plain -> Color(0xFF9CA3AF)
            UiStyle.Soft -> Color(0xFF9CA3AF)
            UiStyle.Organic -> Color(0xFFA8A29E)
        }

    /** 最高对比前景：原来写死 Color.Black 的位置统一走这里 */
    val inkColor: Color get() = textPrimary
    val iconInactive: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFF767676)
            UiStyle.Plain -> Color(0xFF9CA3AF)
            UiStyle.Soft -> Color(0xFF9CA3AF)
            UiStyle.Organic -> Color(0xFFA8A29E)
        }

    // ---------------- 描边 & 阴影 ----------------
    // tokens: 企业简洁 shadow-sm / 柔和 shadow-xl / 自然 shadow-none~sm
    val cardElevation: Dp
        get() = when (mode) {
            UiStyle.Card -> 3.dp
            UiStyle.Plain -> 2.dp
            UiStyle.Soft -> 10.dp
            UiStyle.Organic -> 0.dp
        }
    val cardBorderWidth: Dp
        get() = when (mode) {
            UiStyle.Card -> 0.dp
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 0.dp
            UiStyle.Organic -> 1.dp
        }
    val cardBorderColor: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFE5E5E5)
            // border-gray-200 / border-stone-200
            UiStyle.Plain -> Color(0xFFE5E7EB)
            UiStyle.Soft -> Color(0x00000000)
            UiStyle.Organic -> Color(0xFFE7E5E4)
        }

    /** 按钮、菜单等需要一点边界的元素：企业简洁 1px gray-200，柔和 1px slate-200，自然 1px 石色 */
    val strongBorderWidth: Dp
        get() = when (mode) {
            UiStyle.Card -> 0.dp
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 1.dp
            UiStyle.Organic -> 1.dp
        }

    /**
     * 输入框 / 次级控件的描边。
     * 必须是不透明色：按钮、下拉、提示块、色板都靠它画边界，
     * 一旦给透明，这些控件在柔和风格下会「没有边框也没有阴影」，整体散架。
     * 柔和用 slate-200（比卡片白低一档，边界可见但不硬），自然用比卡片边更深一档的石色。
     */
    val controlBorderColor: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFD1D1D1)
            UiStyle.Plain -> Color(0xFFD1D5DB)
            UiStyle.Soft -> Color(0xFFE2E8F0)
            UiStyle.Organic -> Color(0xFFDDD8D2)
        }

    // ---------------- 任务行 / 添加框 ----------------
    /**
     * 列表主体的投影：柔和风格靠柔光把行从画布上托起来；企业简洁与自然刻意扁平。
     * 不能复用 cardElevation —— 柔和给卡片 10dp，套到每一行上会糊成一片。
     */
    val taskElevation: Dp
        get() = when (mode) {
            UiStyle.Card -> 0.dp
            UiStyle.Plain -> 0.dp
            UiStyle.Soft -> 2.dp
            UiStyle.Organic -> 0.dp
        }

    /**
     * 任务行 / 添加框 / 已完成胶囊的描边。
     * 不能复用 cardBorderColor —— 柔和风格的卡片边框是透明的（靠阴影分层），
     * 直接拿来画行边界等于什么都没画。
     */
    val taskBorderColor: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFE5E5E5)
            UiStyle.Plain -> Color(0xFFE5E7EB)
            UiStyle.Soft -> Color(0xFFE9EEF5)
            UiStyle.Organic -> Color(0xFFE7E5E4)
        }

    /**
     * 设置页 / 表单里卡片之间的纵向节奏，四套风格共用同一值（皮肤只改圆角/阴影/描边）。
     * 卡片内行距 4、标题到内容 10、卡片之间 16：靠 1 : 2.5 : 4 的差值分组。
     */
    val cardSpacing: Dp
        get() = 16.dp

    /**
     * 任务行之间的缝。
     * 四套风格统一取默认风格的紧凑值，换皮肤只换视觉语言、不改列表节奏。
     */
    val taskRowGap: Dp
        get() = 2.dp

    /**
     * 区块间距：底部添加框 / 已完成胶囊 与任务列表之间。
     * 必须明显大于 [taskRowGap]，否则输入框会被读成列表的最后一行。
     */
    val sectionGap: Dp
        get() = when (mode) {
            UiStyle.Card -> 8.dp
            UiStyle.Plain -> 16.dp
            UiStyle.Soft -> 16.dp
            UiStyle.Organic -> 20.dp
        }

    /** 分隔线（头部下沿、列表行之间、卡内细线） */
    val hairline: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFEDEBE9)
            UiStyle.Plain -> Color(0xFFE5E7EB)
            UiStyle.Soft -> Color(0xFFE5E7EB)
            UiStyle.Organic -> Color(0xFFE7E5E4)
        }

    // 弹窗：企业简洁 shadow（无边框）/ 柔和 shadow-xl / 自然 1px 石色边、无阴影
    val dialogElevation: Dp
        get() = when (mode) {
            UiStyle.Card -> 10.dp
            UiStyle.Plain -> 10.dp
            UiStyle.Soft -> 24.dp
            UiStyle.Organic -> 0.dp
        }
    val dialogBorderWidth: Dp
        get() = when (mode) {
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 0.dp
            UiStyle.Organic -> 1.dp
            else -> 0.dp
        }
    val dialogBorderColor: Color
        get() = when (mode) {
            UiStyle.Plain -> Color(0xFFE5E7EB)
            UiStyle.Organic -> Color(0xFFE7E5E4)
            else -> Color(0x00000000)
        }

    // 遮罩透明度：非默认皮肤统一 50%
    val dialogScrim get() = if (isCard) 0.32f else 0.5f

    // ---------------- 交互状态 ----------------
    // 悬停底色必须和它落脚的那块底色拉开肉眼可见的差距：之前 Plain 用 #F1F5F9 铺在纯白侧栏上，
    // 只差 3% 亮度，等于没加——现在统一压到 6–12% 这一段，既看得见又不糊成色块
    val hoverFill: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0x14000000)
            UiStyle.Plain -> Color(0xFFE8EEF5)
            // 带 alpha 的悬停色叠在投影上会透出灰底，形成「灰底 + 白条」两层打架。
            // 柔和与自然统一混成不透明色：既压住投影，也不会在背景图上露出壁纸。
            UiStyle.Soft -> mix(surface, AppAccent.color, 0.10f)
            UiStyle.Organic -> mix(surface, Color(0xFF8B9D77), 0.13f)
        }
    val hoverText: Color get() = textPrimary
    /**
     * hover 之上再 hover 的那一层（例如侧栏整行已经变灰、行内表情按钮再压上来）。
     * 必须比 [hoverFill] 深一档，否则两层同色叠在一起看不出差别。
     */
    val hoverFillStrong: Color
        get() = when (mode) {
            // 默认风格整行 hover 已是 8% 黑，这层要压到 15% 才看得出「第二层」，
            // 原来 10% 与整行只差两个灰阶，侧栏里像是根本没反应
            UiStyle.Card -> Color(0x26000000)
            UiStyle.Plain -> Color(0xFFD7E1EC)
            UiStyle.Soft -> mix(surface, AppAccent.color, 0.16f)
            UiStyle.Organic -> mix(surface, Color(0xFF8B9D77), 0.20f)
        }
    /** 已填充主色的元素（主按钮等）的悬停：整体加深一档 */
    val hoverFillSolid: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0x1A000000)
            UiStyle.Plain -> AppAccent.hover
            UiStyle.Soft -> AppAccent.hover
            UiStyle.Organic -> Color(0xFF4A3329)
        }
    /** 选中 / 激活：主色极浅底，不再用黑底白字 */
    val activeFill: Color
        get() = when (mode) {
            UiStyle.Card -> AppAccent.tint
            UiStyle.Plain -> AppAccent.color.copy(alpha = 0.10f)
            UiStyle.Soft -> AppAccent.color.copy(alpha = 0.12f)
            UiStyle.Organic -> Color(0xFF8B9D77).copy(alpha = 0.16f)
        }
    val activeText: Color get() = textPrimary

    /** 当前风格下的「强调色」：选中环、开关开启、单选点统一走这里 */
    val accent: Color get() = AppAccent.color

    /**
     * 任务行 hover 底色：压到不透明的 surface 上，
     * 避免悬停瞬间行变半透明、露出背后画布（壁纸页尤其明显）。
     */
    val taskHoverFill: Color
        get() = when (mode) {
            // 任务卡自带底色与描边，hover 要比侧栏元素更浅一档，否则糊成灰块
            UiStyle.Card -> Color(0x0A000000)
            UiStyle.Plain -> Color(0xFFEFF3F8)
            UiStyle.Soft -> mix(surface, accent, 0.05f)
            UiStyle.Organic -> mix(surface, Color(0xFF8B9D77), 0.07f)
        }

    /**
     * 任务行 hover：在「卡片自己的底色」上叠一层，而不是换成另一个不透明色。
     * 直接把 color 换成固定浅色会把纯色页面/壁纸的底子盖掉，看起来像突然换了张卡。
     * [strength] 给已完成胶囊之类的次级元素做更轻的一档。
     * 底色如果是半透明的（壁纸页的卡片），结果沿用它的 alpha：悬停只该让卡片变深一点，
     * 不该顺手把它变成不透明块、把壁纸一下盖住。
     */
    fun taskHoverOn(base: Color, strength: Float = 1f): Color {
        val (tint, ratio) = when (mode) {
            UiStyle.Card -> Color(0xFF000000) to 0.13f
            UiStyle.Plain -> Color(0xFF46586A) to 0.17f
            UiStyle.Soft -> accent to 0.12f
            UiStyle.Organic -> Color(0xFF8B9D77) to 0.16f
        }
        val k = ratio * strength
        return Color(
            red = base.red + (tint.red - base.red) * k,
            green = base.green + (tint.green - base.green) * k,
            blue = base.blue + (tint.blue - base.blue) * k,
            alpha = base.alpha,
        )
    }

    // ---------------- 悬浮语言 ----------------
    // 不做全局统一：三套风格各有各的运动方式，元素自身的强度分级仍然保留。
    /** hover 时的上浮位移：企业简洁零运动，柔和/自然轻微抬起 */
    val hoverLift: Dp
        get() = when (mode) {
            UiStyle.Card -> 0.dp
            UiStyle.Plain -> 0.dp
            UiStyle.Soft -> 1.dp
            UiStyle.Organic -> 1.dp
        }

    /** hover 时额外投影：只有柔和风格用「柔光托起」，自然靠色温不靠投影 */
    val hoverElevation: Dp
        get() = if (mode == UiStyle.Soft) 2.dp else 0.dp

    /** hover 时允许的最大缩放：企业简洁完全不动，避免「会弹的表格」 */
    val hoverScale: Float
        get() = when (mode) {
            UiStyle.Card -> 1f
            UiStyle.Plain -> 1f
            UiStyle.Soft -> 1.02f
            UiStyle.Organic -> 1.03f
        }

    /** 自然有机：标题用衬线，其余风格沿用系统无衬线 */
    val titleFontFamily: FontFamily?
        get() = if (isOrganic) FontFamily.Serif else null

    // ---------------- 设置页控件语言 ----------------
    // 几何与密度四套风格完全共用（行高、内边距、控件占位、行间距都一样），
    // 风格差异只落在四样东西上：形状、描边、底色、悬浮反馈。
    //
    //   默认  卡片化：白底 + 4/8dp 圆角 + 灰边，hover 灰底，无额外位移
    //   简洁  表格化：直角 + 发丝边 + 零投影，hover 走灰底/下划线，不用色晕
    //   柔和  胶囊化：全圆角 + 无硬边 + 靠投影分层，hover 走淡主色晕
    //   自然  纸感：大圆角 + 石色边 + 亚麻/米白底，hover 走亚麻晕
    //
    // 默认风格的每个取值都与改造前一致，分叉只发生在这三套皮肤上。

    // --- 设置页布局骨架 ---
    // 每套风格一种结构，共用同一套网格（标题左缘、控件右缘、行高一致），
    // 差别在「区段标题住哪、行与行靠什么分开、容器是一张纸还是一叠卡」：
    //   分卡  Card   标题在卡外，卡片之间 24dp，行间靠 2dp 空气
    //   单表  Sheet  整页一张方表，标题是灰色区段带，行间靠 1px 线
    //   散卡  Soft   标题在卡内（灰色小标题），卡片带投影，行间靠 4dp 空气，行高 44
    //   帐页  Ledger 标题在卡内（衬线 + 短横），标签固定 150dp 列，行高 48、行距 12
    val settingsStructure: SettingsStructure
        get() = when (mode) {
            UiStyle.Card -> SettingsStructure.Card
            UiStyle.Plain -> SettingsStructure.Sheet
            UiStyle.Soft -> SettingsStructure.Soft
            UiStyle.Organic -> SettingsStructure.Ledger
        }
    /** 区段标题画在卡片内部（柔和是卡内小标题，帐页是卡内衬线大标题） */
    val settingsTitleInCard: Boolean
        get() = mode == UiStyle.Organic || mode == UiStyle.Soft
    /** 卡片内边距：单表是 0（内外边距由区段带和行自己给） */
    val settingsCardPadding: Dp
        get() = when (mode) {
            UiStyle.Card -> 16.dp
            UiStyle.Plain -> 0.dp
            UiStyle.Soft -> 16.dp
            UiStyle.Organic -> 20.dp
        }
    /** 行与行之间的额外空气：分卡 2、网格 4、帐页 12、单表靠行线所以 0 */
    val settingsRowGap: Dp
        get() = when (mode) {
            UiStyle.Card -> 2.dp
            UiStyle.Plain -> 0.dp
            UiStyle.Soft -> 4.dp
            UiStyle.Organic -> 12.dp
        }
    /** 设置行最小高度（桌面）：统一 40，网格/帐页各抬两档 */
    val settingsRowHeight: Dp
        get() = when (mode) {
            UiStyle.Card -> 40.dp
            UiStyle.Plain -> 40.dp
            UiStyle.Soft -> 44.dp
            UiStyle.Organic -> 48.dp
        }
    /** 帐页式的固定标签列宽：控件因此排成一条竖线，读起来像一格一格的账 */
    val settingsLabelColumn: Dp
        get() = if (mode == UiStyle.Organic) 150.dp else 0.dp
    /** 行分隔线：只有单表用（值给透明时调用方跳过绘制） */
    val settingsRule: Color
        get() = if (mode == UiStyle.Plain) Color(0xFFE9EBEF) else Color.Transparent
    /** 区段带底色（单表） */
    val settingsBandFill: Color
        get() = Color(0xFFF9FAFB)
    /** 设置页区段之间的距离：单表是一张表，段与段只留一条缝；
     *  其余结构靠 24dp 明确分组（是组内行距 2–12dp 的 2 倍以上） */
    val settingsSectionGap: Dp
        get() = if (mode == UiStyle.Plain) 12.dp else 24.dp

    /** 设置行整行 hover 底（开关行、单选行） */
    val rowHoverFill: Color
        get() = when (mode) {
            UiStyle.Card -> hoverFill
            UiStyle.Plain -> Color(0xFFF3F4F6)
            UiStyle.Soft -> mix(surface, accent, 0.05f)
            UiStyle.Organic -> Color(0xFFF4ECE1)
        }
    val rowHoverRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 4.dp
            UiStyle.Plain -> 0.dp
            UiStyle.Soft -> 12.dp
            UiStyle.Organic -> 14.dp
        }

    // --- 开关 ---
    /** 轨道圆角：简洁是直角方框（像切出来的一格表格），其余都是半高胶囊 */
    fun switchTrackRadius(trackHeight: Dp): Dp =
        if (mode == UiStyle.Plain) 4.dp else trackHeight / 2

    val switchTrackOff: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFD1D1D1)
            UiStyle.Plain -> Color(0xFFFFFFFF)
            UiStyle.Soft -> Color(0xFFF1F5F9)
            UiStyle.Organic -> Color(0xFFEFE6DA)
        }
    val switchTrackOffHover: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFB3B3B3)
            UiStyle.Plain -> Color(0xFFF9FAFB)
            UiStyle.Soft -> Color(0xFFE2E8F0)
            UiStyle.Organic -> Color(0xFFE7DCCB)
        }
    val switchTrackDisabled: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFD1D1D1).copy(alpha = 0.45f)
            UiStyle.Plain -> Color(0xFFF9FAFB)
            UiStyle.Soft -> Color(0xFFF1F5F9)
            UiStyle.Organic -> Color(0xFFF2EAE0)
        }
    /** 关态描边：简洁发丝边、自然石色边，默认与柔和不画 */
    val switchOffBorderWidth: Dp
        get() = if (mode == UiStyle.Plain || mode == UiStyle.Organic) 1.dp else 0.dp

    /** 简洁的滑块缩进 2dp、做成小方块；另外两套保持圆形满块 */
    val switchKnobInset: Dp
        get() = if (mode == UiStyle.Plain) 2.dp else 0.dp
    fun switchKnobRadius(size: Dp): Dp =
        if (mode == UiStyle.Plain) 2.dp else size / 2

    fun switchKnob(checked: Boolean): Color = when (mode) {
        // 简洁：关=墨色方块，开=白方块；黑白对切，不掺主色
        UiStyle.Plain -> if (checked) Color.White else Color(0xFF111827)
        UiStyle.Organic -> Color(0xFFFFFDF7)
        else -> Color.White
    }
    val switchKnobDisabled: Color
        get() = if (mode == UiStyle.Card) Color.White.copy(alpha = 0.8f) else Color(0xFFD1D5DB)
    /** 柔和：滑块带一层极浅投影，读作「浮在轨道上」 */
    val switchKnobElevation: Dp
        get() = if (mode == UiStyle.Soft) 1.5.dp else 0.dp
    /** 自然：开启时给米白滑块勾一圈淡主色，像嵌进木槽的玉扣 */
    val switchKnobOnRingWidth: Dp
        get() = if (mode == UiStyle.Organic) 1.dp else 0.dp

    // --- 下拉选择 ---
    val selectRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 4.dp
            UiStyle.Plain -> 4.dp
            UiStyle.Soft -> 16.dp
            UiStyle.Organic -> 20.dp
        }
    val selectFill: Color
        get() = when (mode) {
            UiStyle.Card -> Color.White
            UiStyle.Plain -> Color.White
            UiStyle.Soft -> Color(0xFFF8FAFC)
            UiStyle.Organic -> Color(0xFFFFFDF8)
        }
    val selectFillHover: Color
        get() = when (mode) {
            UiStyle.Card -> Color.White
            UiStyle.Plain -> Color(0xFFF9FAFB)
            UiStyle.Soft -> Color(0xFFF1F5F9)
            UiStyle.Organic -> Color(0xFFF7F1E7)
        }
    val selectBorderWidth: Dp
        get() = when (mode) {
            UiStyle.Card -> 2.dp
            UiStyle.Plain -> 1.dp
            UiStyle.Soft -> 0.dp
            UiStyle.Organic -> 1.dp
        }
    val selectBorder: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFB3B3B3)
            UiStyle.Plain -> Color(0xFFD1D5DB)
            UiStyle.Soft -> Color.Transparent
            UiStyle.Organic -> Color(0xFFDDD8D2)
        }
    val selectBorderHover: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0xFFB3B3B3)
            UiStyle.Plain -> accent
            UiStyle.Soft -> Color.Transparent
            UiStyle.Organic -> Color(0xFFC9BFAF)
        }
    /** 下拉的悬浮层级：柔和靠投影顶起来，其余两套皮肤刻意零投影 */
    val selectElevation: Dp
        get() = if (mode == UiStyle.Soft) 1.dp else 0.dp
    val selectElevationHover: Dp
        get() = if (mode == UiStyle.Soft) 3.dp else 0.dp

    // --- 行尾文字动作 ---
    /** 柔和给一个淡主色胶囊，简洁/自然保持纯文字 */
    val linkPillFill: Color
        get() = if (mode == UiStyle.Soft) accent.copy(alpha = 0.08f) else Color.Transparent
    val linkPillFillHover: Color
        get() = if (mode == UiStyle.Soft) accent.copy(alpha = 0.14f) else Color.Transparent
    val linkRadius: Dp
        get() = if (mode == UiStyle.Soft) 999.dp else 4.dp
    /** 文字动作的颜色：简洁走墨色（与它的黑白对切一致），其余跟随主色 */
    val linkText: Color
        get() = if (mode == UiStyle.Plain) Color(0xFF111827) else accent
    val linkTextHover: Color
        get() = if (mode == UiStyle.Plain) Color(0xFF000000) else AppAccent.hover
    /** 简洁：只有 hover 才出现下划线；自然：常驻细下划线（纸面上的手写引导） */
    val linkUnderlineOnHover: Boolean get() = mode == UiStyle.Plain
    val linkUnderlineAlways: Boolean get() = mode == UiStyle.Organic

    // --- 说明块 ---
    val hintFill: Color
        get() = when (mode) {
            UiStyle.Card -> Color(0x0A000000)
            UiStyle.Plain -> Color(0xFFFFFFFF)
            UiStyle.Soft -> Color(0xFFF8FAFC)
            UiStyle.Organic -> Color(0xFFF7F1E7)
        }
    val hintBorderWidth: Dp
        get() = if (mode == UiStyle.Plain || mode == UiStyle.Organic) 1.dp else 0.dp
    val hintBorder: Color
        get() = when (mode) {
            UiStyle.Plain -> Color(0xFFE5E7EB)
            UiStyle.Organic -> Color(0xFFE7E5E4)
            else -> Color.Transparent
        }
    val hintRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 4.dp
            UiStyle.Plain -> 4.dp
            UiStyle.Soft -> 12.dp
            UiStyle.Organic -> 14.dp
        }

    /** 输入框圆角：自然的输入框不做全圆角，浮动标签会被圆角切掉 */
    val inputRadius: Dp
        get() = when (mode) {
            UiStyle.Card -> 8.dp
            UiStyle.Plain -> 4.dp
            UiStyle.Soft -> 16.dp
            UiStyle.Organic -> 20.dp
        }
}

/** 把 [tint] 按 [ratio] 混到不透明的 [base] 上，结果仍不透明 */
internal fun mix(base: Color, tint: Color, ratio: Float): Color = Color(
    red = base.red + (tint.red - base.red) * ratio,
    green = base.green + (tint.green - base.green) * ratio,
    blue = base.blue + (tint.blue - base.blue) * ratio,
    alpha = 1f,
)

// ---------------- 间距 ----------------
object NewTodoSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
}

// ---------------- 圆角 ----------------
// 随「全局风格」切换：默认 10dp / 企业简洁 12dp / 柔和 24dp / 自然 32dp
val CardRadius: Dp get() = AppStyle.cardRadius
val HeaderActionRadius: Dp get() = AppStyle.controlRadius

// ---------------- 字号 ----------------
// 原来 94 处 fontSize 散在 11/12/13/14/15/16/18/20/22/34 十档上，只有 5 个 token。
// 这里收敛成 5 个语义档；emoji（22/34）是图形尺寸，不走标尺。
object AppFont {
    /** 自然有机用衬线，同字号视觉偏小约 1sp，整体补偿 */
    private val bump: Int get() = if (AppStyle.isOrganic) 1 else 0

    /** 极小标签：自定义色的 HEX 输入等 */
    val Micro get() = (11 + bump).sp

    /** 说明文字、次要标签、链接按钮 */
    val Caption get() = (12 + bump).sp

    /** 正文：菜单项、设置项、任务标题 */
    val Body get() = (14 + bump).sp

    /** 小标题：卡片标题、详情页正文值 */
    val Subtitle get() = (16 + bump).sp

    /** 页面标题、面板标题 */
    val Title get() = (20 + bump).sp
}

val HeaderTitleSize = 28.sp
// 安卓任务页标题
val HeaderTitleSizePhone = 30.sp
val TaskTextSize = 14.sp

// ---------------- 头部 / 卡片状态色 ----------------
// 纯色页卡片：默认风格近白 90%；新皮肤用各自的一级表面（企业简洁/柔和 白，自然 亚麻）
val CardFillSolid: Color
    get() = if (AppStyle.mode == UiStyle.Card) Color(0xFFFFFFFF).copy(alpha = 0.9f) else AppStyle.surface
// 壁纸页：皮肤下也给不透明 surface —— 半透明叠在照片上会让文字与描边一起被吃掉
val CardFillWallpaper: Color
    get() = if (AppStyle.mode == UiStyle.Card) Color(0xFFFFFFFF).copy(alpha = 0.82f) else AppStyle.surface
// 安卓任务卡片（切片 2 实测：行高 68dp、间距 3dp、文字 18sp、壁纸页不透明白）
val CardGapPhone = 3.dp
// 任务正文：与 15~16sp 的移动端待办字号对齐，避免单行文字过挤或过大
val TaskTextSizePhone = 16.sp
val CardFillWallpaperPhone = Color(0xFFFFFFFF)

// ---------------- 安卓端尺寸（对齐 Microsoft To Do 的触控密度） ----------------
// To Do 安卓参考值：页面左右 16dp、任务行 ~56-64dp、列表行 ~48dp、触控目标 48dp、
// 勾选圈视觉 20dp、星标图标 20dp、底部操作条 52dp。桌面端一律沿用原有数值。
val PhonePageMargin = 16.dp
val PhoneTaskCardHeight = 64.dp
val PhoneTaskCardPadH = 16.dp
val PhoneTaskCardPadV = 6.dp
val PhoneTouchTarget = 48.dp
val PhoneHeaderButton = 44.dp
val PhoneCheckboxSize = 20.dp
val PhoneStarIconSize = 20.dp
// 52dp 在安卓上读起来是一行一行的「留白条」，收到 48dp 才和 To Do 的抽屉行距同一档
val PhoneNavRowHeight = 48.dp
val PhoneBottomBarHeight = 52.dp
val PhoneAddBoxHeight = 56.dp
val PhoneListNameSize = 16.sp
// 列表页大标题（To Do 顶栏标题 22sp）
val PhonePageTitleSize = 22.sp

// ---------------- PC 端任务卡片（结构对齐实测：行高 52px、文字 14px、边距 20px、间距 3px） ----------------
val CardHeightDesktop = 52.dp
val TaskTextSizeDesktop = 14.sp
val CardMarginHorizontal = 20.dp
// 行间距已收进 AppStyle.taskRowGap（默认风格取 2dp），不要再另设一个常量：
// 拖拽排序按行高累加，两处取值一旦分叉就会整体偏移
// 头部垂直填充（目标头部 108px：2*vp + content(≈42) + 1 = 108 → vp≈33）
val HeaderVerticalPaddingDesktop = 33.dp
// PC 端汉堡抽屉
val DrawerWidth = 284.dp
// 底部添加框（独立卡片：纯色浅绿底 (207,229,219)，壁纸页 82% 半透明白）
val AddBoxHeight = 47.dp
// 底部添加框：默认风格 90% 半透明白；新皮肤用输入框表面（比一级表面低一档），
// 否则添加框与任务行完全同色同边，会被读成列表的最后一行而不是一个输入控件
val AddBoxFillSolid: Color
    get() = if (AppStyle.mode == UiStyle.Card) Color(0xFFFFFFFF).copy(alpha = 0.9f) else AppStyle.inputFill
val AddBoxFillWallpaper: Color get() = CardFillWallpaper

// ---------------- 已完成胶囊 ----------------
val PillHeight = 31.dp
val PillFillSolid = Color(0xFFFFFFFF).copy(alpha = 0.16f)
val PillFillWallpaper = Color(0xFF000000).copy(alpha = 0.42f)
val PillTextSolid = Color(0xFF000000).copy(alpha = 0.85f)
val PillTextWallpaper = Color(0xFFFFFFFF)

// ---------------- 列表 accent 显示映射（切片 0 实测校准，逐步补全） ----------------
// Work 绿：旧板 #1E7145 → 微软新版实测 (44,133,95) ≈ #2C855F
fun displayAccent(colorArgb: Long): Long = when (colorArgb) {
    0xFF1E7145L -> 0xFF2C855FL
    else -> colorArgb
}

// 纯色页任务区垂直渐变（bug 2）：MS 纯色页任务区背景实测 (236,240,238) → (241,247,244)，
// 即对 accent 向白混合约 90% → 95%（diff 热力图 2026-11-26 确认）
val GradientAccentTopMix = 0.9f
val GradientAccentBottomMix = 0.95f
// 头部下方 1px 分隔线（深色/壁纸头部用白色半透明）
val HeaderDivider = Color(0xFFFFFFFF).copy(alpha = 0.22f)
// 壁纸页顶部压暗层
val HeaderOverlay = Color(0xFF000000).copy(alpha = 0.14f)

// ---------------- 设置页 · 「全局风格」缩略预览参数 ----------------
// 预览卡要同时画出四套风格，不能读当前 AppStyle 的 token（那只会画出当前这一套），
// 所以这里给一份最小参数表；数值与上面「设置页布局骨架 / 控件语言」里的 token 一一对应，
// 改 token 时同步这里，缩略图才不会和真实页面走样。
data class StylePreviewSpec(
    val id: String,
    val label: String,
    /** 卡片圆角：对应 cardRadius（缩略图尺度按比例收小） */
    val cardRadius: Dp,
    /** 投影高度：0 = 靠描边分层 */
    val elevation: Dp,
    /** 描边宽度：0 = 无边，靠投影 */
    val borderWidth: Dp,
    val borderColor: Color,
    val background: Color,
    /** 行分隔线：Transparent = 该风格不画线 */
    val ruleColor: Color,
    /** 迷你开关轨道圆角：简洁是 0（直角），其余是半高胶囊 */
    val trackRadius: Dp,
    /** 缩略图里「文字条 / 勾选圈」的颜色 */
    val barColor: Color,
    /** 标题是否衬线（自然风格） */
    val serifTitle: Boolean,
)

val StylePreviews = listOf(
    StylePreviewSpec(
        id = "card",
        label = "默认",
        cardRadius = 10.dp,
        elevation = 2.dp,
        borderWidth = 0.dp,
        borderColor = Color.Transparent,
        background = Color(0xFFFFFFFF),
        ruleColor = Color.Transparent,
        trackRadius = 4.5.dp,
        barColor = Color(0xFFC6CDD6),
        serifTitle = false,
    ),
    StylePreviewSpec(
        id = "plain",
        label = "简洁",
        cardRadius = 2.dp,
        elevation = 0.dp,
        borderWidth = 1.dp,
        borderColor = Color(0xFFE5E7EB),
        background = Color(0xFFFFFFFF),
        ruleColor = Color(0xFFE9EBEF),
        trackRadius = 0.dp,
        barColor = Color(0xFFBFC6CF),
        serifTitle = false,
    ),
    StylePreviewSpec(
        id = "soft",
        label = "柔和",
        cardRadius = 14.dp,
        elevation = 6.dp,
        borderWidth = 0.dp,
        borderColor = Color.Transparent,
        background = Color(0xFFFFFFFF),
        ruleColor = Color.Transparent,
        trackRadius = 4.5.dp,
        barColor = Color(0xFFC6CDD6),
        serifTitle = false,
    ),
    StylePreviewSpec(
        id = "organic",
        label = "自然",
        cardRadius = 16.dp,
        elevation = 0.dp,
        borderWidth = 1.dp,
        borderColor = Color(0xFFE6DFD3),
        background = Color(0xFFFAF6F1),
        ruleColor = Color.Transparent,
        trackRadius = 4.5.dp,
        barColor = Color(0xFFCFC3B2),
        serifTitle = true,
    ),
)