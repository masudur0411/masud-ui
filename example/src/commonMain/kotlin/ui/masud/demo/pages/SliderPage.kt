// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import ui.masud.basic.MasudIntensitySlider
import ui.masud.basic.MasudStepSlider
import ui.masud.basic.MasudVerticalSlider
import ui.masud.basic.Text
import ui.masud.demo.DemoLanguage
import ui.masud.demo.DemoLocale
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudCounterText
import ui.masud.list.MasudListSection
import ui.masud.list.MasudListSliderRow
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

/** 滑块 */
@Composable
fun SliderPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var volume by rememberSaveable { mutableFloatStateOf(0.6f) }
    var bright by rememberSaveable { mutableFloatStateOf(0.4f) }
    var level by rememberSaveable { mutableFloatStateOf(3f) }
    val steps = 4
    val tint = MasudTheme.colorScheme.onSurfaceVariant

    var tone by rememberSaveable { mutableFloatStateOf(0f) }
    var effort by rememberSaveable { mutableIntStateOf(1) }
    var power by rememberSaveable { mutableFloatStateOf(0.5f) }
    var effortLevel by rememberSaveable { mutableIntStateOf(1) }
    var gain by rememberSaveable { mutableFloatStateOf(0.45f) }
    var offset by rememberSaveable { mutableFloatStateOf(0f) }
    DemoPanelsPage(entry, modifier) {
        panel {
            MasudListSection(header = tr("声音与亮度", "Sound and brightness", "Sonido y brillo")) {
                MasudListSliderRow(
                    volume,
                    { volume = it },
                    leading = { Glyph(DemoIcons.VOLUME_LOW, tint, size = 20) },
                    trailing = { Glyph(DemoIcons.VOLUME_HIGH, tint, size = 20) },
                )
                MasudListSliderRow(
                    bright,
                    { bright = it },
                    leading = { Glyph(DemoIcons.MOON, tint, size = 20) },
                    trailing = { Glyph(DemoIcons.SUN, tint, size = 20) },
                )
            }
            MasudListSection(header = tr("带标题的滑块")) {
                MasudListSliderRow(
                    gain,
                    { gain = it },
                    title = tr("触感强度"),
                    valueText = "${(gain * 100).roundToInt()}%",
                )
                MasudListSliderRow(
                    offset,
                    { offset = it },
                    valueRange = -500f..500f,
                    origin = 0f,
                    title = tr("同步偏移"),
                    valueText = "${offset.roundToInt()} ms",
                    supportingText = tr("正值提前触感，负值延后。"),
                )
                MasudListSliderRow(
                    level,
                    { level = it },
                    valueRange = 0f..(steps + 1f),
                    steps = steps,
                    title = tr("刻度"),
                    valueText = "${level.roundToInt()} / ${steps + 1}",
                )
                // 对应 iOS 26 的 neutralValue
                MasudListSliderRow(
                    tone,
                    { tone = it },
                    valueRange = -50f..50f,
                    origin = 0f,
                    title = tr("色温"),
                    valueText = "%+d".format(tone.roundToInt()),
                )
            }
        }
        panel {
            DemoSection(tr("音量", "Volume", "Volumen")) {
                val channels = listOf(
                    tr("人声", "Vocals", "Voz"),
                    tr("伴奏", "Backing", "Base"),
                    tr("返听", "Monitor", "Monitor"),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    channels.forEachIndexed { index, label ->
                        var amount by rememberSaveable { mutableFloatStateOf(listOf(0.8f, 0.55f, 0.35f)[index]) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MasudCounterText((amount * 100f).roundToInt().toLong(), format = { "$it%" })
                            MasudVerticalSlider(amount, { amount = it }, Modifier.semantics { contentDescription = label })
                            Text(label, style = MasudTheme.textStyles.footnote)
                        }
                    }
                }
            }
            DemoSection(tr("调整条")) {
                val effortStyle = MasudTheme.textStyles.titleLarge.emphasized()
                val spanish = DemoLanguage.locale == DemoLocale.Spanish
                val reasoningLabel = tr("推理强度")
                val effortLabel = listOf(tr("低"), tr("中", "Medium", "Medio"), tr("高"))[effort]
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (spanish) Text(reasoningLabel, style = effortStyle)
                    MasudBlurText(
                        if (spanish) effortLabel.lowercase() else effortLabel,
                        style = effortStyle,
                        color = MasudTheme.colorScheme.primary,
                    )
                    if (!spanish) Text(reasoningLabel, style = effortStyle)
                }
                MasudStepSlider(value = effort, onValueChange = { effort = it }, count = 3)
                // 照 Codex 的思考强度滑条
                val captionFirst = DemoLanguage.locale != DemoLocale.Chinese
                val thinkingLabel = tr(" 思考强度")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (captionFirst) Text(thinkingLabel, style = effortStyle)
                    MasudCounterText(
                        (power * 100).roundToInt().toLong(),
                        style = effortStyle,
                        color = MasudTheme.colorScheme.primary,
                    )
                    if (!captionFirst) Text(thinkingLabel, style = effortStyle)
                }
                MasudIntensitySlider(
                    value = power,
                    onValueChange = { power = it },
                    modifier = Modifier.padding(top = 12.dp),
                    startIcon = { Glyph(DemoIcons.SUN, it, size = 20) },
                    endIcon = { Glyph(DemoIcons.FLAME, it, size = 22, filled = true) },
                )
                MasudBlurText(
                    EffortLabels[effortLevel],
                    modifier = Modifier.fillMaxWidth(),
                    style = MasudTheme.textStyles.titleLarge.emphasized(),
                    color = MasudTheme.colorScheme.primary,
                    contentAlignment = Alignment.Center,
                )
                MasudIntensitySlider(
                    value = effortLevel / (EffortLabels.size - 1f),
                    onValueChange = { effortLevel = (it * (EffortLabels.size - 1)).roundToInt() },
                    modifier = Modifier.padding(top = 12.dp),
                    stops = EffortLabels.size,
                )
            }
        }
    }
}

private val EffortLabels get() = listOf(tr("轻"), tr("中", "Medium", "Medio"), tr("高"), tr("超高"), "Ultra")
