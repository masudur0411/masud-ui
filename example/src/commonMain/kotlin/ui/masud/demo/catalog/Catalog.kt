// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.catalog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import ui.masud.basic.LocalMasudControlStyle
import ui.masud.demo.SupportsWebPreview
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.pages.AvatarPage
import ui.masud.demo.pages.BrowserPage
import ui.masud.demo.pages.ButtonPage
import ui.masud.demo.pages.CalendarPage
import ui.masud.demo.pages.CardStackPage
import ui.masud.demo.pages.CarouselPage
import ui.masud.demo.pages.ChartPage
import ui.masud.demo.pages.ChipPage
import ui.masud.demo.pages.ColorMigrationPage
import ui.masud.demo.pages.ColorPickerPage
import ui.masud.demo.pages.ComposerBarPage
import ui.masud.demo.pages.ContentPage
import ui.masud.demo.pages.ContextMenuPage
import ui.masud.demo.pages.CornersPage
import ui.masud.demo.pages.CustomControlsPage
import ui.masud.demo.pages.DialogPage
import ui.masud.demo.pages.DropdownPage
import ui.masud.demo.pages.EditMenuPage
import ui.masud.demo.pages.EditableGridPage
import ui.masud.demo.pages.ElasticPage
import ui.masud.demo.pages.GlowPage
import ui.masud.demo.pages.GuideHostPage
import ui.masud.demo.pages.IconsPage
import ui.masud.demo.pages.IndexBarPage
import ui.masud.demo.pages.KeyboardDemoAvailable
import ui.masud.demo.pages.KeyboardPage
import ui.masud.demo.pages.ListEditPage
import ui.masud.demo.pages.ListPage
import ui.masud.demo.pages.LoadingPage
import ui.masud.demo.pages.LogViewPage
import ui.masud.demo.pages.MaskPage
import ui.masud.demo.pages.MetaballPage
import ui.masud.demo.pages.NavBarPage
import ui.masud.demo.pages.NavigationRailPage
import ui.masud.demo.pages.OverscrollPage
import ui.masud.demo.pages.PickerPage
import ui.masud.demo.pages.PopoverPage
import ui.masud.demo.pages.PrivacyCatalogIcon
import ui.masud.demo.pages.PrivacyPage
import ui.masud.demo.pages.PushPage
import ui.masud.demo.pages.RefreshPage
import ui.masud.demo.pages.ScrollEffectsPage
import ui.masud.demo.pages.SegmentedPage
import ui.masud.demo.pages.ShapesPage
import ui.masud.demo.pages.ShareSheetPage
import ui.masud.demo.pages.SharedBarPage
import ui.masud.demo.pages.SheetPage
import ui.masud.demo.pages.SidebarPage
import ui.masud.demo.pages.SliderPage
import ui.masud.demo.pages.StepperPage
import ui.masud.demo.pages.SwitchPage
import ui.masud.demo.pages.SymbolEffectPage
import ui.masud.demo.pages.TabBarPage
import ui.masud.demo.pages.TextInputPage
import ui.masud.demo.pages.ToastPage
import ui.masud.demo.pages.ToolbarPage
import ui.masud.demo.pages.WideScreenPage
import ui.masud.demo.pages.blurfx.BlurFxPage
import ui.masud.demo.pages.platformCatalogEntries
import ui.masud.demo.pages.vibrancy.VibrancyPage
import ui.masud.demo.supportsWallpaperColors

val catalog: List<CatalogEntry> = listOf(
    // —— 组件：控件 ——
    CatalogEntry(
        id = "custom-controls",
        title = "手写组件",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CUSTOM_CONTROLS,
        page = { CustomControlsPage(it) },
    ),
    CatalogEntry(
        id = "button",
        title = "按钮",
        group = CatalogGroup.Components,
        glyph = DemoIcons.BUTTON,
        page = { ButtonPage(it) },
    ),
    CatalogEntry(
        id = "chip",
        title = "选择芯片",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CHIP,
        page = { ChipPage(it) },
    ),
    CatalogEntry(
        id = "segmented",
        title = "分段与标签",
        group = CatalogGroup.Components,
        glyph = DemoIcons.SEGMENTED,
        page = { SegmentedPage(it) },
    ),
    CatalogEntry(
        id = "switch",
        title = "开关与选择",
        group = CatalogGroup.Components,
        glyph = DemoIcons.SWITCH,
        page = { MasudControlsOnly { SwitchPage(it) } },
    ),
    CatalogEntry(
        id = "slider",
        title = "滑块",
        group = CatalogGroup.Components,
        glyph = DemoIcons.SLIDER,
        page = { MasudControlsOnly { SliderPage(it) } },
    ),
    CatalogEntry(
        id = "stepper",
        title = "步进器与数量",
        group = CatalogGroup.Components,
        glyph = DemoIcons.STEPPER,
        page = { StepperPage(it) },
    ),
    CatalogEntry(
        id = "log-view",
        title = "日志",
        group = CatalogGroup.Components,
        glyph = DemoIcons.LOG_VIEW,
        page = { LogViewPage(it) },
    ),
    CatalogEntry(
        id = "textinput",
        title = "文字输入",
        group = CatalogGroup.Components,
        glyph = DemoIcons.TEXT_INPUT,
        page = { TextInputPage(it) },
    ),
    CatalogEntry(
        id = "composer-bar",
        title = "消息输入栏",
        group = CatalogGroup.Components,
        glyph = DemoIcons.COMPOSER_BAR,
        page = { ComposerBarPage(it) },
    ),
    CatalogEntry(
        id = "keyboard",
        title = "键盘",
        group = CatalogGroup.Components,
        glyph = DemoIcons.KEYBOARD,
        page = { KeyboardPage(it) },
    ),
    // —— 组件：菜单与浮层 ——
    CatalogEntry(
        id = "dropdown",
        title = "选择列表",
        group = CatalogGroup.Components,
        glyph = DemoIcons.DROPDOWN,
        page = { DropdownPage(it) },
    ),
    CatalogEntry(
        id = "contextmenu",
        title = "长按预览",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CONTEXT,
        page = { ContextMenuPage(it) },
    ),
    CatalogEntry(
        id = "edit-menu",
        title = "编辑菜单",
        group = CatalogGroup.Components,
        glyph = DemoIcons.EDIT_MENU,
        page = { EditMenuPage(it) },
    ),
    CatalogEntry(
        id = "popover",
        title = "弹出层",
        group = CatalogGroup.Components,
        glyph = DemoIcons.POPOVER,
        page = { PopoverPage(it) },
    ),
    CatalogEntry(
        id = "share-sheet",
        title = "分享面板",
        group = CatalogGroup.Components,
        glyph = DemoIcons.SHARE_SHEET,
        page = { ShareSheetPage(it) },
    ),
    CatalogEntry(
        id = "dialog",
        title = "对话框",
        group = CatalogGroup.Components,
        glyph = DemoIcons.DIALOG,
        page = { DialogPage(it) },
    ),
    CatalogEntry(
        id = "toast",
        title = "轻提示",
        group = CatalogGroup.Components,
        glyph = DemoIcons.TOAST,
        page = { ToastPage(it) },
    ),
    // —— 组件：列表 ——
    CatalogEntry(
        id = "list",
        title = "列表",
        group = CatalogGroup.Components,
        glyph = DemoIcons.LIST,
        page = { ListPage(it) },
    ),
    CatalogEntry(
        id = "list-edit",
        title = "列表编辑",
        group = CatalogGroup.Components,
        glyph = DemoIcons.LIST_EDIT,
        page = { ListEditPage(it) },
    ),
    CatalogEntry(
        id = "index-bar",
        title = "字母索引",
        group = CatalogGroup.Components,
        glyph = DemoIcons.INDEX_BAR,
        page = { IndexBarPage(it) },
    ),
    CatalogEntry(
        id = "refresh",
        title = "下拉刷新与空状态",
        group = CatalogGroup.Components,
        glyph = DemoIcons.REFRESH,
        page = { RefreshPage(it) },
    ),
    CatalogEntry(
        id = "toolbar",
        title = "工具栏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.TOOLBAR,
        page = { ToolbarPage(it) },
    ),
    CatalogEntry(
        id = "editable-grid",
        title = "可编辑网格",
        group = CatalogGroup.Components,
        glyph = DemoIcons.GRID,
        page = { EditableGridPage(it) },
    ),
    CatalogEntry(
        id = "loading",
        title = "加载与进度",
        group = CatalogGroup.Components,
        glyph = DemoIcons.LOADING,
        page = { LoadingPage(it) },
    ),
    // —— 组件：选择器 ——
    CatalogEntry(
        id = "picker",
        title = "滚筒选择器",
        group = CatalogGroup.Components,
        glyph = DemoIcons.PICKER,
        page = { PickerPage(it) },
    ),
    CatalogEntry(
        id = "calendar",
        title = "日历",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CALENDAR,
        page = { CalendarPage(it) },
    ),
    CatalogEntry(
        id = "color-migration",
        title = if (supportsWallpaperColors) "系统取色" else "配色",
        group = CatalogGroup.Components,
        glyph = DemoIcons.COLOR_MIGRATION,
        page = { ColorMigrationPage(it) },
    ),
    CatalogEntry(
        id = "color",
        title = "颜色选择",
        group = CatalogGroup.Components,
        glyph = DemoIcons.COLOR,
        page = { ColorPickerPage(it) },
    ),
    // —— 组件：展示 ——
    CatalogEntry(
        id = "carousel",
        title = "轮播",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CAROUSEL,
        page = { CarouselPage(it) },
    ),
    CatalogEntry(
        id = "card-stack",
        title = "堆叠卡片",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CARD_STACK,
        page = { CardStackPage(it) },
    ),
    CatalogEntry(
        id = "avatar",
        title = "头像与徽标",
        group = CatalogGroup.Components,
        glyph = DemoIcons.AVATAR,
        page = { AvatarPage(it) },
    ),
    CatalogEntry(
        id = "chart",
        title = "图表与仪表",
        group = CatalogGroup.Components,
        glyph = DemoIcons.CHART,
        page = { ChartPage(it) },
    ),
    CatalogEntry(
        id = "icons",
        title = "图标",
        group = CatalogGroup.Components,
        glyph = DemoIcons.ICONS,
        page = { IconsPage(it) },
    ),
    CatalogEntry(
        id = "shapes",
        title = "形状与变形",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.SHAPES,
        page = { ShapesPage(it) },
    ),
    // —— 导航 ——
    CatalogEntry(
        id = "navbar",
        title = "导航栏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.NAVBAR,
        page = { NavBarPage(it) },
    ),
    CatalogEntry(
        id = "sharedbar",
        title = "共享顶栏按钮",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.SHARED_BAR,
        page = { SharedBarPage(it) },
    ),
    CatalogEntry(
        id = "push",
        title = "侧推",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.PUSH,
        page = { PushPage(it) },
    ),
    CatalogEntry(
        id = "page-transitions",
        title = "页面切换",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.TRANSITION,
        page = { ui.masud.demo.pages.PageTransitionsPage(it) },
    ),
    CatalogEntry(
        id = "tabbar",
        title = "标签栏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.TABBAR,
        page = { TabBarPage(it) },
    ),
    CatalogEntry(
        id = "sheet",
        title = "底部面板",
        group = CatalogGroup.Components,
        glyph = DemoIcons.SHEET,
        page = { SheetPage(it) },
    ),
    CatalogEntry(
        id = "browser",
        title = if (SupportsWebPreview) "内置浏览器" else "浏览器",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.BROWSER,
        page = { BrowserPage(it) },
    ),
    CatalogEntry(
        id = "wide-screen",
        title = "横屏与宽屏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.WIDE_SCREEN,
        page = { WideScreenPage(it) },
    ),
    CatalogEntry(
        id = "navigation-rail",
        title = "常驻侧栏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.NAVIGATION_RAIL,
        page = { NavigationRailPage(it) },
    ),
    CatalogEntry(
        id = "guide-host",
        title = "分步引导",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.IMAGE,
        page = { GuideHostPage(it) },
    ),
    CatalogEntry(
        id = "sidebar",
        title = "侧边栏",
        group = CatalogGroup.Navigation,
        glyph = DemoIcons.SIDEBAR_ENTRY,
        page = { SidebarPage(it) },
    ),
    // —— 效果 ——
    CatalogEntry(
        id = "glow",
        title = "按压高光",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.GLOW,
        page = { GlowPage(it) },
    ),
    CatalogEntry(
        id = "elastic",
        title = "形变",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.ELASTIC,
        page = { ElasticPage(it) },
    ),
    CatalogEntry(
        id = "metaball",
        title = "融球连接",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.METABALL,
        page = { MetaballPage(it) },
    ),
    CatalogEntry(
        id = "content",
        title = "内容变换",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.CONTENT,
        page = { ContentPage(it) },
    ),
    CatalogEntry(
        id = "symbol-effect",
        title = "符号效果",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.SYMBOL_EFFECT,
        page = { SymbolEffectPage(it) },
    ),
    CatalogEntry(
        id = "overscroll",
        title = "越界回弹",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.BOUNCE,
        page = { OverscrollPage(it) },
    ),
    CatalogEntry(
        id = "scroll-effects",
        title = "滚动效果",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.SCROLL_EFFECTS,
        page = { ScrollEffectsPage(it) },
    ),
    CatalogEntry(
        id = "mask",
        title = "渐变遮罩",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.MASK,
        page = { MaskPage(it) },
    ),
    CatalogEntry(
        id = "corners",
        title = "连续圆角",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.CORNERS,
        page = { CornersPage(it) },
    ),
    CatalogEntry(
        id = "blur-fx",
        title = "模糊特效",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.BLUR_FX,
        page = { BlurFxPage(it) },
    ),
    CatalogEntry(
        id = "privacy",
        title = "隐私保护",
        group = CatalogGroup.Effects,
        glyph = PrivacyCatalogIcon,
        page = { PrivacyPage(it) },
    ),
    CatalogEntry(
        id = "vibrancy",
        title = "混合字",
        group = CatalogGroup.Effects,
        glyph = DemoIcons.VIBRANCY,
        page = { VibrancyPage(it) },
    ),
).filter { it.id != "keyboard" || KeyboardDemoAvailable } + platformCatalogEntries

/** 专门演示 Masud 开关、滑块和勾选框的页面，不跟随外观页的 Material 3 控件设置。 */
@Composable
private fun MasudControlsOnly(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalMasudControlStyle provides null, content = content)
}
