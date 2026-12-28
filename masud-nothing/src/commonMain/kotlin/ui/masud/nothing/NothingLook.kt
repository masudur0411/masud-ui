// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.nothing

import androidx.compose.runtime.Composable
import ui.masud.theme.MasudColorScheme
import ui.masud.theme.MasudControlPalette
import ui.masud.theme.MasudLook
import ui.masud.theme.MasudLookColors
import ui.masud.theme.MasudLooks

/**
 * Nothing 外观：黑白灰配色，用红色表示选中。文字默认与 Masud 相同，想要 Nothing 风格的标题：
 *
 * ```kotlin
 * val titles = nothingTextStyles()
 * val look = remember(titles) { MasudLooks.Nothing.customize { textStyles = titles } }
 * MasudTheme(look = look) { App() }
 * ```
 */
public val MasudLooks.Nothing: MasudLook get() = NothingLook

/** Nothing 的黑白灰配色，用红色表示选中。深色时背景默认是深灰。 */
public val MasudLookColors.Companion.Nothing: MasudLookColors get() = NothingLookColors

private val NothingLook: MasudLook = MasudLooks.Masud.customize { colors = NothingLookColors }

private object NothingLookColors : MasudLookColors {
    @Composable
    override fun colorScheme(isDark: Boolean, pureBlackDark: Boolean?): MasudColorScheme =
        nothingColorScheme(isDark, pureBlackDark = pureBlackDark == true)

    override fun controlPalette(isDark: Boolean): MasudControlPalette = nothingControlPalette(isDark)
}
