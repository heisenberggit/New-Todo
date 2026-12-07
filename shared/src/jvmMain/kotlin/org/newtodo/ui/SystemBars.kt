package org.newtodo.ui

import androidx.compose.runtime.Composable

/** 桌面端没有系统状态栏，空实现 */
@Composable
actual fun ApplySystemBarIcons(darkBackground: Boolean) = Unit
