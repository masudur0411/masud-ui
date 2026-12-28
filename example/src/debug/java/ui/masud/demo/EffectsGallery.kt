// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudHeroIconButton
import ui.masud.basic.MasudIconButton
import ui.masud.demo.common.DemoIcons
import ui.masud.effect.content.MasudMorphIcon
import ui.masud.effect.glass.LocalMasudBackdrop
import ui.masud.effect.glass.MasudGlassBlobs
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.rememberMasudBackdrop
import ui.masud.effect.mask.masudScrollEdgeBlur
import ui.masud.effect.metaball.MasudBlob
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.icons.MasudLucideIcon
import ui.masud.ios.LocalIosPalette
import ui.masud.navigation.MasudTitleBarDefaults
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudTheme

@Composable
internal fun EffectsGallery(title: String) {
    val backdrop = rememberMasudBackdrop()
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + MasudTitleBarDefaults.Height
    val current by remember(list) {
        derivedStateOf {
            val first = list.firstVisibleItemIndex
            val height = list.layoutInfo.viewportSize.height
            if (height > 0 && list.firstVisibleItemScrollOffset > height / 2) (first + 1).coerceAtMost(PrintCount - 1) else first
        }
    }
    var favorites by rememberSaveable { mutableIntStateOf(0) }
    val bit = 1 shl current
    Box(Modifier.fillMaxSize()) {
        // 滚动边缘只录顶带。整页取样放在父节点，底部玻璃也能读到海报。
        Box(Modifier.fillMaxSize().masudBackdropSource(backdrop)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().masudScrollEdgeBlur(top),
                state = list,
                flingBehavior = MasudScrollDefaults.flingBehavior(),
            ) {
                items(PrintCount) { index ->
                    EffectsPrint(index, Modifier.fillMaxWidth().fillParentMaxHeight())
                }
            }
        }
        CompositionLocalProvider(LocalMasudBackdrop provides backdrop) {
            EffectsTitle(title)
            GalleryControls(
                favorite = favorites and bit != 0,
                onFavorite = { favorites = favorites xor bit },
                onStep = { step ->
                    val target = (current + step + PrintCount) % PrintCount
                    scope.launch { list.animateScrollToItem(target) }
                },
                modifier = Modifier.align(BiasAlignment(0f, 0.65f)).navigationBarsPadding(),
            )
        }
    }
}

private val SideSize = 60.dp
private val HeartSize = MasudButtonDefaults.IconSizeHero
private val Gap = 4.dp
private val GalleryGlass = MasudGlass(adaptive = false)

@Composable
private fun GalleryControls(favorite: Boolean, onFavorite: () -> Unit, onStep: (Int) -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val blobs = remember(density) {
        with(density) {
            val radius = HeartSize.toPx() / 2f
            val side = SideSize.toPx() / 2f
            val center = Offset(SideSize.toPx() + Gap.toPx() + radius, radius)
            val offset = Offset(radius + side + Gap.toPx(), 0f)
            listOf(
                MasudBlob(Rect(center, radius), radius),
                MasudBlob(Rect(center - offset, side), side),
                MasudBlob(Rect(center + offset, side), side),
            )
        }
    }
    val fuse = with(density) { 36.dp.toPx() }
    val ink = MasudTheme.colorScheme.onSurface
    val action = if (favorite) tr("取消收藏", "Remove from favorites", "Quitar de favoritos") else tr("收藏", "Favorite", "Favorito")
    Box(modifier) {
        MasudGlassBlobs(
            blobs = { blobs },
            modifier = Modifier.matchParentSize(),
            fuse = { fuse },
            material = GalleryGlass,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Gap), verticalAlignment = Alignment.CenterVertically) {
            MasudIconButton({ onStep(-1) }, style = MasudButtonStyle.Text, size = SideSize) {
                MasudLucideIcon("chevron-up", tint = ink, size = 26.dp, contentDescription = tr("上一张", "Previous", "Anterior"))
            }
            MasudHeroIconButton(
                onClick = onFavorite,
                modifier = Modifier.semantics { contentDescription = action },
                style = MasudButtonStyle.Text,
                size = HeartSize,
            ) {
                MasudMorphIcon(
                    icon = DemoIcons.HEART.vector(filled = favorite),
                    tint = if (favorite) LocalIosPalette.current.red else ink,
                    size = 32.dp,
                )
            }
            MasudIconButton({ onStep(1) }, style = MasudButtonStyle.Text, size = SideSize) {
                MasudLucideIcon("chevron-down", tint = ink, size = 26.dp, contentDescription = tr("下一张", "Next", "Siguiente"))
            }
        }
    }
}
