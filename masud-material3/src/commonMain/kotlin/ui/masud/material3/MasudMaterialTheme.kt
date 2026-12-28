// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.material3

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import ui.masud.anim.LocalMasudReduceMotion
import ui.masud.anim.masudReduceMotion
import ui.masud.m3.LocalM3ReduceMotion
import ui.masud.theme.LocalMasudControlPalette
import ui.masud.theme.MasudColorScheme
import ui.masud.theme.MasudControlPalette
import ui.masud.theme.MasudHostTheme
import ui.masud.theme.MasudMaterials
import ui.masud.theme.MasudShadows

private val SolidMaterials = MasudMaterials(scrollEdge = null)
private val ControlShadows = MasudShadows()

/**
 * 把当前 Material 3 主题的配色转换成 Masud 配色。使用 [MasudMaterialTheme] 时会自动转换。
 *
 * @param dark 当前是否为深色，默认根据背景和文字的明暗判断。
 */
@Composable
public fun materialMasudColorScheme(dark: Boolean = MaterialTheme.colorScheme.isDarkScheme): MasudColorScheme {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme, dark) { scheme.masudColors(dark) }
}

/**
 * 在 Material 3 应用里使用 Masud 组件，自动沿用当前的颜色、文字和圆角。可以只包住一个控件，也可以包住整个页面。
 *
 * ```kotlin
 * MaterialTheme {
 *     MasudMaterialTheme { MasudSwitch(checked, { checked = it }) }
 * }
 * ```
 *
 * @param dark 当前是否为深色，默认根据背景和文字的明暗判断。
 * @param materials 栏、菜单和面板使用玻璃还是纯色，默认为纯色。
 * @param useMasudControls 是否使用 Masud 的控件外观、动画和阴影。为 `false` 时部分控件使用 Material 3 的样式。
 * @param content 使用 Masud 组件的界面。
 */
@Composable
public fun MasudMaterialTheme(
    dark: Boolean = MaterialTheme.colorScheme.isDarkScheme,
    materials: MasudMaterials = SolidMaterials,
    useMasudControls: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val palette = remember(scheme) {
        MasudControlPalette(
            thumb = scheme.onPrimary,
            inactiveTrack = scheme.surfaceContainerHighest,
            sliderThumb = scheme.primary,
            listChevron = scheme.onSurfaceVariant,
            switchTrack = scheme.primary,
            fill = scheme.surfaceContainerHighest,
            listDivider = scheme.outlineVariant,
            tabSelected = scheme.onSecondaryContainer,
        )
    }
    // 桥外的减弱值（应用设置或系统），供 M3 控件使用；嵌套桥时沿用外层已捕获的值，不被外层强制值污染
    val outerReduce = LocalM3ReduceMotion.current ?: masudReduceMotion()
    CompositionLocalProvider(
        LocalMasudControlPalette provides palette,
        LocalM3ReduceMotion provides outerReduce,
        LocalMasudReduceMotion provides if (useMasudControls) LocalMasudReduceMotion.current else true,
    ) {
        MasudHostTheme(
            colors = materialMasudColorScheme(dark),
            textStyles = remember(type) { type.masudTextStyles() },
            shapes = remember(shapes) { shapes.masudShapes() },
            materials = materials,
            shadows = if (useMasudControls) ControlShadows else MasudShadows.None,
            controls = if (useMasudControls) null else MaterialControls,
            contentColor = LocalContentColor.current,
            textStyle = LocalTextStyle.current,
            content = content,
        )
    }
}
