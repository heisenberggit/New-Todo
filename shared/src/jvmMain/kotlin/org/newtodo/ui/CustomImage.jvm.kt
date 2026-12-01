package org.newtodo.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.io.File
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter
import org.jetbrains.skia.Image
import org.newtodo.sync.generateUuid

actual fun fileImagePainter(path: String): ImageBitmap? = try {
    val bytes = File(path).readBytes()
    Image.makeFromEncoded(bytes).toComposeImageBitmap()
} catch (e: Exception) {
    null
}

actual fun pickCustomImageFile(onPicked: (String?) -> Unit) {
    SwingUtilities.invokeLater {
        try {
            val chooser = JFileChooser()
            chooser.fileFilter = FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png", "webp", "bmp", "gif")
            val result = chooser.showOpenDialog(null)
            if (result == JFileChooser.APPROVE_OPTION && chooser.selectedFile != null) {
                val src = chooser.selectedFile
                val dir = File(System.getProperty("user.home"), ".newtodo/custom-backgrounds").apply { mkdirs() }
                val ext = src.extension.lowercase().ifBlank { "jpg" }
                val dst = File(dir, "${generateUuid()}.$ext")
                src.copyTo(dst, overwrite = true)
                onPicked(dst.absolutePath)
            } else {
                onPicked(null)
            }
        } catch (e: Exception) {
            onPicked(null)
        }
    }
}