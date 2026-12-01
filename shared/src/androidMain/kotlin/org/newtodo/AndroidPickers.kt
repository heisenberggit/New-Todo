package org.newtodo

/**
 * SAF 桥接：commonMain 的 expect 函数是同步签名，但安卓的文件选择是异步（ActivityResult）。
 * MainActivity 在 setContent 时把启动器注册进来，expect 实现只做转发。
 */
object AndroidPickers {
    /** 选一张图片 → 已复制到应用私有目录的本地文件路径；取消/失败回调 null */
    var pickImage: (onPicked: (String?) -> Unit) -> Unit = { cb -> cb(null) }

    /**
     * 选一个目录。isExport=true 回调「待写入的本地工作目录」（写完后由 MainActivity 回拷到用户目录）；
     * isExport=false 回调「已把目录内全部 CSV 拷入的本地工作目录」；取消/失败回调 null
     */
    var pickCsvDir: (isExport: Boolean, onPicked: (String?) -> Unit) -> Unit = { _, cb -> cb(null) }

    /** CSV 写盘结束后的收尾（导出：把临时目录回拷到 SAF 目录）；由 MainActivity 注册 */
    var finishCsvWork: (isExport: Boolean) -> Unit = {}
}
