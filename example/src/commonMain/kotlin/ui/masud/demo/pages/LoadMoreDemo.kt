// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.tr
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.effect.overscroll.masudContainedScroll
import ui.masud.effect.overscroll.rememberMasudOverscrollEffect
import ui.masud.list.MasudListRow
import ui.masud.list.MasudLoadMore
import ui.masud.list.MasudLoadMoreEffect
import ui.masud.list.MasudLoadMoreState
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

/** 滑到底自动加载下一页：第三页第一次会失败，第四页之后没有更多。 */
@Composable
internal fun LoadMoreDemo(modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    val overscroll = rememberMasudOverscrollEffect()
    val scope = rememberCoroutineScope()
    var count by remember { mutableIntStateOf(PageSize) }
    var failedOnce by remember { mutableStateOf(false) }
    var state by remember { mutableStateOf<MasudLoadMoreState>(MasudLoadMoreState.Idle) }

    fun loadNextPage() {
        state = MasudLoadMoreState.Loading
        scope.launch {
            delay(1200)
            if (count == PageSize * 2 && !failedOnce) {
                failedOnce = true
                state = MasudLoadMoreState.Failed(tr("网络已断开", "No connection", "Sin conexión"))
            } else {
                count += PageSize
                state = if (count >= EpisodeCount) MasudLoadMoreState.End else MasudLoadMoreState.Idle
            }
        }
    }

    MasudLoadMoreEffect(listState, state, onLoadMore = ::loadNextPage)
    LazyColumn(
        modifier
            .fillMaxWidth()
            .height(demoPreviewHeight(380.dp))
            .clip(MasudTheme.shapes.extraLarge)
            .background(MasudDefaults.groupedContainer())
            .masudContainedScroll(overscroll),
        state = listState,
        overscrollEffect = overscroll,
        flingBehavior = MasudScrollDefaults.flingBehavior(),
    ) {
        items(count, key = { it }) { index ->
            val number = EpisodeCount - index
            MasudListRow(tr("第 $number 期", "Episode $number", "Episodio $number"))
        }
        item(key = "load-more") {
            MasudLoadMore(
                state = state,
                onLoadMore = ::loadNextPage,
                retryText = tr("重试", "Retry", "Reintentar"),
                endText = tr("没有更多了", "No more episodes", "No hay más episodios"),
            )
        }
    }
}

private const val PageSize = 12
private const val EpisodeCount = 48
