// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.MasudDialogTextField
import ui.masud.basic.MasudPageMenuHost
import ui.masud.basic.MasudSwitch
import ui.masud.basic.Text
import ui.masud.demo.DemoAppearance
import ui.masud.demo.DemoColors
import ui.masud.demo.DemoLanguage
import ui.masud.demo.DemoLayout
import ui.masud.demo.DemoLocale
import ui.masud.demo.DemoNavigationButtons
import ui.masud.demo.DemoShade
import ui.masud.demo.LocalDemoAppearance
import ui.masud.demo.SmallestWidthRange
import ui.masud.demo.TopBarStyleRow
import ui.masud.demo.about.AboutButton
import ui.masud.demo.catalog.CatalogSearchButton
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.colorSchemeMode
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.demoReadableWidth
import ui.masud.demo.demoStatusBarTop
import ui.masud.demo.detectedLayout
import ui.masud.demo.fadesColorChanges
import ui.masud.demo.isDark
import ui.masud.demo.rememberDemoNavigation
import ui.masud.demo.rememberLanguageSelection
import ui.masud.demo.shade
import ui.masud.demo.supportsForceGlsl
import ui.masud.demo.supportsLegacyLiquidGlass
import ui.masud.demo.supportsTabletPreview
import ui.masud.demo.supportsWallpaperColors
import ui.masud.demo.systemSmallestWidth
import ui.masud.demo.tablet.LocalTabletSidebarController
import ui.masud.demo.tr
import ui.masud.demo.usesWallpaper
import ui.masud.effect.content.MasudRoomAxis
import ui.masud.effect.content.MasudRoomVisibility
import ui.masud.effect.content.MasudThemeRevealState
import ui.masud.effect.content.crossfadeOrChange
import ui.masud.effect.content.revealIfShadeChanges
import ui.masud.effect.glass.LocalMasudBackdrop
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.rememberMasudBarBackdrop
import ui.masud.effect.mask.masudScrollEdgeBlur
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListPickerRow
import ui.masud.list.MasudListRow
import ui.masud.navigation.MasudNavigationPlacement
import ui.masud.navigation.MasudScrollEdgeDefaults
import ui.masud.navigation.MasudTabReselectHandler
import ui.masud.navigation.MasudTabScaffoldDefaults
import ui.masud.navigation.MasudTitleBar
import ui.masud.navigation.MasudTitleBarDefaults
import ui.masud.picker.MasudSeedPalette
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudGraphics
import ui.masud.theme.MasudTheme
import ui.masud.theme.PaletteStyle
import ui.masud.theme.ThemeController
import ui.masud.theme.isDark

private val ColorSourceOptions
    get() = listOf(
        tr("主题色", "Theme color", "Color del tema") to DemoColors.Theme,
        "iOS" to DemoColors.Ios,
        "Nothing" to DemoColors.Nothing,
    )
private val ListOptions get() = listOf(tr("整张", "Grouped", "Agrupada") to false, tr("分开", "Separate", "Separada") to true)
private val ControlOptions = listOf("Masud" to false, "Material 3" to true)
private val LanguageOptions = DemoLocale.entries.map { it.nativeName to it }
private val GlassOpticsOptions get() = listOf(tr("折射") to false, tr("毛玻璃") to true)
private val ShadeOptions get() = listOf(tr("跟随系统") to DemoShade.System, tr("浅") to DemoShade.Light, tr("深") to DemoShade.Dark)
private val PaletteStyleOptions
    get() = listOf(
        tr("Tonal") to PaletteStyle.TonalSpot,
        tr("Expressive") to PaletteStyle.Expressive,
        tr("Vibrant") to PaletteStyle.Vibrant,
        tr("Neutral") to PaletteStyle.Neutral,
    )

/** 主题页的分组。 */
internal enum class ThemeSection(val originalTitle: String) {
    Language("语言"),
    Appearance("整套外观"),
    Mix("自由搭配"),
    Materials("材质"),
    Colors("配色"),
    Display("显示模式"),
    Seed("主题色"),
    Palette("主题色板"),
    Surfaces("表面层级"),
    Onboarding("引导"),
    ;

    val title: String get() = tr(originalTitle)

    companion object {
        fun visible(hasAppearance: Boolean, colors: DemoColors?) = entries.filter {
            when (it) {
                Appearance, Mix, Materials, Display, Onboarding -> hasAppearance

                // iOS 和 Nothing 配色用自己的固定色板，不接受主题色
                Seed -> colors == null || colors == DemoColors.Theme

                else -> true
            }
        }.toImmutableList()
    }
}

@Composable
private fun DisplayModes(settings: DemoAppearance) {
    val selected = settings.layoutOverride
    val current = selected ?: detectedLayout(settings.widthOverride ?: systemSmallestWidth())
    val automatic = selected == null
    fun auto(enabled: Boolean) {
        settings.selectLayout(if (enabled) null else current)
    }
    DemoSettingsSection(ThemeSection.Display.title) {
        MasudListRow(
            tr("预测性返回"),
            subtitle = tr("返回手势跟手预览上一页"),
            trailing = { MasudSwitch(settings.predictiveBack, { settings.predictiveBack = it }) },
        )
        if (current == DemoLayout.Tablet) NavigationRow(settings)
        if (!supportsTabletPreview) {
            if (current == DemoLayout.Phone) {
                MasudListRow(tr("导航", "Navigation", "Navegación"), value = tr("底栏", "Bottom bar", "Barra inferior"))
            }
            return@DemoSettingsSection
        }
        MasudListRow(
            tr("自动识别", "Auto-detect", "Detectar automáticamente"),
            onClick = { auto(!automatic) },
            trailing = { MasudSwitch(automatic, ::auto) },
        )
        SmallestWidthRow(settings)
        DemoLayout.entries.forEach { mode ->
            MasudListRow(
                mode.title,
                checked = current == mode,
                onClick = { settings.selectLayout(mode) },
            )
        }
    }
}

private val NavigationOptions = listOf(null, MasudNavigationPlacement.Rail, MasudNavigationPlacement.Sidebar)

@Composable
private fun NavigationRow(settings: DemoAppearance) {
    MasudListPickerRow(
        tr("导航", "Navigation", "Navegación"),
        listOf(
            tr("自动", "Automatic", "Automática"),
            tr("窄侧栏", "Rail", "Barra estrecha"),
            tr("宽侧栏", "Sidebar", "Barra ancha"),
        ).toImmutableList(),
        NavigationOptions.indexOf(settings.navigationPlacement).coerceAtLeast(0),
        { settings.selectNavigation(NavigationOptions[it]) },
    )
}

@Composable
private fun SmallestWidthRow(settings: DemoAppearance) {
    val width = settings.widthOverride
    val title = tr("最小宽度", "Smallest width", "Ancho mínimo")
    val follow = tr("跟随系统", "System", "Sistema")
    val current = systemSmallestWidth()
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    MasudListRow(
        title,
        value = if (width == null) "$follow ($current dp)" else "$width dp",
        onClick = {
            draft = (width ?: current).toString()
            editing = true
        },
    )
    val parsed = draft.toIntOrNull()?.takeIf { it in SmallestWidthRange }
    val range = "${SmallestWidthRange.first}–${SmallestWidthRange.last} dp"
    MasudDialog(
        visible = editing,
        onDismissRequest = { editing = false },
        title = title,
        message = tr(
            "仅对 Masud 生效。数值越大，界面越小。范围 $range。",
            "Only affects Masud. Higher values make the UI smaller. Range $range.",
            "Solo afecta a Masud. Un valor mayor reduce la interfaz. Rango $range.",
        ),
        actions = persistentListOf(
            MasudDialogAction(tr("取消"), MasudDialogActionRole.Cancel),
            MasudDialogAction(follow) { settings.selectWidth(null) },
            MasudDialogAction(tr("应用", "Apply", "Aplicar"), MasudDialogActionRole.Primary, enabled = parsed != null) {
                if (parsed != null) settings.selectWidth(parsed)
            },
        ),
    ) {
        MasudDialogTextField(
            draft,
            { value -> if (value.length <= 4 && value.all { it in '0'..'9' }) draft = value },
            placeholder = range,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        )
    }
}

@Composable
internal fun ThemeTab(controller: ThemeController, scroll: LazyListState? = null, initialSection: ThemeSection? = null) {
    val selectLanguage = rememberLanguageSelection()
    val appearance = LocalDemoAppearance.current
    val reveal = appearance?.reveal
    val systemDark = isSystemInDarkTheme()
    val nowDark = MasudTheme.colorScheme.isDark
    val hasAppearance = appearance != null
    val colorSource = appearance?.colors
    val sections = remember(hasAppearance, colorSource) { ThemeSection.visible(hasAppearance, colorSource) }
    val startSection = initialSection ?: ThemeSection.Display.takeIf { appearance?.layoutChanged == true }
    val startIndex = startSection?.let { sections.indexOf(it).coerceAtLeast(0) } ?: 0
    val list = scroll ?: rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val top = demoStatusBarTop()
    val tablet = LocalTabletSidebarController.current
    MasudTabReselectHandler { list.animateScrollToItem(0) }
    val barBackdrop = rememberMasudBarBackdrop()
    MasudPageMenuHost(Modifier.fillMaxSize().background(MasudDefaults.groupedBackground())) {
        val edgeProgress = MasudScrollEdgeDefaults.progress(list)
        // 顶栏模糊铺满整宽，只有列表限宽
        Box(
            Modifier
                .fillMaxSize()
                .masudBackdropSource(barBackdrop)
                .masudScrollEdgeBlur(top + MasudTitleBarDefaults.Height, edgeProgress),
        ) {
            LazyColumn(
                Modifier.fillMaxSize().demoReadableWidth(),
                state = list,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = top + MasudTitleBarDefaults.Height + 12.dp,
                    bottom = MasudTabScaffoldDefaults.contentBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(MasudListDefaults.SectionSpacing),
                flingBehavior = MasudScrollDefaults.flingBehavior(),
            ) {
                items(sections, key = { it }, contentType = { it }) { section ->
                    Column(Modifier.fillMaxWidth().animateItem()) {
                        when (section) {
                            ThemeSection.Display -> appearance?.let { DisplayModes(it) }

                            ThemeSection.Language -> DemoSettingsSection(section.title) {
                                Toggles(tr("选择界面语言"), LanguageOptions, DemoLanguage.locale, stackWhenNarrow = true) { language ->
                                    if (language != DemoLanguage.locale) {
                                        selectLanguage(language)
                                    }
                                }
                            }

                            ThemeSection.Appearance -> appearance?.let { LookSection(it) }

                            ThemeSection.Mix -> appearance?.let { settings ->
                                CompositionLocalProvider(LocalMasudBackdrop provides barBackdrop) { MixSection(settings) }
                            }

                            ThemeSection.Materials -> appearance?.let { MaterialSection(it) }

                            ThemeSection.Colors -> DemoSettingsSection(section.title) {
                                Toggles(tr("模式"), ShadeOptions, controller.colorSchemeMode.shade) { shade ->
                                    reveal.revealIfShadeChanges(nowDark, shade.isDark(systemDark)) {
                                        controller.colorSchemeMode = colorSchemeMode(shade, controller.colorSchemeMode.usesWallpaper)
                                    }
                                }
                                if (colorSource == null || colorSource == DemoColors.Theme) {
                                    if (supportsWallpaperColors) {
                                        MasudListRow(
                                            tr("从壁纸取色", "Use wallpaper colors", "Usar colores del fondo"),
                                            trailing = {
                                                MasudSwitch(controller.colorSchemeMode.usesWallpaper, { on ->
                                                    reveal.recolor {
                                                        controller.colorSchemeMode = colorSchemeMode(controller.colorSchemeMode.shade, on)
                                                    }
                                                })
                                            },
                                        )
                                    }
                                    Toggles(tr("取色算法"), PaletteStyleOptions, controller.paletteStyle) {
                                        reveal.recolor { controller.paletteStyle = it }
                                    }
                                    MasudListRow(
                                        tr("带色表面", "Tinted surfaces", "Superficies teñidas"),
                                        subtitle = tr(
                                            "浅色模式下，列表和卡片用主题色调代替白色",
                                            "Tint lists and cards instead of white in light mode",
                                            "Teñir listas y tarjetas en lugar de blanco en modo claro",
                                        ),
                                        trailing = {
                                            MasudSwitch(controller.tonalSurfaces, { on ->
                                                reveal.crossfadeOrChange { controller.tonalSurfaces = on }
                                            })
                                        },
                                    )
                                }
                                MasudListRow(
                                    tr("纯黑背景", "Pure black background", "Fondo negro puro"),
                                    subtitle = tr(
                                        "深色模式下将页面背景设为纯黑",
                                        "Use pure black page backgrounds in dark mode",
                                        "Usar fondos de página en negro puro en modo oscuro",
                                    ),
                                    trailing = {
                                        if (appearance != null) {
                                            MasudSwitch(appearance.pureBlackDark, { appearance.setPureBlackDark(it) })
                                        } else {
                                            MasudSwitch(controller.pureBlackDark, { controller.pureBlackDark = it })
                                        }
                                    },
                                )
                            }

                            ThemeSection.Seed -> DemoSection(
                                section.title,
                                footer = if (supportsWallpaperColors) {
                                    tr(
                                        "选择颜色后会关闭壁纸取色。",
                                        "Picking a color turns off wallpaper colors.",
                                        "Al elegir un color se desactivan los del fondo.",
                                    )
                                } else {
                                    null
                                },
                            ) {
                                MasudSeedPalette(
                                    selected = if (controller.colorSchemeMode.usesWallpaper) null else controller.keyColor,
                                    onSelect = { seed ->
                                        reveal.recolor {
                                            controller.keyColor = seed
                                            controller.colorSchemeMode =
                                                colorSchemeMode(controller.colorSchemeMode.shade, wallpaper = false)
                                        }
                                    },
                                    style = controller.paletteStyle,
                                )
                            }

                            ThemeSection.Palette -> ThemeColorPalette(section.title)

                            ThemeSection.Surfaces -> ThemeSurfaceLevels(section.title)

                            ThemeSection.Onboarding -> appearance?.let { settings ->
                                DemoSettingsSection(section.title) {
                                    val replayOnboarding = { settings.onboarding = true }
                                    MasudListRow(
                                        tr("重新打开引导"),
                                        modifier = Modifier.catalogTarget(onActivate = replayOnboarding),
                                        chevron = true,
                                        onClick = replayOnboarding,
                                    )
                                    MasudListRow(
                                        tr("下次启动演示软件后重新播放引导"),
                                        trailing = { MasudSwitch(!settings.onboarded, { on -> settings.onboarded = !on }) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        MasudTitleBar(
            tr("主题"),
            navigationIcon = {
                if (initialSection != null) {
                    DemoNavigationButtons()
                } else if (tablet == null) {
                    CatalogSearchButton()
                }
            },
            actions = { AboutButton() },
            backgroundProgress = edgeProgress,
            backdrop = barBackdrop,
        )
    }
}

/** 选整套外观。 */
@Composable
private fun LookSection(settings: DemoAppearance) {
    DemoSection(ThemeSection.Appearance.title) {
        LookPicker(settings, onSelect = { choice -> settings.reveal.crossfadeOrChange { settings.select(choice) } })
    }
}

/** 在整套外观的基础上逐项修改，各项互不影响。改过以后，下方出现恢复原样的按钮。 */
@Composable
private fun MixSection(settings: DemoAppearance) {
    val reveal = settings.reveal
    DemoSettingsSection(
        ThemeSection.Mix.title,
        footer = tr(
            "专门演示某种控件的页面不受影响。",
            "Pages that demo a control keep its own style.",
            "Las páginas de demostración conservan su propio estilo.",
        ),
    ) {
        Toggles(tr("配色"), ColorSourceOptions, settings.colors) { reveal.crossfadeOrChange { settings.colors = it } }
        Toggles(tr("列表"), ListOptions, settings.segmentedLists) { reveal.crossfadeOrChange { settings.segmentedLists = it } }
        Toggles(tr("控件", "Controls", "Controles"), ControlOptions, settings.materialControls) {
            reveal.crossfadeOrChange { settings.materialControls = it }
        }
        MasudListRow(
            GlassLabel,
            trailing = { MasudSwitch(settings.glass, { on -> reveal.crossfadeOrChange { settings.glass = on } }) },
        )
        TopBarStyleRow(settings.topBarStyle) { style -> reveal.crossfadeOrChange { settings.topBarStyle = style } }
        MasudListRow(
            tr("衬线体标题"),
            trailing = { MasudSwitch(settings.serif, { on -> reveal.crossfadeOrChange { settings.serif = on } }) },
        )
    }
    MasudRoomVisibility(settings.customized, axis = MasudRoomAxis.Vertical) {
        val name = settings.preset.label
        MasudButton(
            onClick = { settings.reveal.crossfadeOrChange { settings.select(settings.preset) } },
            modifier = Modifier.padding(top = 12.dp),
            style = MasudButtonStyle.Tonal,
        ) {
            Text(tr("恢复「$name」原样", "Reset to $name", "Restablecer $name"))
        }
    }
}

@Composable
private fun MaterialSection(settings: DemoAppearance) {
    val nav = rememberDemoNavigation()
    DemoSettingsSection(ThemeSection.Materials.title) {
        if (supportsLegacyLiquidGlass) {
            MasudListRow(
                tr("低版本完整液态玻璃", "Full liquid glass on older Android", "Vidrio líquido completo en Android anterior"),
                trailing = {
                    MasudSwitch(MasudGraphics.legacyFullLiquidGlass, { MasudGraphics.legacyFullLiquidGlass = it })
                },
            )
        }
        if (supportsForceGlsl) {
            MasudListRow(
                tr("强制使用 GLSL", "Force GLSL", "Forzar GLSL"),
                trailing = { MasudSwitch(MasudGraphics.forceGlsl, { MasudGraphics.forceGlsl = it }) },
            )
        }
        if (settings.glass) {
            Toggles(tr("玻璃光学"), GlassOpticsOptions, settings.frosted) { settings.frosted = it }
        }
        val openGlassPreset: () -> Unit = { nav.open(GlassPresetRoute) }
        MasudListRow(
            tr("玻璃样式"),
            modifier = Modifier.catalogTarget(onActivate = openGlassPreset),
            chevron = true,
            onClick = openGlassPreset,
        )
    }
}

/** 只换颜色时，颜色逐帧渐变。网页在手机上逐帧重画整页太慢，改为换好后整体淡入。 */
private fun MasudThemeRevealState?.recolor(change: () -> Unit) {
    if (fadesColorChanges) crossfadeOrChange(change) else change()
}
