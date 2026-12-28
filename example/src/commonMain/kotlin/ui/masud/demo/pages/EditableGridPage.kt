// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.catalog
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.Glyph
import ui.masud.demo.tr
import ui.masud.effect.content.MasudMorphIcon
import ui.masud.list.MasudEditableGrid
import ui.masud.list.MasudEditableGridDefaults
import ui.masud.list.MasudGridActionLabels
import ui.masud.list.MasudListDefaults
import ui.masud.navigation.MasudNavigator
import ui.masud.navigation.masudNavSource
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

private val ToolIds = listOf(
    "calendar", "color", "loading", "chart", "icons", "log-view", "picker", "toast", "shapes", "browser", "share-sheet",
)
private const val ToolIconSize = 28

@Composable
fun EditableGridPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val list = rememberLazyListState()
    val navigator = MasudNavigator.current
    var editing by rememberSaveable { mutableStateOf(false) }
    var order by rememberSaveable { mutableStateOf(ToolIds.toTypedArray()) }
    var spans by rememberSaveable { mutableStateOf(IntArray(ToolIds.size) { if (it == 0) 2 else 1 }) }
    DemoPage(
        entry,
        modifier,
        list = list,
        actions = {
            val label = if (editing) tr("完成", "Done", "Listo") else tr("整理工具", "Organize tools", "Organizar herramientas")
            val icon = if (editing) DemoIcons.CHECK else DemoIcons.EDIT
            MasudBarIconButton(
                onClick = { editing = !editing },
                modifier = Modifier.semantics { contentDescription = label },
                navId = "edit-tools",
                contentKey = icon,
            ) {
                MasudMorphIcon(icon.vector())
            }
        },
    ) {
        item(key = "tools") {
            val tools = order.map { id -> catalog.first { it.id == id } }.toImmutableList()
            val lineHeight = MasudTheme.textStyles.body.lineHeight
            val defaultHeight = MasudEditableGridDefaults.RowHeight
            val rowHeight = with(LocalDensity.current) {
                if (lineHeight.isSp) {
                    val content = ToolIconSize.dp + lineHeight.toDp() * 2
                    maxOf(defaultHeight, content + MasudDefaults.PageHorizontalPadding * 2)
                } else {
                    defaultHeight
                }
            }
            val labels = MasudGridActionLabels(
                tr("向前移动", "Move earlier", "Mover antes"),
                tr("向后移动", "Move later", "Mover después"),
                tr("加宽一列", "Widen by one column", "Ampliar una columna"),
                tr("缩窄一列", "Narrow by one column", "Reducir una columna"),
            )
            MasudEditableGrid(
                items = tools,
                key = { it.id },
                onMove = { from, to -> order = order.toMutableList().apply { add(to, removeAt(from)) }.toTypedArray() },
                editing = editing,
                span = { spans[ToolIds.indexOf(it.id)] },
                onSpanChange = { tool, span ->
                    spans = spans.copyOf().apply { this[ToolIds.indexOf(tool.id)] = span }
                },
                onItemClick = if (editing) null else ({ tool -> navigator?.push(tool.id, from = "tool-${tool.id}") }),
                scrollState = list,
                rowHeight = rowHeight,
                actionLabels = labels,
            ) { tool, _ ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .masudNavSource("tool-${tool.id}", MasudListDefaults.SectionCorner, MasudDefaults.groupedContainer())
                        .padding(MasudDefaults.PageHorizontalPadding),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Glyph(tool.glyph, MasudTheme.colorScheme.primary, size = ToolIconSize)
                    Text(
                        tool.title,
                        modifier = Modifier.padding(end = 20.dp),
                        style = MasudTheme.textStyles.body,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}
