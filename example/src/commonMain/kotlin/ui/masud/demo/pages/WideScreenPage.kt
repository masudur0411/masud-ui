// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudTabRow
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.rememberReflowPlacement
import ui.masud.demo.common.tab
import ui.masud.demo.tablet.LocalTabletSidebarController
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.navigation.MasudListDetailScaffold
import ui.masud.navigation.MasudNavigationRail
import ui.masud.navigation.MasudNavigationRailDefaults
import ui.masud.theme.LocalMasudContentMaxWidth
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.MasudWidthClass

@Composable
fun WideScreenPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var limit by rememberSaveable { mutableIntStateOf(2) }
    val widths = listOf(320.dp, 480.dp, MasudDefaults.ContentMaxWidth)
    val maxBodyWidth = widths[limit]
    val tabs = persistentListOf(
        DemoIcons.DESKTOP.tab(tr("窗口", "Window", "Ventana")),
        DemoIcons.NOTE.tab(tr("正文", "Content", "Contenido")),
        DemoIcons.NAVIGATION_RAIL.tab(tr("导航")),
    )
    // 这里的页面以左边缘对齐。宿主已经移动了版心，补齐从版心到左边缘的另一半位移。
    val sidebar = LocalTabletSidebarController.current
    val page = if (sidebar != null && sidebar.isLandscape) {
        modifier.graphicsLayer { translationX = sidebar.sidebarSlideOffsetPx() * 0.5f }
    } else {
        modifier
    }
    CompositionLocalProvider(LocalMasudContentMaxWidth provides Dp.Infinity) {
        DemoPage(entry, page) {
            demoItem {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // A docked sidebar can leave less space than the window suggests.
                    val paneWidth = maxWidth
                    val split = MasudDefaults.widthClass(paneWidth) == MasudWidthClass.Expanded
                    val motion = rememberReflowPlacement()
                    MasudListDetailScaffold(
                        showDetail = true,
                        listWidth = MasudNavigationRailDefaults.Width,
                        listPane = {
                            MasudNavigationRail(
                                tabs,
                                selected,
                                { selected = it },
                                Modifier.height(256.dp),
                            )
                        },
                    ) {
                        val window = MasudDefaults.availableWidth()
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val body = minOf(maxWidth, maxBodyWidth)
                            val value = when (selected) {
                                0 -> window.label()
                                1 -> body.label()
                                else -> if (split) tr("双栏", "Two panes", "Dos paneles") else tr("单栏", "One pane", "Un panel")
                            }
                            val caption = when (selected) {
                                0 -> when (MasudDefaults.widthClass(window)) {
                                    MasudWidthClass.Compact -> tr("紧凑", "Compact", "Compacta")
                                    MasudWidthClass.Medium -> tr("中等", "Medium", "Mediana")
                                    MasudWidthClass.Expanded -> tr("展开", "Expanded", "Ampliada")
                                }

                                1 -> tr("正文宽度", "Content width", "Ancho del contenido")

                                else -> if (split) tr("常驻侧栏") else tr("页内标签")
                            }
                            Layout(
                                modifier = Modifier.fillMaxWidth(),
                                content = {
                                    if (!split) {
                                        MasudTabRow(tabs.map { it.label }.toImmutableList(), selected, { selected = it })
                                    }
                                    Column(
                                        Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        MasudBlurText(value, style = MasudTheme.textStyles.headlineLarge)
                                        MasudBlurText(caption, color = MasudTheme.colorScheme.onSurfaceVariant)
                                        if (selected == 2 && paneWidth < window) {
                                            val width = paneWidth.label()
                                            Text(
                                                tr("可用宽度 $width", "Available width $width", "Ancho disponible $width"),
                                                style = MasudTheme.textStyles.subhead,
                                                color = MasudTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(tr("正文宽度上限", "Content width limit", "Ancho máximo"), style = MasudTheme.textStyles.subhead)
                                        MasudSegmentedControl(
                                            selectedIndex = limit,
                                            onSelect = { limit = it },
                                            items = widths.map { it.label() }.toImmutableList(),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                },
                            ) { children, constraints ->
                                val width = minOf(constraints.maxWidth, body.roundToPx())
                                val left = (constraints.maxWidth - width) / 2
                                val cell = constraints.copy(minWidth = width, maxWidth = width, minHeight = 0)
                                val row = if (split) null else children.first().measure(cell)
                                val content = children.last().measure(cell)
                                val top = if (row == null) 0 else row.height + 12.dp.roundToPx()
                                layout(constraints.maxWidth, top + content.height) {
                                    if (row != null) motion.place(this, row, 1, left, 0)
                                    motion.place(this, content, 0, left, top)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Dp.label(): String = "${value.roundToInt()} dp"
