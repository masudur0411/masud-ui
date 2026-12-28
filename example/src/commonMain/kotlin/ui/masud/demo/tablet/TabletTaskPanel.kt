// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:compositionlocal-allowlist")

package ui.masud.demo.tablet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.MasudSheet
import ui.masud.basic.MasudSheetDefaults
import ui.masud.basic.MasudSheetDetent
import ui.masud.basic.MasudSheetPresentation
import ui.masud.basic.MasudSheetState
import ui.masud.basic.rememberMasudSheetState
import ui.masud.demo.catalog.CatalogSearchRoute
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.Glyph
import ui.masud.demo.pages.HapticPreviewRoute
import ui.masud.demo.theme.GlassPresetRoute
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.navigation.LocalMasudTitleBarReservation
import ui.masud.theme.LocalContentColor

private val LocalPanelClose = staticCompositionLocalOf<(() -> Unit)?> { null }

internal fun isTabletPanel(route: String): Boolean = when (route) {
    CatalogSearchRoute, "about", GlassPresetRoute, HapticPreviewRoute -> true
    else -> false
}

// 居中面板只有一个停靠位置，不进入手机抽屉的半屏、全屏换档分支。
@Composable
internal fun rememberTabletPanelState(): MasudSheetState = rememberMasudSheetState(listOf(MasudSheetDetent.Medium))

@Composable
internal fun TabletTaskPanel(navigation: TabletNavigation, content: @Composable (String) -> Unit) {
    val sheet = navigation.sheet
    val compact = navigation.panelRoute == HapticPreviewRoute
    MasudSheet(
        state = sheet,
        liftCenteredOnIme = navigation.panelRoute != CatalogSearchRoute,
        onDismiss = navigation::dismissed,
        grabber = false,
        presentation = MasudSheetPresentation.Centered,
        centeredMaxWidth = if (compact) 460.dp else MasudSheetDefaults.CenteredMaxWidth,
        centeredMaxHeight = if (compact) 404.dp else MasudSheetDefaults.CenteredMaxHeight,
    ) {
        val route = navigation.panelRoute ?: return@MasudSheet
        CompositionLocalProvider(
            LocalPanelClose provides sheet::hide,
            LocalMasudTitleBarReservation provides null,
        ) {
            MasudBlurCrossfade(route) { destination -> content(destination) }
        }
    }
}

@Composable
internal fun TabletPanelCloseButton() {
    val close = LocalPanelClose.current ?: return
    MasudBarIconButton(
        onClick = close,
        navId = "panel.close",
        contentKey = DemoIcons.CLOSE,
        modifier = Modifier.semantics { contentDescription = tr("关闭", "Close", "Cerrar") },
    ) { Glyph(DemoIcons.CLOSE, LocalContentColor.current) }
}
