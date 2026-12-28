// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme as materialDarkColors
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import ui.masud.theme.MasudColorScheme
import ui.masud.theme.darkColorScheme
import ui.masud.theme.dynamicMasudColorScheme
import ui.masud.theme.lightColorScheme

class MaterialDesktopColorsTest {
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun desktopKeepsHostOverridesSeparateFromDynamicFallback() {
        val host = materialDarkColors(primary = Color.Cyan, surfaceContainerHigh = Color.DarkGray)
        lateinit var converted: MasudColorScheme
        val scene = ImageComposeScene(width = 8, height = 8, layoutDirection = LayoutDirection.Ltr) {
            MaterialTheme(colorScheme = host) {
                converted = materialMasudColorScheme()
                assertEquals(lightColorScheme(), dynamicMasudColorScheme(dark = false))
                assertEquals(darkColorScheme(), dynamicMasudColorScheme(dark = true))
            }
        }
        try {
            scene.render().close()
            assertEquals(host.masudColors(dark = true), converted)
        } finally {
            scene.close()
        }
    }
}
