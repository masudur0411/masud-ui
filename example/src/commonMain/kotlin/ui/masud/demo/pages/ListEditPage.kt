// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudBarButton
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.MasudBottomToolbar
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudEmptyState
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudBlurVisibility
import ui.masud.list.MasudListCard
import ui.masud.list.MasudListEditState
import ui.masud.list.MasudSelectableRow
import ui.masud.list.rememberMasudListEditState
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

private val DefaultEditNotes get() = listOf(tr("购物清单"), tr("会议纪要"), tr("旅行计划"), tr("读书笔记"), tr("灵感"))

/** 列表编辑：编辑状态下多选，底部批量工具栏 */
@Composable
fun ListEditPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val selection = rememberMasudListEditState()
    val edit = rememberSaveable(
        saver = listSaver<MasudListEditState, Any>(
            save = { listOf(it.editing) + it.selected },
            restore = { saved ->
                selection.apply {
                    editing = saved.first() as Boolean
                    selectAll(saved.drop(1))
                }
            },
        ),
    ) { selection }
    val notes = rememberDemoList { DefaultEditNotes }
    LaunchedEffect(notes.isEmpty()) {
        if (notes.isEmpty() && edit.editing) {
            edit.editing = false
            edit.clear()
        }
    }
    Box(modifier.fillMaxSize()) {
        DemoPage(
            entry,
            actions = {
                MasudBarButton(
                    if (edit.editing) tr("完成") else tr("编辑"),
                    onClick = {
                        edit.editing = !edit.editing
                        if (!edit.editing) edit.clear()
                    },
                    enabled = notes.isNotEmpty(),
                )
            },
        ) {
            demoItem {
                MasudBlurCrossfade(notes.isEmpty()) { empty ->
                    if (empty) {
                        MasudEmptyState(
                            tr("没有笔记"),
                            Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            message = tr("示例笔记已全部删除。"),
                            icon = { Glyph(DemoIcons.NOTE, cs.onSurfaceVariant, size = 48) },
                            action = {
                                MasudButton({ notes.addAll(DefaultEditNotes) }, style = MasudButtonStyle.Tonal) { Text(tr("恢复示例")) }
                            },
                        )
                    } else {
                        Column {
                            MasudListCard {
                                notes.forEach { n -> MasudSelectableRow(edit, n, n, subtitle = tr("昨天"), onClick = {}) }
                            }
                        }
                    }
                }
            }
            // 给底部工具栏留出位置
            demoItem {
                Spacer(Modifier.height(72.dp))
            }
        }
        val allSelected = notes.isNotEmpty() && edit.selected.size == notes.size
        MasudBlurVisibility(edit.editing, Modifier.align(Alignment.BottomCenter)) {
            MasudBottomToolbar {
                MasudBarButton(
                    if (allSelected) tr("全不选") else tr("全选"),
                    onClick = { if (allSelected) edit.clear() else edit.selectAll(notes.toList()) },
                    enabled = notes.isNotEmpty(),
                )
                Spacer(Modifier.weight(1f))
                MasudBlurText(
                    tr("已选 ${edit.selected.size} 项", "${edit.selected.size} selected", "Selección: ${edit.selected.size}"),
                    style = MasudTheme.textStyles.subhead,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                MasudBarIconButton(
                    {
                        notes.removeAll(edit.selected.toSet())
                        edit.clear()
                    },
                    Modifier.semantics { contentDescription = tr("删除所选") },
                    enabled = edit.selected.isNotEmpty(),
                ) {
                    Glyph(
                        DemoIcons.TRASH,
                        if (edit.selected.isNotEmpty()) cs.error else cs.onSurface.copy(alpha = MasudDefaults.DisabledAlpha),
                    )
                }
            }
        }
    }
}
