// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.m3

import ui.masud.theme.MasudListStyle
import ui.masud.theme.MasudLook
import ui.masud.theme.MasudLookColors
import ui.masud.theme.MasudLooks
import ui.masud.theme.MasudTopBarStyle

/**
 * Material 3 外观：从壁纸取色，表面带主题色调，列表每行分开，开关、滑块和勾选框使用 Material 3 的样式。
 * 全部由 Masud 绘制，不需要 Google 的 `material3` 库。
 *
 * ```kotlin
 * // 换成应用自己的主题色
 * val look = MasudLooks.Material.customize {
 *     colors = MasudLookColors.seed(Color(0xFF6750A4), tonalSurfaces = true)
 * }
 * MasudTheme(look = look) { App() }
 * ```
 */
public val MasudLooks.Material: MasudLook get() = MaterialLook

private val MaterialLook: MasudLook = MasudLooks.Masud.customize {
    colors = MasudLookColors.wallpaper(tonalSurfaces = true)
    lists = MasudListStyle.Separate
    controls = M3ControlStyle
    topBar = MasudTopBarStyle.SolidFade
}
