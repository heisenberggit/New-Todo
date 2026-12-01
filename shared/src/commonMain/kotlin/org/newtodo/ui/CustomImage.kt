package org.newtodo.ui

import androidx.compose.ui.graphics.ImageBitmap

// 自定义背景图片：从文件路径加载位图（桌面用 skia，安卓用 BitmapFactory）
expect fun fileImagePainter(path: String): ImageBitmap?

// 打开系统文件选择器挑一张图片，复制进应用数据目录后回调绝对路径；取消/失败回调 null
expect fun pickCustomImageFile(onPicked: (String?) -> Unit)