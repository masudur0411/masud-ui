// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import ui.masud.anim.MasudMotions
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudMorphIcon
import ui.masud.effect.elastic.masudJelly
import ui.masud.effect.elastic.masudRubberBand
import ui.masud.effect.elastic.rememberMasudRubberBandState
import ui.masud.shape.MasudConcentric
import ui.masud.shape.MasudConcentricContainer
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

/** 形变：橡皮筋和果冻 */
@Composable
fun ElasticPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("橡皮筋"), container = false, cards = true, footer = tr("按住通知往任意方向拖。")) {
                LockScreen()
            }
        }
        panel {
            DemoSection(tr("果冻"), container = false, cards = true) {
                FocusSwitch()
            }
        }
    }
}

/** 锁屏和一条可拖的通知 */
@Composable
private fun LockScreen() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var pointer by remember { mutableStateOf<Offset?>(null) }
    var card by remember { mutableStateOf(Rect.Zero) }
    val rubber = rememberMasudRubberBandState(pointer = { pointer }, bounds = { card })
    MasudConcentricContainer(28.dp, 12.dp) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(demoPreviewHeight(300.dp).coerceAtLeast(256.dp))
                .background(cs.surfaceContainerHigh, MasudTheme.shapes.extraLarge)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        if (!card.contains(down.position)) return@awaitEachGesture
                        pointer = down.position
                        while (true) {
                            val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!c.pressed) break
                            pointer = c.position
                            c.consume()
                        }
                        pointer = null
                    }
                },
        ) {
            Column(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("10月17日 星期六"), style = ts.subhead.emphasized(), color = cs.onSurfaceVariant)
                Text("9:41", style = ts.displayLarge.emphasized().copy(fontFeatureSettings = "tnum"), color = cs.onSurface)
            }
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .fillMaxWidth()
                    .onPlaced { card = it.boundsInParent() }
                    .masudRubberBand(rubber)
                    .background(cs.surfaceContainerHighest, MasudConcentric.shape())
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppIcon(DemoIcons.NOTE, Tone.Tertiary.tile(), 40.dp)
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("备忘录"), style = ts.subhead.emphasized(), color = cs.onSurface, modifier = Modifier.weight(1f))
                        Text(tr("现在"), style = ts.footnote, color = cs.onSurfaceVariant)
                    }
                    Text(tr("下午 3 点设计评审，记得带样稿"), style = ts.subhead, color = cs.onSurface, maxLines = 2)
                }
            }
        }
    }
}

/** 大号勿扰开关 */
@Composable
private fun FocusSwitch() {
    val cs = MasudTheme.colorScheme
    val density = LocalDensity.current
    var on by rememberSaveable { mutableStateOf(false) }
    val pos = remember { Animatable(if (on) 1f else 0f) }
    LaunchedEffect(on) {
        val target = if (on) 1f else 0f
        if (pos.targetValue != target) {
            pos.animateTo(target, MasudMotions.responseSpring(0.5f, 0.6f))
        }
    }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(lerp(cs.surfaceContainerHighest, cs.primary, pos.value.coerceIn(0f, 1f)), MasudTheme.shapes.full)
            .semantics { contentDescription = tr("勿扰模式") }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                on = !on
            }
            .padding(8.dp),
    ) {
        val thumb = 56.dp
        val travel = with(density) { (maxWidth - thumb).toPx() }
        val thumbPx = with(density) { thumb.toPx() }
        MasudBlurText(
            if (on) tr("勿扰已开启") else tr("通知照常提醒"),
            style = MasudTheme.textStyles.subhead.emphasized(),
            color = if (on) cs.onPrimary else cs.onSurfaceVariant,
            modifier = Modifier
                .align(if (on) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 20.dp),
        )
        Box(
            Modifier
                .offset { IntOffset((pos.value * travel).roundToInt(), 0) }
                .size(thumb)
                // 速度换算成「每秒移动几个拇指宽」
                .masudJelly(velocity = {
                    pos.velocity * travel / thumbPx * 0.25f
                }, vertical = false, origin = TransformOrigin.Center)
                .shadow(6.dp, CircleShape, ambientColor = cs.shadow, spotColor = cs.shadow)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MasudMorphIcon(
                (if (on) DemoIcons.MOON else DemoIcons.SUN).vector(true),
                tint = if (on) cs.primary else cs.outline,
                size = 24.dp,
            )
        }
    }
}
