// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudTabBar
import ui.masud.basic.MasudTabBarDefaults
import ui.masud.basic.MasudTabBarSearch
import ui.masud.basic.MasudTabItem
import ui.masud.basic.Text
import ui.masud.basic.rememberMasudTabBarScrollBehavior
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudRoomAxis
import ui.masud.effect.content.MasudRoomVisibility
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListRow
import ui.masud.shape.MasudCapsule
import ui.masud.theme.MasudTheme

/** 演示的四种布局 */
private enum class TabBarDemoLayout { Standard, IconOnly, Search, Accessory }

private val LayoutOptions get() = listOf(
    tr("标准") to TabBarDemoLayout.Standard,
    tr("仅图标") to TabBarDemoLayout.IconOnly,
    tr("搜索") to TabBarDemoLayout.Search,
    tr("附件条") to TabBarDemoLayout.Accessory,
)

private val allTabs get() = listOf(
    tr("首页") to DemoIcons.HOME,
    tr("搜索") to DemoIcons.SEARCH,
    tr("收藏") to DemoIcons.HEART,
    tr("通知") to DemoIcons.BELL,
    tr("我的") to DemoIcons.USER,
)

/** 标签栏 */
@Composable
fun TabBarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val count = 4
    val unread = 3
    val scrollBehavior = rememberMasudTabBarScrollBehavior()
    var collapsed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(scrollBehavior) {
        if (collapsed) scrollBehavior.collapse()
        snapshotFlow { scrollBehavior.collapsed }.collect { collapsed = it }
    }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var layout by rememberSaveable { mutableStateOf(TabBarDemoLayout.Standard) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var playing by rememberSaveable { mutableStateOf(false) }
    var selectedLabelOnly by rememberSaveable { mutableStateOf(false) }
    val items = remember {
        allTabs.take(count).map { (label, glyph) ->
            val badge = when (label) {
                tr("通知") -> "$unread"
                tr("我的") -> ""
                else -> null
            }
            MasudTabItem(label, selectedIcon = {
                Glyph(glyph, it, size = 22, filled = true)
            }, badge = badge) { Glyph(glyph, it, size = 22) }
        }.toImmutableList()
    }
    val sel = selected.coerceIn(0, count - 1)

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("预览", "Preview", "Vista previa"), padding = 0.dp, animateHeight = true) {
                MasudRoomVisibility(layout == TabBarDemoLayout.Search, axis = MasudRoomAxis.Vertical) {
                    MasudBlurText(
                        if (searching) {
                            tr(
                                "搜索：${query.ifEmpty {
                                    "…"
                                }}",
                                "Search: ${query.ifEmpty { "…" }}",
                                "Buscar: ${query.ifEmpty { "…" }}",
                            )
                        } else {
                            tr("点右边的放大镜开始搜索")
                        },
                        style = MasudTheme.textStyles.bodyMedium,
                        color = MasudTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            start = MasudListDefaults.TextRowPadding,
                            end = MasudListDefaults.TextRowPadding,
                            top = 16.dp,
                        ),
                    )
                }
                MasudTabBar(
                    selectedIndex = sel,
                    onSelect = { selected = it },
                    items = items,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    scrollBehavior = scrollBehavior,
                    behavior = if (layout == TabBarDemoLayout.IconOnly) {
                        MasudTabBarDefaults.iconOnlyBehavior(selectedLabelOnly = selectedLabelOnly)
                    } else {
                        MasudTabBarDefaults.behavior(selectedLabelOnly = selectedLabelOnly)
                    },
                    windowInsets = WindowInsets(0),
                    search = if (layout == TabBarDemoLayout.Search) {
                        MasudTabBarSearch(
                            active = searching,
                            onActiveChange = {
                                searching = it
                                if (!it) query = ""
                            },
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = tr("搜索歌曲、专辑"),
                        )
                    } else {
                        null
                    },
                    accessory = if (layout == TabBarDemoLayout.Accessory) {
                        { inline -> MiniPlayer(inline, playing) { playing = !playing } }
                    } else {
                        null
                    },
                )
            }
        }
        panel {
            DemoSettingsSection(null) {
                Toggles(tr("布局"), LayoutOptions, layout) {
                    layout = it
                    searching = false
                    query = ""
                }
                MasudListRow(tr("仅选中显示标签"), trailing = { MasudSwitch(selectedLabelOnly, { selectedLabelOnly = it }) })
                MasudListRow(
                    tr("收起标签栏"),
                    trailing = {
                        MasudSwitch(scrollBehavior.collapsed, { if (it) scrollBehavior.collapse() else scrollBehavior.expand() })
                    },
                )
            }
        }
    }
}

/** 附件条演示：迷你播放条 */
@Composable
private fun MiniPlayer(inline: Boolean, playing: Boolean, onToggle: () -> Unit) {
    val cs = MasudTheme.colorScheme
    Row(
        // 播放键（44dp）中心离右端 = 胶囊半高，和圆头同心：48dp 高留 2dp，64dp 高留 10dp
        Modifier.fillMaxSize().padding(start = if (inline) 18.dp else 8.dp, end = if (inline) 10.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!inline) {
            // 和胶囊圆头同心：圆角 24 − 8 = 16dp，32dp 方块正好是圆
            Box(Modifier.size(32.dp).background(cs.tertiary, MasudCapsule))
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(tr("夜航星"), style = MasudTheme.textStyles.labelLarge, color = cs.onSurface, maxLines = 1)
            if (!inline) Text(tr("不才"), style = MasudTheme.textStyles.labelSmall, color = cs.onSurfaceVariant, maxLines = 1)
        }
        Box(
            Modifier
                .size(44.dp)
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onToggle),
            contentAlignment = Alignment.Center,
        ) {
            MasudBlurCrossfade(playing) {
                MasudLucideIcon(if (it) "pause" else "play", style = MasudIconStyle.Filled, tint = cs.onSurface, size = 18.dp)
            }
        }
    }
}
