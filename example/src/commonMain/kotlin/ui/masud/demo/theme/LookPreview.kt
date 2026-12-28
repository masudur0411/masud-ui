// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudMiniature
import ui.masud.basic.MasudSelectFrame
import ui.masud.basic.MasudSelectionCheck
import ui.masud.basic.MasudSlider
import ui.masud.basic.MasudSwitch
import ui.masud.basic.Text
import ui.masud.demo.DemoAppearance
import ui.masud.demo.DemoLook
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.Tone
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudLookScope
import ui.masud.theme.MasudTheme

/** 一排整套外观的小样，点一下就换。 */
@Composable
internal fun LookPicker(appearance: DemoAppearance, onSelect: (DemoLook) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DemoLook.entries.forEach { choice ->
            val selected = appearance.preset == choice
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                MasudSelectFrame(
                    selected,
                    onClick = { onSelect(choice) },
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.56f),
                    cornerRadius = 20.dp,
                ) {
                    LookPreview(choice, appearance, scale = 0.23f)
                }
                Spacer(Modifier.height(8.dp))
                Text(choice.label, style = MasudTheme.textStyles.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                MasudSelectionCheck(selected)
            }
        }
    }
}

/** 缩小的设置页，使用 [choice] 这套外观和当前的明暗、主题色。 */
@Composable
internal fun LookPreview(choice: DemoLook, appearance: DemoAppearance, scale: Float) {
    MasudLookScope(appearance.preview(choice, MasudTheme.textStyles)) {
        MasudMiniature(scale, Modifier.clearAndSetSemantics { }) {
            Column(
                Modifier.fillMaxSize().background(MasudDefaults.groupedBackground()).padding(horizontal = 16.dp, vertical = 28.dp),
            ) {
                Text(tr("设置"), style = MasudTheme.textStyles.largeTitle)
                Spacer(Modifier.height(16.dp))
                MasudListSection(animateHeight = false) {
                    val lead = MasudListDefaults.LeadingSize
                    val corner = MasudListDefaults.LeadingCorner
                    MasudListRow(
                        tr("无线局域网"),
                        value = "Masud",
                        leadingStyle = MasudListLeadingStyle.Tile,
                        leading = { AppIcon(DemoIcons.WIFI, Tone.Primary.tile(), lead, corner = corner) },
                    )
                    MasudListRow(
                        tr("勿扰模式"),
                        leadingStyle = MasudListLeadingStyle.Tile,
                        leading = { AppIcon(DemoIcons.MOON, Tone.Secondary.tile(), lead, corner = corner) },
                        trailing = { MasudSwitch(true, null) },
                    )
                    MasudListRow(
                        tr("通知"),
                        chevron = true,
                        leadingStyle = MasudListLeadingStyle.Tile,
                        leading = { AppIcon(DemoIcons.BELL, Tone.Tertiary.tile(), lead, corner = corner) },
                    )
                }
                Spacer(Modifier.height(20.dp))
                MasudSlider(0.6f, {})
                Spacer(Modifier.weight(1f))
                MasudButton(onClick = {}, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(tr("继续")) }
            }
        }
    }
}
