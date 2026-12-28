// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import ui.masud.basic.MasudCheckbox
import ui.masud.basic.MasudRadioButton
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudTriStateCheckbox
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.shape.MasudRoundedRectangle

/** 开关、单选和多选 */
@Composable
fun SwitchPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var wifi by rememberSaveable { mutableStateOf(true) }
    var plane by rememberSaveable { mutableStateOf(false) }
    var dnd by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(1) }

    DemoPanelsPage(entry, modifier) {
        panel {
            MasudListSection(header = tr("连接", "Connections", "Conexiones")) {
                SettingRow(DemoIcons.WIFI, tr("无线局域网"), wifi, { wifi = it })
                SettingRow(DemoIcons.PLANE, tr("飞行模式"), plane, { plane = it })
                SettingRow(DemoIcons.MOON, tr("勿扰模式"), dnd, { dnd = it })
                SettingRow(DemoIcons.BELL, tr("不可用"), true, null)
            }
        }
        panel {
            var bitrateIndex by rememberSaveable { mutableIntStateOf(1) }
            MasudListSection(Modifier.selectableGroup(), header = tr("音频码率")) {
                listOf("128 kbps", "256 kbps", "320 kbps").forEachIndexed { index, bitrate ->
                    MasudListRow(
                        title = bitrate,
                        onClick = { bitrateIndex = index },
                        selected = bitrateIndex == index,
                        role = Role.RadioButton,
                        trailing = { MasudRadioButton(bitrateIndex == index, onClick = null) },
                    )
                }
            }
        }
        panel {
            val files = listOf(
                tr("行程单.pdf", "Itinerary.pdf", "Itinerario.pdf"),
                tr("车票.pdf", "Tickets.pdf", "Billetes.pdf"),
                tr("路线图.png", "Route map.png", "Mapa de ruta.png"),
            )
            val all = (1 shl files.size) - 1
            val selection = when (selected) {
                0 -> ToggleableState.Off
                all -> ToggleableState.On
                else -> ToggleableState.Indeterminate
            }
            MasudListSection(header = tr("离线文件", "Offline files", "Archivos sin conexión")) {
                MasudListRow(
                    title = tr("全选", "Select all", "Seleccionar todo"),
                    onClick = { selected = if (selected == all) 0 else all },
                    toggleableState = selection,
                    role = Role.Checkbox,
                    trailing = { MasudTriStateCheckbox(selection, onClick = null) },
                )
                files.forEachIndexed { index, name ->
                    val bit = 1 shl index
                    val checked = (selected and bit) != 0
                    MasudListRow(
                        title = name,
                        onClick = { selected = if (!checked) selected or bit else selected and bit.inv() },
                        toggleableState = ToggleableState(checked),
                        role = Role.Checkbox,
                        trailing = { MasudCheckbox(checked, onCheckedChange = null) },
                    )
                }
            }
        }
    }
}

private val LeadingTileShape = MasudRoundedRectangle(MasudListDefaults.LeadingCorner)
private val LeadingGlyphSize = (MasudListDefaults.LeadingSize.value * 0.6f).toInt()

@Composable
private fun SettingRow(icon: DemoIcon, label: String, checked: Boolean, onChange: ((Boolean) -> Unit)?) {
    val on = Tone.Primary.tile()
    val off = Tone.Neutral.tile()
    val active = checked && onChange != null
    // 颜色交给子节点在绘制阶段读取，避免开关过渡时重组整行
    val containerState = animateColorAsState(if (active) on.container else off.container, label = "tile")
    val contentState = animateColorAsState(if (active) on.content else off.content, label = "glyph")
    MasudListRow(
        label,
        enabled = onChange != null,
        leadingStyle = MasudListLeadingStyle.Tile,
        leading = { AnimatedSettingIcon(icon, { containerState.value }, { contentState.value }) },
        trailing = { MasudSwitch(checked, onChange, enabled = onChange != null) },
    )
}

@Composable
private fun AnimatedSettingIcon(icon: DemoIcon, container: () -> Color, content: () -> Color) {
    val drawBg = remember(container) {
        Modifier.drawWithCache {
            val outline = LeadingTileShape.createOutline(size, layoutDirection, this)
            onDrawBehind { drawOutline(outline, container()) }
        }
    }
    Box(
        Modifier.size(MasudListDefaults.LeadingSize).then(drawBg),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedSettingGlyph(icon, content)
    }
}

@Composable
private fun AnimatedSettingGlyph(icon: DemoIcon, tint: () -> Color) {
    Glyph(icon, tint(), size = LeadingGlyphSize, filled = true)
}
