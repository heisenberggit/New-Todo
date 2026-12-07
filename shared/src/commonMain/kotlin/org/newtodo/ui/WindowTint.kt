package org.newtodo.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * 桌面端系统标题栏的着色挂点。
 *
 * desktop 模块启动时注册 [apply]；安卓 / iOS 没有系统标题栏，[apply] 始终为 null，
 * [update] 会立刻返回，不产生任何副作用。
 */
object WindowTint {
    /** 最后一次请求的颜色。注册晚于首次 [update] 时靠它补发。 */
    private var pending: Pair<Long?, Boolean>? = null

    /**
     * 参数一：要染的颜色（0xAARRGGBB），null 表示恢复系统默认；
     * 参数二：标题栏是否为深色底（决定标题文字用白还是黑）。
     */
    var apply: ((argb: Long?, onDark: Boolean) -> Unit)? = null
        set(value) {
            field = value
            // 关键：窗口 peer 与 dwmapi 句柄都要等窗口创建后才拿得到，
            // 而首帧组合里的 update() 早于这两件事，那时 apply 还是 null，颜色就丢了。
            // 注册成功时把最后一次请求重放一次，避免「标题栏一直不生效、切列表才变色」。
            if (value != null) pending?.let { (argb, onDark) -> value(argb, onDark) }
        }

    /**
     * 按当前列表刷新标题栏。
     *
     * 纯色页跟随列表主题色，让标题栏与内容区连成一片，看不出窗口边界；
     * 背景图页交回系统默认（传 null），避免照片上压一条纯色横条。
     */
    fun update(accent: Color, hasPhoto: Boolean) {
        val argb = if (hasPhoto) null else accent.toArgbLong()
        val onDark = !hasPhoto && accent.luminance() < 0.5f
        pending = argb to onDark
        apply?.invoke(argb, onDark)
    }

    private fun Color.toArgbLong(): Long =
        (255L shl 24) or
            ((red * 255f).toInt().toLong() shl 16) or
            ((green * 255f).toInt().toLong() shl 8) or
            (blue * 255f).toInt().toLong()
}
