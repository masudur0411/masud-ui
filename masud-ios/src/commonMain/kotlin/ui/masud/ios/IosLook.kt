// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.ios

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import ui.masud.theme.MasudColorScheme
import ui.masud.theme.MasudControlPalette
import ui.masud.theme.MasudGlassDefaults
import ui.masud.theme.MasudLook
import ui.masud.theme.MasudLookColors
import ui.masud.theme.MasudLooks

/**
 * iOS 外观：系统颜色、分组卡片列表和液态玻璃。不想要玻璃时改掉这一项：
 *
 * ```kotlin
 * MasudTheme(look = MasudLooks.Ios.customize { glass = null }) { App() }
 * ```
 */
public val MasudLooks.Ios: MasudLook get() = IosLook

/** iOS 系统颜色。深色时背景默认是纯黑。 */
public val MasudLookColors.Companion.Ios: MasudLookColors get() = IosLookColors(highContrast = false)

/** 高对比度的 iOS 系统颜色，与系统设置里的「增强对比度」对应。 */
public val MasudLookColors.Companion.IosHighContrast: MasudLookColors get() = IosLookColors(highContrast = true)

private val IosLook: MasudLook = MasudLooks.Masud.customize {
    colors = IosLookColors(highContrast = false)
    glass = MasudGlassDefaults.Regular
}

private data class IosLookColors(private val highContrast: Boolean) : MasudLookColors {
    @Composable
    override fun colorScheme(isDark: Boolean, pureBlackDark: Boolean?): MasudColorScheme =
        iosColorScheme(isDark, highContrast, pureBlackDark = pureBlackDark != false)

    override fun controlPalette(isDark: Boolean): MasudControlPalette = iosControlPalette(isDark, highContrast)

    override fun providedValues(isDark: Boolean, pureBlackDark: Boolean?): List<ProvidedValue<*>> =
        listOf(LocalIosPalette provides IosPalette.of(isDark, highContrast, pureBlackDark = pureBlackDark != false))
}
