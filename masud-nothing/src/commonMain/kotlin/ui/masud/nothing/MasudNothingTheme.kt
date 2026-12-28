// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.nothing

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import ui.masud.theme.LocalMasudControlPalette
import ui.masud.theme.MasudMaterials
import ui.masud.theme.MasudMotionScheme
import ui.masud.theme.MasudShapes
import ui.masud.theme.MasudTextStyles
import ui.masud.theme.MasudTheme
import ui.masud.theme.animateMasudColorScheme
import ui.masud.theme.defaultMotionScheme
import ui.masud.theme.defaultShapes
import ui.masud.theme.defaultTextStyles

private val SolidNothingMaterials = MasudMaterials()

/**
 * Nothing 风格的主题：黑白灰配色，用红色表示选中。代替 `MasudTheme` 放在应用根部，组件用法不变。
 * 文字默认与 Masud 相同，需要 Nothing 风格的标题时，给 [textStyles] 传 [nothingTextStyles]。
 *
 * @param isDark 是否为深色。
 * @param pureBlackDark 深色时背景是否使用纯黑。为 `false` 时使用深灰。
 * @param textStyles 文字样式。
 * @param shapes 圆角规格。
 * @param motionScheme 动画。
 * @param materials 栏、菜单和面板使用玻璃还是纯色，默认为纯色。
 * @param content 应用内容。
 */
@Composable
public fun MasudNothingTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    pureBlackDark: Boolean = false,
    textStyles: MasudTextStyles = defaultTextStyles(),
    shapes: MasudShapes = defaultShapes(),
    motionScheme: MasudMotionScheme = defaultMotionScheme(),
    materials: MasudMaterials = SolidNothingMaterials,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalMasudControlPalette provides nothingControlPalette(isDark)) {
        MasudTheme(
            colors = animateMasudColorScheme(nothingColorScheme(isDark, pureBlackDark = pureBlackDark)),
            textStyles = textStyles,
            shapes = shapes,
            motionScheme = motionScheme,
            materials = materials,
            content = content,
        )
    }
}

@Deprecated("Binary compatibility bridge", level = DeprecationLevel.HIDDEN)
@Composable
public fun MasudNothingTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    textStyles: MasudTextStyles = defaultTextStyles(),
    shapes: MasudShapes = defaultShapes(),
    motionScheme: MasudMotionScheme = defaultMotionScheme(),
    materials: MasudMaterials = SolidNothingMaterials,
    content: @Composable () -> Unit,
) {
    MasudNothingTheme(
        isDark = isDark,
        pureBlackDark = false,
        textStyles = textStyles,
        shapes = shapes,
        motionScheme = motionScheme,
        materials = materials,
        content = content,
    )
}
