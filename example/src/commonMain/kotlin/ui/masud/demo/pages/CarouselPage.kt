// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.anim.MasudMotionTokens
import ui.masud.basic.MasudCarousel
import ui.masud.basic.MasudPageControl
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoPhotoSet
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.theme.MasudTheme

/** 轮播：露出相邻卡片的横向翻页，和配套的页面指示器 */
@Composable
fun CarouselPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val pager = rememberPagerState { Stories.size }
    val photos = rememberDemoPhotos(Stories)
    var page by rememberSaveable { mutableIntStateOf(3) }
    val pos = remember { Animatable(page.toFloat()) }
    LaunchedEffect(page) {
        if (pos.targetValue != page.toFloat()) {
            pos.animateTo(page.toFloat(), MasudMotionTokens.Control)
        }
    }
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(null, container = false) {
                MasudCarousel(
                    Stories.size,
                    height = 260.dp,
                    state = pager,
                    modifier = Modifier.semantics {
                        contentDescription = tr("轮播演示")
                    },
                ) { i ->
                    DemoPhotoImage(Stories[i], photos, Modifier.fillMaxSize())
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MasudBlurText(
                        Stories[pager.currentPage].title,
                        style = MasudTheme.textStyles.body,
                        color = cs.onSurface,
                    )
                }
            }
        }
        panel {
            DemoSection(tr("页面指示器"), footer = tr("点左半边或右半边翻一页，按住左右拖动快速翻页。")) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MasudPageControl(
                        pageCount = 15,
                        position = { pos.value },
                        onPageSelect = { page = it },
                        modifier = Modifier.semantics { contentDescription = tr("页面指示器演示") },
                    )
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MasudBlurText(
                        tr("第 ${page + 1} 页，共 15 页", "Page ${page + 1} of 15", "Página ${page + 1} de 15"),
                        style = MasudTheme.textStyles.subhead,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private val Stories = DemoPhotoSet.take(6)
