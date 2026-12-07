import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.newtodo.ui.rowDragGesture

/**
 * 无窗口探针：对比「手势挂在平移层内侧」和「手势挂在平移层外侧」两种结构下，
 * 鼠标实际移动 80px 时手势累计到多少位移。
 *
 * 内侧会自我抵消（行跟着鼠标走，鼠标相对行就几乎没动），表现就是一顿一顿；
 * 外侧应该正好累计 80。
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() = runBlocking {
    println("innerStructure=" + probe(gestureInsideLayer = true))
    println("outerStructure=" + probe(gestureInsideLayer = false))
}

@OptIn(ExperimentalComposeUiApi::class)
private suspend fun probe(gestureInsideLayer: Boolean): String {
    val log = mutableListOf<String>()
    var total = 0f
    val scene = ImageComposeScene(width = 240, height = 240) {
        LazyColumn(Modifier.fillMaxWidth()) {
            items(3) { i ->
                var offset by remember { mutableStateOf(0f) }
                val gesture = Modifier.rowDragGesture(
                    key = "row$i",
                    onStart = { offset = 0f; total = 0f },
                    onDrag = { dy ->
                        offset += dy
                        if (i == 0) {
                            total += dy
                            log += dy.toInt().toString()
                        }
                    },
                    onEnd = { if (i == 0) log += "end" },
                    onCancel = { },
                )
                if (gestureInsideLayer) {
                    Box(Modifier.fillMaxWidth().height(36.dp).graphicsLayer { translationY = if (i == 0) offset else 0f }) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .background(if (i % 2 == 0) Color.LightGray else Color.White)
                                .then(gesture),
                        )
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .then(gesture)
                            .graphicsLayer { translationY = if (i == 0) offset else 0f },
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .background(if (i % 2 == 0) Color.LightGray else Color.White),
                        )
                    }
                }
            }
        }
    }
    scene.render()

    val x = 100f
    val y = 18f
    scene.sendPointerEvent(PointerEventType.Press, Offset(x, y), type = PointerType.Mouse, button = PointerButton.Primary)
    delay(420)
    scene.sendPointerEvent(PointerEventType.Move, Offset(x, y + 40), type = PointerType.Mouse)
    delay(30)
    scene.render()
    scene.sendPointerEvent(PointerEventType.Move, Offset(x, y + 80), type = PointerType.Mouse)
    delay(30)
    scene.render()
    scene.sendPointerEvent(PointerEventType.Release, Offset(x, y + 80), type = PointerType.Mouse, button = PointerButton.Primary)
    delay(60)
    scene.render()
    scene.close()
    return "deltas=${log.joinToString(",")} total=${total.toInt()}"
}
