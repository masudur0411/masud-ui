// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudEmptyState
import ui.masud.basic.MasudRefreshIndicator
import ui.masud.basic.Text
import ui.masud.basic.masudRefreshHold
import ui.masud.basic.rememberMasudRefreshState
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.effect.overscroll.masudContainedScroll
import ui.masud.effect.overscroll.rememberMasudOverscrollEffect
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.theme.MasudTheme

/** 下拉刷新与空状态 */
@Composable
fun RefreshPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val items = rememberDemoList { Notes }
    var counter by rememberSaveable { mutableIntStateOf(1) }
    var clearEpoch by remember { mutableIntStateOf(0) }
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("下拉刷新"), padding = 0.dp) {
                val overscroll = rememberMasudOverscrollEffect()
                val list = rememberLazyListState()
                // 传 listState：刷新结束时钉住第 0 项，新插入的笔记才露得出来；代次守卫防止刷新中途清空后幽灵回写
                val refresh = rememberMasudRefreshState(overscroll, list) {
                    val epoch = clearEpoch
                    delay(1200)
                    if (epoch == clearEpoch) {
                        val number = counter++
                        items.add(0, tr("新笔记 $number", "New Note $number", "Nota nueva $number"))
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(demoPreviewHeight(380.dp))
                        .clip(MasudTheme.shapes.extraLarge)
                        .semantics {
                            contentDescription = tr("刷新列表")
                        },
                ) {
                    MasudBlurCrossfade(items.isEmpty(), Modifier.fillMaxSize()) { empty ->
                        if (empty) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                MasudEmptyState(
                                    tr("没有笔记"),
                                    message = tr("新建的笔记会出现在这里。"),
                                    icon = { Glyph(DemoIcons.NOTE, cs.onSurfaceVariant, size = 48) },
                                    action = {
                                        MasudButton({ items.addAll(Notes) }, style = MasudButtonStyle.Tonal) { Text(tr("加载示例")) }
                                    },
                                )
                            }
                        } else {
                            Box(Modifier.fillMaxSize()) {
                                LazyColumn(
                                    Modifier.fillMaxSize().masudRefreshHold(refresh).masudContainedScroll(overscroll),
                                    state = list,
                                    overscrollEffect = overscroll,
                                    flingBehavior = MasudScrollDefaults.flingBehavior(),
                                    contentPadding = PaddingValues(vertical = 8.dp),
                                ) {
                                    items(items, key = { it }) { title ->
                                        MasudListRow(title, subtitle = tr("今天"), modifier = Modifier.animateItem())
                                    }
                                }
                                MasudRefreshIndicator(refresh, Modifier.align(Alignment.TopCenter))
                            }
                        }
                    }
                }
            }
        }
        panel {
            MasudListSection {
                MasudListRow(tr("清空列表"), onClick = {
                    clearEpoch++
                    items.clear()
                }, destructive = true)
            }
        }
        panel {
            DemoSection(tr("加载更多", "Load more", "Cargar más"), container = false) { LoadMoreDemo() }
        }
    }
}

private val Notes get() = listOf(
    tr(
        tr("晨会纪要"),
    ),
    tr("设计评审"), tr("周报草稿"), tr("旅行清单"), tr("读书笔记"), tr("采购清单"), tr("健身计划"), tr("电影片单"), tr("装修预算"), tr("面试题库"), tr("家庭账本"), tr("播客摘录"),
)
