package org.newtodo.ui

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.newtodo.AndroidPickers

actual fun fileImagePainter(path: String): ImageBitmap? = try {
    BitmapFactory.decodeFile(path)?.asImageBitmap()
} catch (e: Exception) {
    null
}

// SAF 图片选择：由 MainActivity 注册启动器，选中后图片会复制到应用私有目录，回调本地路径
actual fun pickCustomImageFile(onPicked: (String?) -> Unit) {
    AndroidPickers.pickImage(onPicked)
}
