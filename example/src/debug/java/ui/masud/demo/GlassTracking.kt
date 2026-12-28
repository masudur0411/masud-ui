// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudIntensitySlider
import ui.masud.basic.Text
import ui.masud.effect.glass.MasudGlassGroup
import ui.masud.effect.glass.MasudGlassSurface
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.masudGlassItem
import ui.masud.effect.glass.rememberMasudBackdrop
import ui.masud.effect.glass.rememberMasudGlassGroupState
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudGlassStyle

/** 在同一张截图上比对玻璃内外的色带中心。只由 debug Activity 的 tracking 参数进入。 */
@Composable
internal fun GlassTracking() {
    val source = rememberMasudBackdrop()
    val group = rememberMasudGlassGroupState()
    val left = remember(group) { group.item() }
    val right = remember(group) { group.item() }
    var position by remember { mutableFloatStateOf(0.5f) }
    var intensity by remember { mutableFloatStateOf(0.92f) }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            detectDragGestures { change, _ ->
                position = (change.position.x / size.width).coerceIn(0.15f, 0.85f)
            }
        },
    ) {
        Canvas(Modifier.fillMaxSize().masudBackdropSource(source)) {
            drawRect(Color(0xFF1645AE))
            drawRect(
                Color(0xFFFF642D),
                topLeft = Offset(size.width * (position - 0.065f), 0f),
                size = Size(size.width * 0.13f, size.height),
            )
        }
        MasudGlassGroup(
            state = group,
            modifier = Modifier.fillMaxWidth().height(120.dp).align(Alignment.TopCenter).onSizeChanged {
                val w = it.height * 0.55f
                group.place(left, Offset(it.width * 0.5f - w * 0.52f, it.height * 0.65f), Size(w, w), snap = true)
                group.place(right, Offset(it.width * 0.5f + w * 0.52f, it.height * 0.65f), Size(w, w), snap = true)
            },
            backdrop = source,
        ) {
            Box(Modifier.masudGlassItem(group, left), contentAlignment = Alignment.Center) { Text("A") }
            Box(Modifier.masudGlassItem(group, right), contentAlignment = Alignment.Center) { Text("B") }
        }
        for (style in listOf(MasudGlassStyle.Regular, MasudGlassStyle.Thick, MasudGlassStyle.Frosted)) {
            val y = when (style) {
                MasudGlassStyle.Regular -> 0f
                MasudGlassStyle.Thick -> -0.42f
                MasudGlassStyle.Frosted -> 0.42f
            }
            MasudGlassSurface(
                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(0f, y)).fillMaxWidth(0.9f).height(100.dp),
                material = MasudGlass(style = style, adaptive = false),
                backdrop = source,
                cornerRadius = 30.dp,
            ) {}
        }
        MasudIntensitySlider(
            intensity,
            { intensity = it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 32.dp, vertical = 88.dp),
        )
    }
}
