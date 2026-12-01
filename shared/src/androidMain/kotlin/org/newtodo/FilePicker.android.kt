package org.newtodo

actual fun pickCsvFolder(isExport: Boolean, onPicked: (String?) -> Unit) {
    // 由 MainActivity 注册的 SAF 启动器处理；未注册（理论上不会）时按取消回调
    AndroidPickers.pickCsvDir(isExport, onPicked)
}

actual fun onCsvWorkFinished(isExport: Boolean) {
    AndroidPickers.finishCsvWork(isExport)
}
