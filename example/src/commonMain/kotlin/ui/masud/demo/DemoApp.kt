// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.toImmutableList
import ui.masud.demo.about.AboutPage
import ui.masud.demo.catalog.CatalogGroup
import ui.masud.demo.catalog.CatalogSearchPage
import ui.masud.demo.catalog.CatalogSearchRoute
import ui.masud.demo.catalog.catalog
import ui.masud.demo.catalog.catalogSearchTitle
import ui.masud.demo.common.DemoReflowSpring
import ui.masud.demo.pages.HapticPreview
import ui.masud.demo.pages.HapticPreviewRoute
import ui.masud.demo.pages.NestedStackPage
import ui.masud.demo.pages.NestedStackRoute
import ui.masud.demo.pages.NestedStackTitle
import ui.masud.demo.pages.PageTransitionDetailPage
import ui.masud.demo.pages.PageTransitionsRoutePrefix
import ui.masud.demo.pages.PushStepPage
import ui.masud.demo.pages.SharedBarRoutePage
import ui.masud.demo.pages.StretchyHeaderDemoPage
import ui.masud.demo.pages.StretchyHeaderRoute
import ui.masud.demo.pages.StretchyHeaderTitle
import ui.masud.demo.pages.blurfx.BlurFxPage
import ui.masud.demo.pages.pageTransitionRouteTitle
import ui.masud.demo.pages.sharedBarRouteTitle
import ui.masud.demo.tablet.TabletDemoApp
import ui.masud.demo.theme.GlassPresetPage
import ui.masud.demo.theme.GlassPresetRoute
import ui.masud.demo.theme.ThemeSection
import ui.masud.demo.theme.ThemeTab
import ui.masud.effect.overscroll.ProvideMasudOverscroll
import ui.masud.theme.LocalMasudReflowSpec
import ui.masud.theme.ThemeController

/** 演示 app。路由：目录条目的 id；侧推演示是 "push/页码"，共享顶栏演示是 "bar/序号" 或 "bar/folder/深度"。 */
@Composable
fun DemoApp(
    controller: ThemeController,
    modifier: Modifier = Modifier,
    initialRoute: String = "home",
    initialBlurSection: Int = -1,
    shortcutsEnabled: Boolean = true,
) {
    val prefs = rememberDemoSettings("demo_catalog")
    var listMode by remember(prefs) { mutableStateOf(prefs.getBoolean("list_view", false)) }
    val changeView: (Boolean) -> Unit = remember(prefs) {
        { list ->
            listMode = list
            prefs.edit().putBoolean("list_view", list).apply()
        }
    }
    val appearance = LocalDemoAppearance.current
    val layout = appearance?.layoutOverride ?: detectedLayout(appearance?.widthOverride ?: systemSmallestWidth())
    // 只在换布局时取一次，页内跳转不影响已经建好的导航
    val route = remember(layout) { appearance?.lastRoute ?: initialRoute }
    CompositionLocalProvider(LocalMasudReflowSpec provides DemoReflowSpring) {
        ProvideMasudOverscroll {
            when (layout) {
                DemoLayout.Phone -> PhoneDemoApp(
                    controller,
                    route,
                    initialBlurSection,
                    listMode,
                    changeView,
                    modifier,
                    shortcutsEnabled,
                )

                DemoLayout.Tablet ->
                    TabletDemoApp(controller, route, initialBlurSection, listMode, changeView, modifier, shortcutsEnabled)
            }
        }
    }
}

/** 两端共用示例正文。如何打开、关闭及返回目录由各自的宿主决定。 */
@Composable
internal fun DemoDestination(
    route: String,
    controller: ThemeController,
    initialBlurSection: Int,
    onCatalogView: (Boolean) -> Unit,
    fallback: @Composable () -> Unit,
) {
    when {
        route == "about" -> AboutPage()

        route == HapticPreviewRoute -> HapticPreview()

        route == CatalogSearchRoute -> CatalogSearchPage(onCatalogView)

        route.startsWith("theme/") -> ThemeTab(controller, initialSection = themeSectionForRoute(route))

        route == GlassPresetRoute -> GlassPresetPage()

        route.startsWith("push/") -> PushStepPage(route.removePrefix("push/").toIntOrNull() ?: 1)

        route.startsWith(PageTransitionsRoutePrefix) -> PageTransitionDetailPage(route.removePrefix(PageTransitionsRoutePrefix))

        route.startsWith("bar/") -> SharedBarRoutePage(route.removePrefix("bar/"))

        route == StretchyHeaderRoute -> StretchyHeaderDemoPage()

        route == NestedStackRoute -> NestedStackPage()

        else -> {
            // 兼容旧版本保存的路由（一镜到底说明页已删），进侧推页。
            val id = if (route == "peer" || route.startsWith("app/")) "push" else route
            val entry = catalog.firstOrNull { it.id == id }
            when {
                entry == null -> fallback()
                route == "blur-fx" && initialBlurSection >= 0 -> BlurFxPage(entry, initialSection = initialBlurSection)
                else -> entry.page(entry)
            }
        }
    }
}

/** 路由在返回历史菜单里显示的标题 */
internal fun routeTitle(route: String): String = when {
    route == "home" -> tr("首页")
    route == catalogRoute(0) -> tr("组件")
    route == catalogRoute(1) -> tr("效果")
    route == catalogRoute(2) -> tr("导航")
    route == catalogRoute(3) -> tr("主题")
    route == "about" -> tr("关于")
    route == HapticPreviewRoute -> tr("触感反馈")
    route == CatalogSearchRoute -> catalogSearchTitle()
    route.startsWith("theme/") -> themeSectionForRoute(route).title
    route == GlassPresetRoute -> tr("玻璃样式")
    route == StretchyHeaderRoute -> StretchyHeaderTitle
    route == NestedStackRoute -> NestedStackTitle
    route == "peer" || route.startsWith("app/") -> catalog.firstOrNull { it.id == "push" }?.title ?: route
    route.startsWith("push/") -> route.removePrefix("push/").let { tr("第 $it 页", "Page $it", "Página $it") }
    route.startsWith(PageTransitionsRoutePrefix) -> pageTransitionRouteTitle(route.removePrefix(PageTransitionsRoutePrefix))
    route.startsWith("bar/") -> sharedBarRouteTitle(route.removePrefix("bar/"))
    else -> catalog.firstOrNull { it.id == route }?.title ?: route
}

private fun themeSectionForRoute(route: String): ThemeSection =
    ThemeSection.entries.firstOrNull { it.name == route.substringAfter('/') } ?: ThemeSection.Appearance

internal val ComponentEntries = catalog.filter { it.group == CatalogGroup.Components }.toImmutableList()
internal val EffectEntries = catalog.filter { it.group == CatalogGroup.Effects }.toImmutableList()
internal val NavigationEntries = catalog.filter { it.group == CatalogGroup.Navigation }.toImmutableList()
