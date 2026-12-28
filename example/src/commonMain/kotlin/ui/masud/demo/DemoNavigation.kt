// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import ui.masud.basic.LocalMasudSheetPresentation
import ui.masud.basic.MasudSheetPresentation
import ui.masud.demo.tablet.LocalTabletNavigation
import ui.masud.demo.tablet.TabletPanelCloseButton
import ui.masud.navigation.MasudBackButton

internal fun catalogRoute(index: Int): String = "home/$index"

/** 只共享页面可发出的操作，堆栈和动画由各端分别管理。 */
@Stable
internal interface DemoNavigation {
    fun open(route: String, from: String? = null)

    fun back()
}

/** 应用建好导航后回调一次，供入口在界面外面控制页面。 */
internal val LocalDemoNavigationListener = staticCompositionLocalOf<((DemoNavigation) -> Unit)?> { null }

@Composable
internal fun ReportDemoNavigation(navigation: DemoNavigation) {
    val listener = LocalDemoNavigationListener.current ?: return
    LaunchedEffect(navigation) { listener(navigation) }
}

@Composable
internal fun rememberDemoNavigation(): DemoNavigation = LocalTabletNavigation.current ?: rememberPhoneNavigation()

@Composable
internal fun DemoNavigationButtons() {
    if (LocalTabletNavigation.current == null) {
        MasudBackButton(history = ::routeTitle)
    } else {
        TabletPanelCloseButton()
    }
}

@Composable
internal fun demoSheetPresentation(): MasudSheetPresentation = LocalMasudSheetPresentation.current ?: MasudSheetPresentation.Bottom
