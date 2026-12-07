package org.newtodo.ui.desktop

import org.newtodo.ui.WindowTint
import java.awt.Window
import java.io.File
import java.lang.foreign.Arena
import java.lang.foreign.FunctionDescriptor
import java.lang.foreign.Linker
import java.lang.foreign.MemorySegment
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout
import java.time.LocalTime

/**
 * Windows 系统标题栏着色（零依赖，走 JDK 自带的 FFM）。
 *
 * 上一版靠反射 `sun.awt.windows.WWindowPeer#getHWND` 拿句柄，跑起来没效果且没有任何线索。
 * 现在改成全原生：`FindWindowW`（按窗口标题）+ `GetWindowThreadProcessId`（核对 pid）
 * 拿 HWND，**不再依赖 `--add-opens`**，少一个可能静默失败的环节。
 *
 * Win10 没有 `DWMWA_CAPTION_COLOR`（35），调用返回 E_INVALIDARG；
 * 所以不猜版本，直接调用 + 按 HRESULT 决定是否停用，Win10 上等于什么都不做。
 *
 * 每次绑定的句柄、pid、四个属性的 HRESULT 都会写进 `~/.newtodo/titlebar.log`，
 * 万一还是不变色，这份日志能直接指出是「没找到窗口」还是「DWM 拒绝」。
 */
internal object WindowCaption {
    private const val DWMWA_USE_IMMERSIVE_DARK_MODE = 20
    private const val DWMWA_BORDER_COLOR = 34
    private const val DWMWA_CAPTION_COLOR = 35
    private const val DWMWA_TEXT_COLOR = 36

    /** DWM 约定的「恢复系统默认」哨兵值 */
    private const val COLOR_DEFAULT = -1

    private val isWindows: Boolean =
        System.getProperty("os.name").orEmpty().startsWith("Windows")

    private val logFile: File by lazy {
        File(System.getProperty("user.home"), ".newtodo/titlebar.log")
    }
    private var logStarted = false

    private var hwnd: Long = 0L
    private var title: String = "New Todo"
    private var native: Native? = null
    private var bound = false
    private var disabled = false

    private fun log(message: String) {
        runCatching {
            logFile.parentFile?.mkdirs()
            if (!logStarted) {
                logFile.writeText("")
                logStarted = true
                logFile.appendText(
                    "${LocalTime.now()} os=${System.getProperty("os.name")} " +
                        "ver=${System.getProperty("os.version")} java=${System.getProperty("java.version")}\n",
                )
            }
            logFile.appendText("${LocalTime.now()} $message\n")
        }
    }

    /**
     * 在窗口创建后调用；返回 false 表示句柄还没就绪、值得稍后重试。
     * 环境本身不支持时返回 true，避免调用方无意义地轮询。
     */
    fun bind(window: Window): Boolean {
        if (!isWindows) return true
        if (bound) return true

        val api = native ?: runCatching { Native() }
            .onFailure { log("native init failed: ${it::class.simpleName}: ${it.message}") }
            .getOrNull()
        if (api == null) {
            disabled = true
            return true
        }
        native = api

        // java.awt.Window 本身没有 title，只有 Frame/Dialog 有；Compose 的窗口是 JFrame
        title = ((window as? java.awt.Frame)?.title ?: "New Todo").ifBlank { "New Todo" }
        if (hwnd == 0L) {
            val found = api.findWindow(title)
            if (found == 0L) {
                log("hwnd not found, title=$title")
                return false
            }
            hwnd = found
            log("hwnd=0x${found.toString(16)} title=$title")
        }

        WindowTint.apply = { argb, onDark -> applyColor(api, argb, onDark) }
        bound = true
        log("bound")
        return true
    }

    private fun applyColor(api: Native, argb: Long?, onDark: Boolean) {
        if (disabled) return
        // 窗口被重建（换主题、重新登录会话等）后旧句柄会失效，这里补一次查找
        if (hwnd == 0L || !api.isAlive(hwnd)) {
            hwnd = api.findWindow(title)
            if (hwnd == 0L) {
                log("apply skipped: hwnd lost")
                return
            }
            log("hwnd rebound=0x${hwnd.toString(16)}")
        }

        val codes = IntArray(4)
        if (argb == null) {
            // 有背景图时交回系统默认，避免照片上压一条纯色横条
            codes[0] = api.set(hwnd, DWMWA_USE_IMMERSIVE_DARK_MODE, 0)
            codes[1] = api.set(hwnd, DWMWA_CAPTION_COLOR, COLOR_DEFAULT)
            codes[2] = api.set(hwnd, DWMWA_TEXT_COLOR, COLOR_DEFAULT)
            codes[3] = api.set(hwnd, DWMWA_BORDER_COLOR, COLOR_DEFAULT)
        } else {
            val colorRef = toColorRef(argb)
            // 深色标题栏必须显式给白字 + 深色系统按钮，否则 Windows 仍按浅色主题画黑字黑按钮
            codes[0] = api.set(hwnd, DWMWA_USE_IMMERSIVE_DARK_MODE, if (onDark) 1 else 0)
            codes[1] = api.set(hwnd, DWMWA_CAPTION_COLOR, colorRef)
            codes[2] = api.set(hwnd, DWMWA_TEXT_COLOR, if (onDark) 0xFFFFFF else 0x000000)
            // 边框同色，消掉标题栏与内容之间那一圈亮边
            codes[3] = api.set(hwnd, DWMWA_BORDER_COLOR, colorRef)
        }
        log("apply argb=${argb?.toString(16)} dark=$onDark hr=${codes.joinToString(",")}")

        // 只认「上色」这一项：Win10 上 35 一定失败，此时永久停用，别每次切列表都白调一遍
        if (argb != null && codes[1] != 0) {
            disabled = true
            log("caption color rejected (hr=0x${codes[1].toUInt().toString(16)}), disabled")
        }
    }

    /** 0xAARRGGBB → DWM 要的 COLORREF（0x00BBGGRR，注意是 BGR 顺序） */
    private fun toColorRef(argb: Long): Int {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return (b shl 16) or (g shl 8) or r
    }

    /** user32 / dwmapi 的最小封装：只包本功能用到的五个入口 */
    private class Native {
        private val arena: Arena = Arena.ofAuto()
        private val linker: Linker = Linker.nativeLinker()
        private val user32: SymbolLookup = SymbolLookup.libraryLookup("user32", arena)
        private val dwmapi: SymbolLookup = SymbolLookup.libraryLookup("dwmapi", arena)

        private val findWindowW = linker.downcallHandle(
            user32.find("FindWindowW").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
        )
        private val getWindowThreadProcessId = linker.downcallHandle(
            user32.find("GetWindowThreadProcessId").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS),
        )
        private val isWindow = linker.downcallHandle(
            user32.find("IsWindow").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS),
        )
        private val getForegroundWindow = linker.downcallHandle(
            user32.find("GetForegroundWindow").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.ADDRESS),
        )
        private val dwmSetWindowAttribute = linker.downcallHandle(
            dwmapi.find("DwmSetWindowAttribute").orElseThrow(),
            FunctionDescriptor.of(
                ValueLayout.JAVA_INT,      // HRESULT
                ValueLayout.ADDRESS,       // HWND
                ValueLayout.JAVA_INT,      // dwAttribute
                ValueLayout.ADDRESS,       // pvAttribute
                ValueLayout.JAVA_INT,      // cbAttribute
            ),
        )

        /**
         * 按标题找本进程的窗口。标题命中的可能是别的实例，所以用 pid 核对；
         * 标题没命中（窗口还没显示）时退回前台窗口。
         */
        fun findWindow(windowTitle: String): Long {
            val pid = ProcessHandle.current().pid()
            val byTitle = hwndOfTitle(windowTitle)
            if (byTitle != 0L && pidOf(byTitle) == pid) return byTitle
            val foreground = (getForegroundWindow.invoke() as MemorySegment).address()
            if (foreground != 0L && pidOf(foreground) == pid) return foreground
            return 0
        }

        private fun hwndOfTitle(windowTitle: String): Long {
            Arena.ofConfined().use { a ->
                // Windows 只认 UTF-16LE（wchar_t），不能直接传 UTF-8
                val buffer = a.allocate(((windowTitle.length + 1) * 2).toLong(), 2)
                for (i in windowTitle.indices) {
                    buffer.setAtIndex(ValueLayout.JAVA_CHAR, i.toLong(), windowTitle[i])
                }
                val handle = findWindowW.invoke(MemorySegment.NULL, buffer) as MemorySegment
                return handle.address()
            }
        }

        private fun pidOf(windowHandle: Long): Long {
            Arena.ofConfined().use { a ->
                val out = a.allocate(ValueLayout.JAVA_INT)
                getWindowThreadProcessId.invoke(MemorySegment.ofAddress(windowHandle), out)
                return out.get(ValueLayout.JAVA_INT, 0).toLong() and 0xFFFF_FFFFL
            }
        }

        fun isAlive(windowHandle: Long): Boolean =
            (isWindow.invoke(MemorySegment.ofAddress(windowHandle)) as Int) != 0

        fun set(windowHandle: Long, attribute: Int, value: Int): Int {
            Arena.ofConfined().use { a ->
                val segment = a.allocate(ValueLayout.JAVA_INT)
                segment.set(ValueLayout.JAVA_INT, 0, value)
                return dwmSetWindowAttribute.invoke(
                    MemorySegment.ofAddress(windowHandle),
                    attribute,
                    segment,
                    ValueLayout.JAVA_INT.byteSize().toInt(),
                ) as Int
            }
        }
    }
}
