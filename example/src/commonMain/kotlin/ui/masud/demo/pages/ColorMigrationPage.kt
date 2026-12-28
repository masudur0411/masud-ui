// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ui.masud.anim.masudReduceMotion
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.supportsWallpaperColors
import ui.masud.demo.theme.ThemeColorPalette
import ui.masud.demo.theme.ThemeSurfaceLevels
import ui.masud.demo.tr
import ui.masud.theme.MasudHostTheme
import ui.masud.theme.MasudTheme
import ui.masud.theme.animateMasudColorScheme
import ui.masud.theme.darkColorScheme
import ui.masud.theme.dynamicMasudColorScheme
import ui.masud.theme.lightColorScheme

/** 对比系统资源和默认色板，预览不改变应用配色。 */
@Composable
fun ColorMigrationPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var source by rememberSaveable { mutableIntStateOf(if (supportsWallpaperColors) 0 else 1) }
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSettingsSection(title = null) {
                Toggles(
                    tr("配色"),
                    buildList {
                        if (supportsWallpaperColors) add(tr("壁纸取色") to 0)
                        add("Masud" to 1)
                        add(tr("当前主题", "Current theme", "Tema actual") to 2)
                    },
                    source,
                    stackWhenNarrow = true,
                ) { source = it }
            }
        }
        panel {
            val current = MasudTheme.colorScheme
            val target = when (source) {
                0 -> dynamicMasudColorScheme(current.isDark)
                1 -> if (current.isDark) darkColorScheme() else lightColorScheme()
                else -> current
            }
            MasudHostTheme(
                colors = animateMasudColorScheme(target, animate = !masudReduceMotion()),
                textStyles = MasudTheme.textStyles,
                shapes = MasudTheme.shapes,
            ) {
                ThemeColorPalette(tr("主题色板"))
                ThemeSurfaceLevels(tr("表面层级"))
            }
        }
    }
}
