// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.material3

import androidx.compose.material3.ColorScheme
import ui.masud.theme.MasudColorScheme

/**
 * 把 Material 3 配色转换成 Masud 配色。在界面里读取当前主题时，用 [materialMasudColorScheme]。
 *
 * @param dark 是否为深色。
 */
public fun ColorScheme.toMasudColorScheme(dark: Boolean = isDarkScheme): MasudColorScheme = masudColors(dark)
