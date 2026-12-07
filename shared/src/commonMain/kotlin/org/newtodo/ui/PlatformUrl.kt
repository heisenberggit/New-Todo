package org.newtodo.ui

/** 用系统默认浏览器/应用打开外部链接（桌面端用默认浏览器，安卓端走 ACTION_VIEW） */
expect fun openExternalUrl(url: String)
