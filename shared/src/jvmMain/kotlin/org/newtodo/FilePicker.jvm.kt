package org.newtodo

import javax.swing.JFileChooser
import javax.swing.UIManager

actual fun pickCsvFolder(isExport: Boolean, onPicked: (String?) -> Unit) {
    runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
    val chooser = JFileChooser()
    chooser.dialogTitle = if (isExport) "选择导出目录" else "选择 CSV 来源目录"
    chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    chooser.isAcceptAllFileFilterUsed = false
    val approveLabel = if (isExport) "导出到这里" else "从此导入"
    val dir = if (chooser.showDialog(null, approveLabel) == JFileChooser.APPROVE_OPTION) {
        chooser.selectedFile?.absolutePath
    } else {
        null
    }
    onPicked(dir)
}

// 桌面端选的就是最终目标目录，无需收尾
actual fun onCsvWorkFinished(isExport: Boolean) {}
