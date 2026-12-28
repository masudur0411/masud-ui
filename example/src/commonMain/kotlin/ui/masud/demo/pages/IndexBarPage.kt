// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoFooterSlot
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.tr
import ui.masud.effect.mask.masudScrollFadeMask
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.effect.overscroll.masudContainedScroll
import ui.masud.effect.overscroll.rememberMasudOverscrollEffect
import ui.masud.list.MasudIndexBar
import ui.masud.list.MasudIndexBarDefaults
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSectionHeader
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

/** 字母索引：通讯录右边的索引条，按住滑动跳到对应字母 */
@Composable
fun IndexBarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var letter by rememberSaveable { mutableStateOf("") }
    DemoPage(entry, modifier) {
        demoItem {
            Column {
                MasudListSectionHeader(tr("通讯录"))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(demoPreviewHeight(420.dp))
                        .clip(MasudTheme.shapes.extraLarge)
                        .background(MasudDefaults.groupedContainer()),
                ) {
                    val overscroll = rememberMasudOverscrollEffect()
                    LazyColumn(
                        Modifier
                            .masudScrollFadeMask(listState)
                            .masudContainedScroll(overscroll),
                        state = listState,
                        overscrollEffect = overscroll,
                        flingBehavior = MasudScrollDefaults.flingBehavior(),
                        contentPadding = PaddingValues(end = MasudIndexBarDefaults.Width),
                    ) {
                        Contacts.forEach { (l, names) ->
                            item(key = "h-$l") {
                                Text(
                                    l,
                                    style = MasudTheme.textStyles.footnote,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(start = MasudListDefaults.TextRowPadding, top = 12.dp, bottom = 4.dp),
                                )
                            }
                            names.forEach { name -> item(key = name) { MasudListRow(name) } }
                        }
                    }
                    MasudIndexBar(
                        Letters,
                        onSelect = { i ->
                            letter = Letters[i]
                            val target = headerIndex(Letters[i])
                            if (target >= 0) scope.launch { listState.scrollToItem(target) }
                        },
                        modifier = Modifier.align(Alignment.CenterEnd),
                    )
                }
                DemoFooterSlot(
                    if (letter.isEmpty()) {
                        tr(
                            tr("按住右边的字母上下滑动。"),
                        )
                    } else {
                        tr("已跳到 $letter。", "Jumped to $letter.", "Se ha seleccionado la letra $letter.")
                    },
                )
            }
        }
    }
}

private val Letters get() = persistentListOf("A", "B", "C", "D", "F", "G", "H", "J", "L", "M", "S", "W", "X", "Z")

private val Contacts: List<Pair<String, List<String>>> get() = listOf(
    "A" to listOf("Alice", tr("安然")),
    "B" to listOf(tr("白露"), "Bob", tr("包子")),
    "C" to listOf(tr("陈晨"), "Chloe", tr("程一")),
    "D" to listOf(tr("戴维"), tr("丁香")),
    "F" to listOf(tr("方圆"), "Frank"),
    "G" to listOf(tr("高远"), "Grace", tr("顾青")),
    "H" to listOf(tr("何夕"), tr("黄河")),
    "J" to listOf(tr("江南"), "Jack"),
    "L" to listOf(tr("李明"), tr("林夕"), tr("刘洋"), "Lucy"),
    "M" to listOf(tr("马克"), "Mia"),
    "S" to listOf(tr("孙悟"), "Sam", tr("沈星")),
    "W" to listOf(tr("王五"), tr("吴桐"), tr("魏然")),
    "X" to listOf(tr("徐风"), tr("夏至")),
    "Z" to listOf(tr("张三"), tr("赵四"), tr("周舟"), "Zoe"),
)

private fun headerIndex(letter: String): Int {
    var i = 0
    for ((l, names) in Contacts) {
        if (l == letter) return i
        i += 1 + names.size
    }
    return -1
}
