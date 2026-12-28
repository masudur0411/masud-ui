// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages.blurfx

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudLightbox
import ui.masud.basic.MasudLightboxState
import ui.masud.basic.Text
import ui.masud.basic.masudLightboxSource
import ui.masud.basic.rememberMasudLightboxState
import ui.masud.demo.R
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.demoItem
import ui.masud.demo.pages.vibrancy.rememberPreloadedPhotos
import ui.masud.demo.tr
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.rememberMasudBackdrop
import ui.masud.effect.glow.masudPressIndication
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudTheme

internal val BlurPhotoIds = listOf(
    R.drawable.photo_jellyfish,
    R.drawable.photo_macarons,
    R.drawable.photo_lorikeet,
    R.drawable.photo_blueberries,
    R.drawable.photo_ladybug,
    R.drawable.photo_blood_oranges,
)

/** 模糊特效演示页。 */
@Composable
fun BlurFxPage(entry: CatalogEntry, modifier: Modifier = Modifier, initialSection: Int = -1) {
    val photos = rememberPreloadedPhotos(BlurPhotoIds)
    val pageBackdrop = rememberMasudBackdrop()
    val listState = rememberLazyListState()
    val lightboxState = rememberMasudLightboxState()

    LaunchedEffect(initialSection) {
        if (initialSection >= 0) {
            // 跳过顶部大标题项（索引 0），直接对齐对应舞台
            listState.scrollToItem(initialSection + 1)
        }
    }

    Box(modifier.fillMaxSize()) {
        DemoPage(
            entry = entry,
            list = listState,
            modifier = Modifier
                .fillMaxSize()
                .masudBackdropSource(pageBackdrop),
        ) {
            demoItem(key = "fx-velocity") {
                VelocityBlurSection()
            }
            demoItem(key = "fx-portal") {
                BlurPortalSection(photos)
            }
            demoItem(key = "fx-lightbox") {
                LightboxGallerySection(photos, lightboxState)
            }
            demoItem(key = "fx-reveal-text") {
                BlurRevealTextSection()
            }
            demoItem(key = "fx-progressive-image") {
                ProgressiveImageSection(photos)
            }
            demoItem(key = "fx-focus-lens") {
                FocusLensSection(photos)
            }
        }

        MasudLightbox(
            state = lightboxState,
            backdrop = pageBackdrop,
            caption = { key ->
                val title = LightboxItems.firstOrNull { it.id == key }?.title ?: ""
                Text(
                    text = title,
                    style = MasudTheme.textStyles.subhead.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                )
            },
        ) { key ->
            val resId = LightboxItems.firstOrNull { it.id == key }?.resId ?: R.drawable.photo_jellyfish
            val bmp = photos[resId]
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(MasudTheme.colorScheme.primaryContainer))
            }
        }
    }
}

private data class LightboxEntry(val id: String, val title: String, val resId: Int)

private val LightboxItems get() = listOf(
    LightboxEntry("jellyfish", tr("海月水母"), R.drawable.photo_jellyfish),
    LightboxEntry("macarons", tr("马卡龙"), R.drawable.photo_macarons),
    LightboxEntry("lorikeet", tr("彩虹吸蜜鹦鹉"), R.drawable.photo_lorikeet),
)

@Composable
private fun LightboxGallerySection(photos: Map<Int, ImageBitmap>, state: MasudLightboxState) {
    DemoSection(
        title = tr("看图"),
        footer = tr("点击缩略图打开，下滑关闭。"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val thumbShape = MasudRoundedRectangle(16.dp)
            for (item in LightboxItems) {
                val bmp = photos[item.resId]
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .masudLightboxSource(state, item.id, cornerRadius = 16.dp)
                        .clip(thumbShape)
                        .background(MasudTheme.colorScheme.surfaceContainerHigh)
                        .catalogTarget(thumbShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = masudPressIndication(thumbShape),
                        ) { state.open(item.id) },
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}
