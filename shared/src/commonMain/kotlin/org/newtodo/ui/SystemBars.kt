package org.newtodo.ui

import androidx.compose.runtime.Composable

/**
 * 让系统状态栏 / 导航栏的图标颜色跟随当前页面背景明暗。
 *
 * @param darkBackground 背景偏深时为 true，此时系统栏图标改用浅色（白色）。
 *                       桌面端为空实现。
 */
@Composable
expect fun ApplySystemBarIcons(darkBackground: Boolean)
