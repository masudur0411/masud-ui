// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.CatalogGroup
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.tr

internal val platformCatalogEntries: List<CatalogEntry> = listOf(
    CatalogEntry(
        id = "desktop-window",
        title = "桌面窗口",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.DESKTOP,
        page = { DesktopWindowPage(it) },
    ),
    CatalogEntry(
        id = "m3-selection",
        title = "M3 控件",
        group = CatalogGroup.Components,
        glyph = DemoIcons.M3_SELECTION,
        page = { M3ControlsPage(it) },
    ),
    CatalogEntry(
        id = "markdown",
        title = "富文本",
        group = CatalogGroup.Components,
        glyph = DemoIcons.MARKDOWN,
        page = { MarkdownPage(it) },
    ),
    CatalogEntry(
        id = "typed-nav",
        title = "类型化导航",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.TYPED_NAV,
        page = { TypedNavPage(it) },
    ),
)

@Composable
internal fun demoNavigationBars() = WindowInsets.navigationBars

@Composable
internal fun DemoTextToolbar(arrow: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier) { content() }
}

internal fun keyboardToolbarFooter() = tr("按 Tab 切换输入框。", "Press Tab to move between fields.", "Pulsa Tab para cambiar de campo.")
