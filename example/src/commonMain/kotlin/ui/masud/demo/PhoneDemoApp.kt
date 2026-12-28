// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudTabBarDefaults
import ui.masud.demo.catalog.CatalogGrid
import ui.masud.demo.catalog.CatalogSearchRoute
import ui.masud.demo.catalog.catalogShortcuts
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.tab
import ui.masud.demo.theme.ThemeTab
import ui.masud.navigation.MasudNavHost
import ui.masud.navigation.MasudNavigator
import ui.masud.navigation.MasudTabScaffold
import ui.masud.navigation.MasudTabScaffoldState
import ui.masud.navigation.rememberMasudNavigator
import ui.masud.navigation.rememberMasudTabScaffoldState
import ui.masud.theme.ThemeController

/** 手机的底部标签页、详情堆栈和返回路径。 */
@Composable
internal fun PhoneDemoApp(
    controller: ThemeController,
    initialRoute: String,
    initialBlurSection: Int,
    listMode: Boolean,
    changeView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shortcutsEnabled: Boolean = true,
) {
    val homeTab = initialRoute.removePrefix("home/").toIntOrNull()
    val homeTabs = rememberMasudTabScaffoldState(homeTab?.coerceIn(0, 3) ?: 0)
    // 从平板布局换过来时垫上首页，返回才有去处
    val appearance = LocalDemoAppearance.current
    val resumed = remember { appearance?.lastRoute?.takeIf { homeTab == null && it != "home" } }
    val nav = rememberMasudNavigator(if (homeTab != null || resumed != null) "home" else initialRoute)
    LaunchedEffect(nav) { if (resumed != null && !nav.canPop) nav.push(resumed) }
    SideEffect {
        appearance?.lastRoute = if (nav.current == "home") catalogRoute(homeTabs.selectedIndex) else nav.current
    }
    ReportDemoNavigation(remember(nav) { PhoneNavigation(nav) })
    MasudNavHost(
        nav,
        modifier.catalogShortcuts(
            enabled = shortcutsEnabled,
            onSearch = { if (nav.current != CatalogSearchRoute) nav.push(CatalogSearchRoute) },
            onBack = { nav.pop() },
        ),
        predictiveBack = LocalDemoAppearance.current?.predictiveBack ?: true,
    ) { route ->
        if (route == "home") {
            HomeScreen(controller, homeTabs, listMode, changeView)
        } else {
            DemoDestination(
                route,
                controller,
                initialBlurSection,
                onCatalogView = { list ->
                    changeView(list)
                    if (homeTabs.selectedIndex == 3) homeTabs.select(0)
                    nav.popTo(0)
                },
            ) { HomeScreen(controller, homeTabs, listMode, changeView) }
        }
    }
}

private class PhoneNavigation(private val nav: MasudNavigator?) : DemoNavigation {
    override fun open(route: String, from: String?) {
        nav?.push(route, from)
    }

    override fun back() {
        nav?.pop()
    }
}

@Composable
internal fun rememberPhoneNavigation(): DemoNavigation {
    val nav = MasudNavigator.current
    return remember(nav) { PhoneNavigation(nav) }
}

@Composable
private fun HomeScreen(
    controller: ThemeController,
    homeTabs: MasudTabScaffoldState,
    listMode: Boolean,
    changeView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = persistentListOf(
        DemoIcons.GRID.tab(tr("组件")),
        DemoIcons.EFFECTS.tab(tr("效果")),
        DemoIcons.NAVIGATION.tab(tr("导航")),
        DemoIcons.PALETTE.tab(tr("主题")),
    )
    MasudTabScaffold(
        items = tabs,
        state = homeTabs,
        collapseOnScroll = false,
        modifier = modifier,
        behavior = MasudTabBarDefaults.iconOnlyBehavior(selectedLabelOnly = true),
    ) { page ->
        val cascade = rememberEnteringCascadeSession(active = homeTabs.selectedIndex == page)
        CompositionLocalProvider(LocalCatalogCascade provides cascade) {
            when (page) {
                0 -> CatalogGrid(tr("组件"), ComponentEntries, listMode, changeView)
                1 -> CatalogGrid(tr("效果"), EffectEntries, listMode, changeView)
                2 -> CatalogGrid(tr("导航"), NavigationEntries, listMode, changeView)
                else -> ThemeTab(controller)
            }
        }
    }
}
