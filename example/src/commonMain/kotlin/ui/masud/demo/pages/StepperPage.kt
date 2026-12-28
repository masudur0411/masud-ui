// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ui.masud.basic.MasudIntField
import ui.masud.basic.MasudStepper
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.demoItem
import ui.masud.demo.tr
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.list.MasudListSectionHeader

/** 步进器和整数输入框 */
@Composable
fun StepperPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var copies by rememberSaveable { mutableIntStateOf(1) }
    var guests by rememberSaveable { mutableIntStateOf(2) }
    var drinks by rememberSaveable { mutableIntStateOf(3) }
    var minutes by rememberSaveable { mutableIntStateOf(25) }

    DemoPage(entry, modifier) {
        demoItem {
            MasudListSection(header = tr("打印与出行", "Print and travel", "Impresión y viaje")) {
                MasudListRow(tr("打印份数"), trailing = { MasudStepper(copies, { copies = it }, range = 1..99) })
                MasudListRow(tr("同行人数"), subtitle = tr("最多 8 人"), trailing = { MasudStepper(guests, { guests = it }, range = 0..8) })
                MasudListRow(
                    tr("专注时长"),
                    subtitle = tr("每次 5 分钟"),
                    trailing = {
                        MasudStepper(minutes, { minutes = it }, range = 5..180, step = 5, format = { tr("$it 分钟", "$it min", "$it min") })
                    },
                )
            }
        }
        demoItem {
            Column {
                MasudListSectionHeader(tr("直接输入", "Type a number", "Escribir un número"))
                MasudIntField(
                    value = drinks,
                    onValueChange = { drinks = it },
                    valueRange = 1..99,
                    rangeError = tr("杯数应为 1 到 99", "Choose 1 to 99 drinks", "Elige entre 1 y 99 bebidas"),
                )
            }
        }
    }
}
