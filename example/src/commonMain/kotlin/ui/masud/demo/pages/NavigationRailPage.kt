// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudChip
import ui.masud.basic.MasudChipGroup
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudTabBarDefaults
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoPhotoSet
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.common.tab
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.list.MasudListRow
import ui.masud.navigation.MasudNavigationRail
import ui.masud.navigation.MasudNavigationRailDefaults
import ui.masud.navigation.MasudNavigationRailIndicator
import ui.masud.navigation.MasudNavigationRailItem
import ui.masud.navigation.MasudNavigationRailPreset
import ui.masud.navigation.MasudNavigationRailStyle
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

private enum class RailDemoLabels { All, SelectedOnly, IconOnly }

private fun MasudNavigationRailPreset.toDemoLabels(): RailDemoLabels = when {
    !behavior.showLabels && !behavior.selectedLabelOnly -> RailDemoLabels.IconOnly
    behavior.selectedLabelOnly -> RailDemoLabels.SelectedOnly
    else -> RailDemoLabels.All
}

private val RailPresetOptions
    get() = listOf(
        tr("胶囊", "Pill", "Cápsula") to MasudNavigationRailDefaults.PillPreset,
        tr("方块", "Solid tile", "Bloque sólido") to MasudNavigationRailDefaults.TilePreset,
        tr("悬浮", "Floating", "Flotante") to MasudNavigationRailDefaults.FloatingPreset,
        tr("纯图标", "Icon only", "Solo iconos") to MasudNavigationRailDefaults.IconOnlyPreset,
        tr("无底块", "Accent text", "Solo acento") to MasudNavigationRailDefaults.AccentOnlyPreset,
    )

private val RailStyleOptions
    get() = listOf(
        tr("贴边", "Docked", "Acoplada") to MasudNavigationRailStyle.Docked,
        tr("悬浮", "Floating", "Flotante") to MasudNavigationRailStyle.Floating,
    )

private val RailIndicatorOptions
    get() = listOf(
        tr("方块", "Tile", "Bloque") to MasudNavigationRailIndicator.Tile,
        tr("胶囊", "Pill", "Cápsula") to MasudNavigationRailIndicator.Pill,
    )

private val RailLabelOptions
    get() = listOf(
        tr("全部", "All", "Todas") to RailDemoLabels.All,
        tr("仅选中", "Selected", "Activa") to RailDemoLabels.SelectedOnly,
        tr("仅图标", "Icons", "Iconos") to RailDemoLabels.IconOnly,
    )

@Composable
fun NavigationRailPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val defaultPreset = MasudNavigationRailDefaults.DefaultPreset
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var style by rememberSaveable { mutableStateOf(defaultPreset.style) }
    var indicator by rememberSaveable { mutableStateOf(defaultPreset.indicator) }
    var labelMode by rememberSaveable { mutableStateOf(defaultPreset.toDemoLabels()) }
    var solidSelected by rememberSaveable { mutableStateOf(defaultPreset.solidSelected) }
    var showDividers by rememberSaveable { mutableStateOf(false) }
    var showFooter by rememberSaveable { mutableStateOf(false) }

    val items = persistentListOf(
        DemoIcons.HOME.tab(tr("主页", "Home", "Inicio")),
        DemoIcons.NAVBAR.tab(tr("发现", "Discover", "Explorar")),
        DemoIcons.FOLDER.tab(tr("资料库", "Library", "Biblioteca")),
        DemoIcons.HEART.tab(tr("收藏", "Favorites", "Favoritos")),
    )
    val settingsItem = DemoIcons.SLIDER.tab(tr("设置"))
    val sel = selected.coerceIn(0, items.lastIndex)

    val railBehavior = when (labelMode) {
        RailDemoLabels.All -> MasudNavigationRailDefaults.behavior(showLabels = true, selectedLabelOnly = false)
        RailDemoLabels.SelectedOnly -> MasudNavigationRailDefaults.behavior(showLabels = true, selectedLabelOnly = true)
        RailDemoLabels.IconOnly -> MasudTabBarDefaults.iconOnlyBehavior()
    }
    val railColors = MasudNavigationRailDefaults.colors(
        container = MasudDefaults.groupedContainer(),
        solidSelected = solidSelected,
        style = style,
    )
    val stageShape = MasudTheme.shapes.extraLarge

    fun applyPreset(preset: MasudNavigationRailPreset) {
        style = preset.style
        indicator = preset.indicator
        solidSelected = preset.solidSelected
        labelMode = preset.toDemoLabels()
    }

    fun matchesPreset(preset: MasudNavigationRailPreset): Boolean = style == preset.style &&
        indicator == preset.indicator &&
        solidSelected == preset.solidSelected &&
        labelMode == preset.toDemoLabels()

    DemoPanelsPage(entry, modifier) {
        panel {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(384.dp)
                        .clip(stageShape)
                        .background(MasudDefaults.groupedContainer()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MasudNavigationRail(
                        items = items,
                        selectedIndex = sel,
                        onSelect = { selected = it },
                        modifier = Modifier.fillMaxHeight(),
                        behavior = railBehavior,
                        style = style,
                        indicator = indicator,
                        solidSelected = solidSelected,
                        colors = railColors,
                        dividersAfter = if (showDividers) setOf(1) else emptySet(),
                        footer = if (showFooter) {
                            {
                                MasudNavigationRailItem(
                                    item = settingsItem,
                                    onClick = {},
                                    behavior = railBehavior,
                                    indicator = indicator,
                                    solidSelected = solidSelected,
                                    colors = railColors,
                                )
                            }
                        } else {
                            null
                        },
                    )
                    RailStageContent(sel, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        panel {
            DemoSection(tr("预设", "Presets", "Preajustes")) {
                MasudChipGroup(
                    wrap = true,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    for ((presetLabel, preset) in RailPresetOptions) {
                        MasudChip(
                            label = presetLabel,
                            selected = matchesPreset(preset),
                            onClick = { applyPreset(preset) },
                        )
                    }
                }
            }
            DemoSettingsSection(tr("外观", "Appearance", "Apariencia")) {
                Toggles(tr("容器", "Container", "Contenedor"), RailStyleOptions, style) { style = it }
                Toggles(tr("选中块", "Indicator", "Indicador"), RailIndicatorOptions, indicator) { indicator = it }
                Toggles(tr("文字", "Labels", "Etiquetas"), RailLabelOptions, labelMode) { labelMode = it }
                MasudListRow(
                    title = tr("选中实心", "Solid selection", "Selección sólida"),
                    trailing = { MasudSwitch(solidSelected, { solidSelected = it }) },
                )
                MasudListRow(
                    title = tr("分组分隔线", "Group divider", "Divisor de grupo"),
                    trailing = { MasudSwitch(showDividers, { showDividers = it }) },
                )
                MasudListRow(
                    title = tr("底部固定项", "Pinned footer", "Pie fijo"),
                    trailing = { MasudSwitch(showFooter, { showFooter = it }) },
                )
            }
        }
    }
}

private val RailPhotos = DemoPhotoSet

/** 每个目的地一组照片，切换时整组柔焦替换 */
@Composable
private fun RailStageContent(index: Int, modifier: Modifier = Modifier) {
    val loaded = rememberDemoPhotos(RailPhotos)
    MasudBlurCrossfade(index, modifier.padding(top = 12.dp, end = 12.dp, bottom = 12.dp)) { page ->
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(2) { column ->
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(2) { row ->
                        DemoPhotoImage(
                            RailPhotos[(page * 4 + column * 2 + row) % RailPhotos.size],
                            loaded,
                            Modifier
                                .fillMaxWidth()
                                // 两列错开高度，不排成四个等大的格子
                                .weight(if ((column + row) % 2 == 0) 1.4f else 1f)
                                .clip(MasudTheme.shapes.large),
                        )
                    }
                }
            }
        }
    }
}
