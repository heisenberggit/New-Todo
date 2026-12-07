import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.io.File
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.newtodo.NewTodoViewModel
import org.newtodo.data.buildDatabase
import org.newtodo.resources.Res
import org.newtodo.resources.app_icon
import org.newtodo.ui.NewTodoApp

// 对齐 Microsoft To Do 窗口内容区尺寸。
// 微软桌面端最小窗口实测（100% 缩放，1px = 1dp）：
//   可见外框 362x502（含 1px 边框），标题栏 32，正文 360x468
// 本应用 JFrame 装饰实测：insets = (top 31, left 8, bottom 8, right 8)
//   → 外框 = 正文 + 16（宽）/ +39（高）
// 所以最小外框 = 360+16 x 468+39 = 376x507，正文正好等于微软的 360x468。
private const val MIN_CONTENT_WIDTH = 360
private const val MIN_CONTENT_HEIGHT = 468
private const val FALLBACK_MIN_WINDOW_WIDTH = 376
private const val FALLBACK_MIN_WINDOW_HEIGHT = 507

// 默认就开在微软最小窗口尺寸，方便直接做像素差值与基线截图
private const val DEFAULT_WINDOW_WIDTH = FALLBACK_MIN_WINDOW_WIDTH.toFloat()
private const val DEFAULT_WINDOW_HEIGHT = FALLBACK_MIN_WINDOW_HEIGHT.toFloat()

private data class WindowPrefs(val width: Float, val height: Float)

private fun loadWindowPrefs(dataDir: File): WindowPrefs {
    val fallback = WindowPrefs(DEFAULT_WINDOW_WIDTH, DEFAULT_WINDOW_HEIGHT)
    return runCatching {
        val f = File(dataDir, "window.prefs")
        if (!f.exists() || f.length() == 0L) return@runCatching fallback
        val parts = f.readText().trim().split(Regex("\\s+"))
        val w = parts.getOrNull(0)?.toFloatOrNull() ?: return@runCatching fallback
        val h = parts.getOrNull(1)?.toFloatOrNull() ?: return@runCatching fallback
        // 旧配置可能小于新阈值，读回时就抬到最小尺寸，避免启动后立即被拉扯
        WindowPrefs(
            w.coerceAtLeast(FALLBACK_MIN_WINDOW_WIDTH.toFloat()),
            h.coerceAtLeast(FALLBACK_MIN_WINDOW_HEIGHT.toFloat()),
        )
    }.getOrDefault(fallback)
}

/**
 * 计算最小窗框：正文 360x468 + 装饰 insets。
 * 首次显示前 insets 可能为 0，此时回落到常量 376x507。
 */
private fun computeMinFrameSize(window: java.awt.Window): Pair<Int, Int> {
    val insets = window.insets
    val w = if (insets.left + insets.right > 0) {
        MIN_CONTENT_WIDTH + insets.left + insets.right
    } else {
        FALLBACK_MIN_WINDOW_WIDTH
    }
    val h = if (insets.top + insets.bottom > 0) {
        MIN_CONTENT_HEIGHT + insets.top + insets.bottom
    } else {
        FALLBACK_MIN_WINDOW_HEIGHT
    }
    return w to h
}

private fun saveWindowPrefs(dataDir: File, width: Float, height: Float) {
    runCatching {
        dataDir.mkdirs()
        // 兜底：任何路径都不让配置落成小于最小尺寸，否则下次启动又被拽回去
        val w = maxOf(width, FALLBACK_MIN_WINDOW_WIDTH.toFloat())
        val h = maxOf(height, FALLBACK_MIN_WINDOW_HEIGHT.toFloat())
        File(dataDir, "window.prefs").writeText("$w $h")
    }
}

fun main() = application {
    val dataDir = File(System.getProperty("user.home"), ".newtodo")
    dataDir.mkdirs()
    val dbFile = File(dataDir, "newtodo.db")
    val db = remember { buildDatabase(dbFile.absolutePath) }
    val settingsFile = File(dataDir, "settings.json")
    val viewModel = remember {
        NewTodoViewModel(
            db,
            settingsFile.absolutePath,
            device = "desktop",
        )
    }
    LaunchedEffect(Unit) { viewModel.load() }

    val initialPrefs = remember { loadWindowPrefs(dataDir) }
    val customIcon = remember<androidx.compose.ui.graphics.painter.Painter?> {
        runCatching {
            val text = settingsFile.readText()
            val key = "\"iconPath\""
            val idx = text.indexOf(key)
            if (idx < 0) return@runCatching null
            val colon = text.indexOf(':', idx)
            if (colon < 0) return@runCatching null
            val q1 = text.indexOf('"', colon + 1)
            if (q1 < 0) return@runCatching null
            val q2 = text.indexOf('"', q1 + 1)
            if (q2 < 0) return@runCatching null
            val path = text.substring(q1 + 1, q2).replace("\\\\", "\\")
            if (path.isBlank()) return@runCatching null
            org.newtodo.ui.fileImagePainter(path)?.let { bmp ->
                androidx.compose.ui.graphics.painter.BitmapPainter(bmp)
            }
        }.getOrNull()
    }
    val windowState = rememberWindowState(
        width = initialPrefs.width.dp,
        height = initialPrefs.height.dp,
    )
    LaunchedEffect(windowState.size) {
        delay(400)
        val size = windowState.size
        saveWindowPrefs(dataDir, size.width.value, size.height.value)
    }

    Window(
        onCloseRequest = {
            val size = windowState.size
            saveWindowPrefs(dataDir, size.width.value, size.height.value)
            viewModel.close()
            runCatching { db.close() }
            exitApplication()
        },
        title = "New Todo",
        icon = customIcon ?: painterResource(Res.drawable.app_icon),
        state = windowState,
    ) {
        LaunchedEffect(window) {
            val (w, h) = computeMinFrameSize(window)
            window.minimumSize = java.awt.Dimension(w, h)
            // 窗口句柄可能晚于首次组合就绪（要先真正显示出来才找得到）：
            // 最多试 3 秒，仍失败就保持系统默认标题栏，并把原因留在 titlebar.log
            repeat(30) {
                if (org.newtodo.ui.desktop.WindowCaption.bind(window)) return@LaunchedEffect
                delay(100)
            }
        }
        NewTodoApp(viewModel)
    }
}
