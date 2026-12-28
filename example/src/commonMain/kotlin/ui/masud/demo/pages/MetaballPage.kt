// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ui.masud.anim.MasudMotions
import ui.masud.anim.masudSpring
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.Code
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.demoPhoto
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.tr
import ui.masud.effect.content.MasudCounterText
import ui.masud.effect.glow.MasudGlowDefaults
import ui.masud.effect.glow.rememberMasudGlowState
import ui.masud.effect.metaball.MasudBlob
import ui.masud.effect.metaball.MasudMetaballColors
import ui.masud.effect.metaball.MasudMetaballFrame
import ui.masud.effect.metaball.drawMasudMetaball
import ui.masud.effect.metaball.proximityFuse
import ui.masud.effect.metaball.rememberMasudMetaballRenderer
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.utils.rememberMasudHaptics

/** 融球连接：把照片拖进相簿。标签栏选中块、从按钮长出的菜单用的是同一套。 */
@Composable
fun MetaballPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(
                tr("把照片拖进相簿"),
            ) {
                AlbumStage()
            }
        }
        panel {
            DemoSection(tr("用法")) {
                Code(
                    "val renderer = rememberMasudMetaballRenderer()\ndrawMasudMetaball(\n    renderer,\n    MasudMetaballFrame(a, b, fuse),\n    colors, shadow, glow = glow,\n)",
                )
            }
        }
    }
}

private val Shots = listOf("jellyfish", "lorikeet", "blood_oranges", "ladybug").map(::demoPhoto)
private val ShotShape = MasudRoundedRectangle(20.dp)

private val AlbumWidth = 200.dp
private val AlbumHeight = 56.dp
private val AlbumBottomPadding = 24.dp
private val AbsorbSpring = MasudMotions.responseSpring(0.32f, 1f)
private val AppearSpring = MasudMotions.responseSpring(0.4f, 0.62f)
private val ReturnSpring = masudSpring<Offset>(400, bounce = 0.25)

@Composable
private fun AlbumStage() {
    // 颈部最粗能到多少
    val fuse = 32.dp
    val short = MasudDefaults.isCompactHeight()
    val photoSize = if (short) 104.dp else 150.dp
    val photoTopPadding = if (short) MasudDefaults.PageHorizontalPadding else MasudDefaults.StageSpacing
    val fuseRange = 54.dp
    val minHeight = photoTopPadding + photoSize + fuseRange + AlbumHeight + AlbumBottomPadding
    val stageHeight = if (short) (demoPreviewHeight(400.dp) - MasudDefaults.PageHorizontalPadding * 2).coerceAtLeast(minHeight) else 400.dp
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val shadows = MasudTheme.shadows
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberMasudHaptics()
    val renderer = rememberMasudMetaballRenderer()
    val pointerState = remember { mutableStateOf(Offset.Zero) }
    val glow = rememberMasudGlowState(pointer = { pointerState.value })
    val dragging = remember { mutableStateOf(false) }
    val dragTarget = remember { mutableStateOf(Offset.Zero) }
    val dragAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    // 吸入相簿与弹出新图的进度（0..1），只在绘制阶段读取
    val absorb = remember { Animatable(0f) }
    val appear = remember { Animatable(1f) }
    var count by rememberSaveable { mutableIntStateOf(12) }
    var shot by rememberSaveable { mutableIntStateOf(0) }
    val colors = remember(cs.secondaryContainer, cs.surfaceContainerHighest, cs.shadow) {
        MasudMetaballColors(a = cs.secondaryContainer, b = cs.surfaceContainerHighest, shadow = cs.shadow)
    }
    val shadow = remember(shadows, density, cs.isDark) { shadows.floating.resolve(density, cs.isDark) }
    val albumWPx = with(density) { AlbumWidth.toPx() }
    val albumHPx = with(density) { AlbumHeight.toPx() }
    val albumBottomOffsetPx = with(density) { (AlbumBottomPadding + AlbumHeight).toPx() }
    val photoSizePx = with(density) { photoSize.toPx() }
    val photoTopPx = with(density) { photoTopPadding.toPx() }
    val photoCornerPx = with(density) { 28.dp.toPx() }
    val fuseRangePx = with(density) { fuseRange.toPx() }
    val fuseMaxPx = with(density) { fuse.toPx() }
    val centerDeltaY = with(density) {
        (stageHeight - AlbumBottomPadding - AlbumHeight / 2 - (photoTopPadding + photoSize / 2)).toPx()
    }
    val photos = rememberDemoPhotos(Shots)
    val countFormat = remember { { v: Long -> tr("$v 张照片", "Photos: $v", "Fotos: $v") } }

    fun currentDrag(): Offset = if (dragging.value) dragTarget.value else dragAnim.value

    Box(
        Modifier
            .fillMaxWidth()
            .height(stageHeight),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(albumWPx, albumHPx, albumBottomOffsetPx, photoSizePx, photoTopPx, fuseRangePx) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val a = Rect(Offset((w - albumWPx) / 2f, h - albumBottomOffsetPx), Size(albumWPx, albumHPx))
                        val b0 = Rect(Offset((w - photoSizePx) / 2f, photoTopPx), Size(photoSizePx, photoSizePx))
                        val startDrag = currentDrag()
                        if (absorb.isRunning || appear.isRunning || !b0.translate(startDrag).contains(down.position)) {
                            return@awaitEachGesture
                        }
                        dragTarget.value = startDrag
                        dragging.value = true
                        pointerState.value = down.position
                        haptics.longPress()
                        scope.launch {
                            dragAnim.stop()
                            glow.press(
                                radius = MasudGlowDefaults.radius(b0.size, this@pointerInput),
                                intensity = MasudGlowDefaults.SurfaceIntensity,
                            )
                        }
                        var last = down.position
                        var linked = proximityFuse(a, b0.translate(startDrag), fuseRangePx) > 0.35f
                        while (true) {
                            val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!c.pressed) break
                            val d = c.position - last
                            dragTarget.value += d
                            last = c.position
                            pointerState.value = c.position
                            val near = proximityFuse(a, b0.translate(dragTarget.value), fuseRangePx) > 0.35f
                            if (near != linked) {
                                linked = near
                                haptics.threshold()
                            }
                            c.consume()
                        }
                        val finalDrag = dragTarget.value
                        val shouldAbsorb = linked
                        scope.launch {
                            glow.release()
                            dragAnim.snapTo(finalDrag)
                            dragging.value = false
                            if (shouldAbsorb) {
                                absorb.animateTo(1f, AbsorbSpring)
                                haptics.confirm()
                                count++
                                shot = (shot + 1) % Shots.size
                                dragAnim.snapTo(Offset.Zero)
                                dragTarget.value = Offset.Zero
                                appear.snapTo(0f)
                                absorb.snapTo(0f)
                                appear.animateTo(1f, AppearSpring)
                            } else {
                                dragAnim.animateTo(Offset.Zero, ReturnSpring)
                            }
                        }
                    }
                }
                .drawBehind {
                    val a = Rect(Offset((size.width - albumWPx) / 2f, size.height - albumBottomOffsetPx), Size(albumWPx, albumHPx))
                    val b0 = Rect(Offset((size.width - photoSizePx) / 2f, photoTopPx), Size(photoSizePx, photoSizePx))
                    // 照片当前矩形：拖动位移，吸入时收向胶囊中心成圆，新照片按比例弹出
                    val k = absorb.value
                    val dragged = b0.translate(currentDrag())
                    val center = dragged.center + (a.center - dragged.center) * k
                    val side = (dragged.width + (albumHPx - dragged.width) * k) * appear.value.coerceAtLeast(0.01f)
                    val b = Rect(center.x - side / 2f, center.y - side / 2f, center.x + side / 2f, center.y + side / 2f)
                    val corner = photoCornerPx + (side / 2f - photoCornerPx) * k
                    val near = proximityFuse(a, b, fuseRangePx)
                    val frame = MasudMetaballFrame(
                        a = MasudBlob(a, albumHPx / 2f),
                        b = MasudBlob(b, corner.coerceAtMost(side / 2f)),
                        fuse = fuseMaxPx * maxOf(near, k),
                    )
                    drawMasudMetaball(renderer, frame, colors, shadow, smoothing = 1f, glow = glow)
                },
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = AlbumBottomPadding)
                .size(AlbumWidth, AlbumHeight),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Glyph(DemoIcons.GRID, cs.onSecondaryContainer, size = 20, filled = true)
                MasudCounterText(
                    count.toLong(),
                    style = ts.labelLarge,
                    color = cs.onSecondaryContainer,
                    format = countFormat,
                )
            }
        }
        // 照片四周留 8dp，露出融球本身的边，内外圆角同心
        DemoPhotoImage(
            Shots[shot],
            photos,
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = photoTopPadding)
                .size(photoSize)
                .graphicsLayer {
                    val k = absorb.value
                    val d = currentDrag()
                    val side = (photoSizePx + (albumHPx - photoSizePx) * k) * appear.value.coerceAtLeast(0.01f)
                    val s = side / photoSizePx
                    translationX = d.x * (1f - k)
                    translationY = d.y * (1f - k) + centerDeltaY * k
                    scaleX = s
                    scaleY = s
                    alpha = (1f - k * 2.5f).coerceIn(0f, 1f)
                }
                .padding(8.dp)
                .clip(ShotShape),
        )
    }
}
