// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ui.masud.demo.tr
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.picker.MasudDate
import ui.masud.picker.MasudDateRangeField

/** 选一段日期：已有日期的住宿，和可以清除的请假 */
@Composable
internal fun DateRangeFieldDemo() {
    var checkIn by rememberSaveable { mutableStateOf(MasudDate(2026, 12, 24).epochDay) }
    var checkOut by rememberSaveable { mutableStateOf(MasudDate(2026, 12, 28).epochDay) }
    var leaveFrom by rememberSaveable { mutableStateOf<Long?>(null) }
    var leaveTo by rememberSaveable { mutableStateOf<Long?>(null) }

    MasudListSection(header = tr("一段日期", "Date range", "Intervalo de fechas")) {
        MasudListRow(
            tr("住宿", "Stay", "Estancia"),
            trailing = {
                MasudDateRangeField(
                    start = MasudDate.ofEpochDay(checkIn),
                    end = MasudDate.ofEpochDay(checkOut),
                    onRangeChange = { start, end ->
                        checkIn = start.epochDay
                        checkOut = end.epochDay
                    },
                    endPlaceholder = tr("离开", "Check-out", "Salida"),
                )
            },
        )
        MasudListRow(
            tr("请假", "Leave", "Permiso"),
            trailing = {
                MasudDateRangeField(
                    start = leaveFrom?.let { MasudDate.ofEpochDay(it) },
                    end = leaveTo?.let { MasudDate.ofEpochDay(it) },
                    onRangeChange = { start, end ->
                        leaveFrom = start.epochDay
                        leaveTo = end.epochDay
                    },
                    placeholder = tr("选择日期", "Select dates", "Elegir fechas"),
                    endPlaceholder = tr("最后一天", "Last day", "Último día"),
                    onClear = {
                        leaveFrom = null
                        leaveTo = null
                    },
                )
            },
        )
    }
}
