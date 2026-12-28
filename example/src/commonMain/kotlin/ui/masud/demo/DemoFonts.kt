// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import ui.masud.theme.MasudTextStyles
import ui.masud.theme.defaultTextStyles

internal fun demoTextStyles(serif: Boolean): MasudTextStyles = with(defaultTextStyles()) {
    val title = if (serif) demoSerif else demoSans
    copy(
        displayLarge = displayLarge.copy(fontFamily = title),
        displayMedium = displayMedium.copy(fontFamily = title),
        displaySmall = displaySmall.copy(fontFamily = title),
        headlineLarge = headlineLarge.copy(fontFamily = title),
        headlineMedium = headlineMedium.copy(fontFamily = title),
        headlineSmall = headlineSmall.copy(fontFamily = title),
        titleLarge = titleLarge.copy(fontFamily = demoSans),
        titleMedium = titleMedium.copy(fontFamily = demoSans),
        titleSmall = titleSmall.copy(fontFamily = demoSans),
        bodyLarge = bodyLarge.copy(fontFamily = demoSans),
        bodyMedium = bodyMedium.copy(fontFamily = demoSans),
        bodySmall = bodySmall.copy(fontFamily = demoSans),
        labelLarge = labelLarge.copy(fontFamily = demoSans),
        labelMedium = labelMedium.copy(fontFamily = demoSans),
        labelSmall = labelSmall.copy(fontFamily = demoSans),
        largeTitle = largeTitle.copy(fontFamily = title),
        navTitle = navTitle.copy(fontFamily = title),
        body = body.copy(fontFamily = demoSans),
        subhead = subhead.copy(fontFamily = demoSans),
        footnote = footnote.copy(fontFamily = demoSans),
    )
}
