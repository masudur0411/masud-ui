// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.ios

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import ui.masud.theme.LocalMasudControlPalette
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudGlassDefaults
import ui.masud.theme.MasudMaterials
import ui.masud.theme.MasudMotionScheme
import ui.masud.theme.MasudScrollEdge
import ui.masud.theme.MasudShapes
import ui.masud.theme.MasudTextStyles
import ui.masud.theme.MasudTheme
import ui.masud.theme.animateMasudColorScheme
import ui.masud.theme.defaultMotionScheme
import ui.masud.theme.defaultShapes
import ui.masud.theme.defaultTextStyles
import ui.masud.theme.masudGlassMaterials

/**
 * iOS 风格的主题，使用 iOS 系统颜色和玻璃栏。代替 `MasudTheme` 放在应用根部，组件用法不变。
 *
 * @param isDark 是否为深色。
 * @param highContrast 是否使用高对比度颜色。
 * @param pureBlackDark 深色时背景是否使用纯黑。为 `false` 时使用深灰。
 * @param textStyles 文字样式。
 * @param shapes 圆角规格。
 * @param motionScheme 动画。
 * @param glass 栏、菜单和面板是否使用玻璃。
 * @param blur 内容滚到顶栏后面时是否模糊。
 * @param glassMaterial 使用哪种玻璃。
 * @param materials 分别指定各处的材质。设置后不再使用上面三项。
 * @param content 应用内容。
 */
@Composable
public fun MasudIosTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    pureBlackDark: Boolean = true,
    textStyles: MasudTextStyles = defaultTextStyles(),
    shapes: MasudShapes = defaultShapes(),
    motionScheme: MasudMotionScheme = defaultMotionScheme(),
    glass: Boolean = true,
    blur: Boolean = true,
    glassMaterial: MasudGlass = MasudGlassDefaults.Regular,
    materials: MasudMaterials = iosMaterials(glass = glass, blur = blur, glassMaterial = glassMaterial),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMasudControlPalette provides iosControlPalette(isDark, highContrast),
        LocalIosPalette provides IosPalette.of(isDark, highContrast, pureBlackDark = pureBlackDark),
    ) {
        MasudTheme(
            colors = animateMasudColorScheme(iosColorScheme(isDark, highContrast, pureBlackDark = pureBlackDark)),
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
public fun MasudIosTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    textStyles: MasudTextStyles = defaultTextStyles(),
    shapes: MasudShapes = defaultShapes(),
    motionScheme: MasudMotionScheme = defaultMotionScheme(),
    glass: Boolean = true,
    blur: Boolean = true,
    glassMaterial: MasudGlass = MasudGlassDefaults.Regular,
    materials: MasudMaterials = iosMaterials(glass = glass, blur = blur, glassMaterial = glassMaterial),
    content: @Composable () -> Unit,
) {
    MasudIosTheme(
        isDark = isDark,
        highContrast = highContrast,
        pureBlackDark = true,
        textStyles = textStyles,
        shapes = shapes,
        motionScheme = motionScheme,
        glass = glass,
        blur = blur,
        glassMaterial = glassMaterial,
        materials = materials,
        content = content,
    )
}

/**
 * 创建 iOS 风格的材质，玻璃和顶栏模糊可以分别开关。传给任何主题的 `materials` 都可以使用。
 *
 * @param glass 栏、菜单和面板是否使用玻璃。
 * @param blur 内容滚到顶栏后面时是否模糊。
 * @param glassMaterial 使用哪种玻璃。
 */
public fun iosMaterials(
    glass: Boolean = true,
    blur: Boolean = true,
    glassMaterial: MasudGlass = MasudGlassDefaults.Regular,
): MasudMaterials {
    if (glassMaterial === MasudGlassDefaults.Regular) {
        return when {
            glass && blur -> MaterialsGlassBlur
            glass -> MaterialsGlassNoBlur
            blur -> MaterialsSolidBlur
            else -> MaterialsSolidNoBlur
        }
    }
    val edge = if (blur) MasudScrollEdge.Default else null
    return if (glass) masudGlassMaterials(glassMaterial, scrollEdge = edge) else MasudMaterials(scrollEdge = edge)
}

private val MaterialsGlassBlur = masudGlassMaterials(MasudGlassDefaults.Regular, scrollEdge = MasudScrollEdge.Default)
private val MaterialsGlassNoBlur = masudGlassMaterials(MasudGlassDefaults.Regular, scrollEdge = null)
private val MaterialsSolidBlur = MasudMaterials(scrollEdge = MasudScrollEdge.Default)
private val MaterialsSolidNoBlur = MasudMaterials(scrollEdge = null)
