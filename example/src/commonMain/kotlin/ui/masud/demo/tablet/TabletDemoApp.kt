// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.tablet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import ui.masud.demo.ComponentEntries
import ui.masud.demo.DemoDestination
import ui.masud.demo.EffectEntries
import ui.masud.demo.LocalDemoAppearance
import ui.masud.demo.NavigationEntries
import ui.masud.demo.catalog.CatalogGrid
import ui.masud.demo.tr
import ui.masud.navigation.MasudNavigationPlacementDefaults
import ui.masud.navigation.rememberMasudNavigator
import ui.masud.theme.ThemeController

/** 平板和桌面宽窗口共用此宿主。卡片栈、双向历史、任务面板与手机导航独立。 */
@Composable
internal fun TabletDemoApp(
    controller: ThemeController,
    initialRoute: String,
    initialBlurSection: Int,
    listMode: Boolean,
    changeView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shortcutsEnabled: Boolean = true,
) {
    val width = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    TabletDemoShell(
        controller = controller,
        initialRoute = initialRoute,
        nav = rememberMasudNavigator("home"),
        listMode = listMode,
        changeView = changeView,
        componentEntries = ComponentEntries,
        effectEntries = EffectEntries,
        navigationEntries = NavigationEntries,
        placement = MasudNavigationPlacementDefaults.resolve(
            availableWidth = width,
            hasDirectory = true,
            preferred = LocalDemoAppearance.current?.navigationPlacement,
        ),
        canDockSidebar = width >= TabletSplitThreshold,
        modifier = modifier,
        shortcutsEnabled = shortcutsEnabled,
    ) { route ->
        val navigation = checkNotNull(LocalTabletNavigation.current)
        DemoDestination(
            route,
            controller,
            initialBlurSection,
            onCatalogView = { list ->
                changeView(list)
                navigation.showCatalog()
            },
        ) { CatalogGrid(tr("组件"), ComponentEntries, listMode, changeView) }
    }
}
