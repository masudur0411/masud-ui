// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudIconButton
import ui.masud.basic.MasudIconDropdown
import ui.masud.basic.MasudItem
import ui.masud.basic.MasudPopoverButton
import ui.masud.basic.MasudTipCard
import ui.masud.basic.MasudTipPopover
import ui.masud.basic.MasudTooltip
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.tr
import ui.masud.icons.MasudLucideIcon
import ui.masud.theme.MasudTheme

/** 弹出层：从按钮长出的面板，页面里的提示卡、提示气泡，以及长按或悬停出现的工具提示 */
@Composable
fun PopoverPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    var info by rememberSaveable { mutableStateOf(false) }
    var plus by rememberSaveable { mutableStateOf(false) }
    var tipCard by rememberSaveable { mutableStateOf(true) }
    var tipPopover by rememberSaveable { mutableStateOf(false) }
    var starred by rememberSaveable { mutableStateOf(false) }

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(null, container = false, footer = tr("按住右边的加号可以直接滑选。")) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MasudPopoverButton(
                        expanded = info,
                        onExpandedChange = { info = it },
                        popover = {
                            Text(tr("存储空间"), style = MasudTheme.textStyles.body.copy(fontWeight = FontWeight.SemiBold))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr("已用 46.2 GB，共 128 GB。照片占得最多，可以在设置里打开「优化存储」。"),
                                style = MasudTheme.textStyles.subhead,
                                color = cs.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            MasudButton({ info = false }, Modifier.align(Alignment.CenterHorizontally)) { Text(tr("知道了")) }
                        },
                    ) { Text(tr("显示详情")) }
                    MasudIconDropdown(
                        expanded = plus,
                        onExpandedChange = { plus = it },
                        items = NewItems,
                        onItemClick = {},
                        modifier = Modifier.semantics { contentDescription = tr("新建") },
                    ) { Glyph(DemoIcons.PLUS, cs.onSurface) }
                }
            }
        }
        panel {
            DemoSection(tr("提示"), container = false, footer = tr("轻点星星收藏，长按星星展开提示气泡。")) {
                MasudTipCard(
                    tr("试试长按"),
                    visible = tipCard,
                    onDismiss = { tipCard = false },
                    message = tr("长按照片可以预览，再往上拖出菜单。"),
                    icon = { Glyph(DemoIcons.STAR, cs.primary, size = 26) },
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MasudTipPopover(
                        tr("收藏"),
                        visible = tipPopover,
                        onVisibleChange = { tipPopover = it },
                        modifier = Modifier.semantics { contentDescription = tr("收藏") },
                        message = tr("点星星把它加到收藏，下次在首页就能找到。"),
                        icon = { Glyph(DemoIcons.HEART, cs.primary, size = 26) },
                        onClick = { starred = !starred },
                    ) { Glyph(DemoIcons.STAR, if (starred) cs.primary else cs.onSurface) }
                    MasudButton({
                        tipCard = true
                        tipPopover = true
                    }, style = MasudButtonStyle.Text) { Text(tr("重新显示提示")) }
                }
            }
        }
        panel {
            DemoSection(
                tr("工具提示"),
                container = false,
                footer = tr(
                    "长按按钮，或把鼠标停在上面。",
                    "Long-press a button or hover over it.",
                    "Mantén pulsado un botón o coloca el cursor encima.",
                ),
            ) { TooltipButtons() }
        }
    }
}

@Composable
private fun TooltipButtons() {
    MasudButtonGroup {
        for ((icon, label) in listOf("undo-2" to tr("撤销", "Undo", "Deshacer"), "redo-2" to tr("重做", "Redo", "Rehacer"))) {
            MasudTooltip(label) {
                MasudIconButton(onClick = {}) { MasudLucideIcon(icon, contentDescription = label) }
            }
        }
    }
}

private val NewItems get() = persistentListOf(MasudItem(tr("新建文稿")), MasudItem(tr("扫描文稿")), MasudItem(tr("从文件导入")))
