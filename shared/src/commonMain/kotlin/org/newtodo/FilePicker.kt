package org.newtodo

/**
 * 选择 CSV 导出/导入目录。
 * 桌面端同步弹目录选择框后立即回调；安卓端走 SAF（异步），用户选完目录、准备工作目录后再回调。
 * @param isExport true=导出（选目标目录）；false=导入（选来源目录）
 * @param onPicked 回调可直接交给 CsvExporter/CsvImporter 的**本地目录**路径；取消或失败回调 null
 */
expect fun pickCsvFolder(isExport: Boolean, onPicked: (String?) -> Unit)

/**
 * CSV 导出/导入写盘结束后的平台收尾。
 * 安卓端：导出时把临时目录里的 CSV 回拷到用户用 SAF 选中的目录，并更新提示文案。
 * 桌面端：无需处理（用户选的就是目标目录）。
 */
expect fun onCsvWorkFinished(isExport: Boolean)
