// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.MasudLogView
import ui.masud.basic.MasudSwitch
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.tr
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection

/** 归档文件的校验记录。 */
@Composable
fun LogViewPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var count by rememberSaveable { mutableIntStateOf(32) }
    var follow by rememberSaveable { mutableStateOf(true) }
    val state = rememberLazyListState()
    val lines = remember(count) {
        ((count - 199).coerceAtLeast(1)..count).map { index ->
            val file = index.toString().padStart(4, '0')
            val result = if (index % 13 == 0) "CRC ERROR" else "OK"
            "archive/part-$file.zip  $result"
        }.toImmutableList()
    }
    DemoPanelsPage(
        entry,
        modifier,
        actions = {
            MasudBarIconButton(onClick = { count++ }, navId = "appendLog", contentKey = "plus") {
                MasudLucideIcon("plus", contentDescription = tr("追加日志", "Append entry", "Añadir registro"))
            }
        },
    ) {
        panel {
            MasudLogView(lines = lines, state = state, followTail = follow)
        }
        panel {
            MasudListSection {
                MasudListRow(
                    title = tr("跟随末尾", "Follow new entries", "Seguir registros nuevos"),
                    trailing = { MasudSwitch(follow, { follow = it }) },
                )
            }
        }
    }
}
