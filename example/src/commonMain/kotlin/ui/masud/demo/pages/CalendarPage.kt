// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.dayCount
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.picker.MasudCalendar
import ui.masud.picker.MasudDate
import ui.masud.picker.MasudDateFieldDefaults
import ui.masud.picker.MasudDateSelection
import ui.masud.theme.MasudTheme

/** 日历：选一天、选一段、点年月切到滚筒 */
@Composable
fun CalendarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val formatDate = MasudDateFieldDefaults.dateFormatter()
    var single by rememberSaveable(stateSaver = SelectionSaver) {
        mutableStateOf<MasudDateSelection>(MasudDateSelection.Single(MasudDate(2026, 10, 17)))
    }
    var range by rememberSaveable(stateSaver = SelectionSaver) {
        mutableStateOf<MasudDateSelection>(MasudDateSelection.Range(MasudDate(2026, 10, 7), MasudDate(2026, 10, 20)))
    }

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("选一天"), footer = tr("左右滑动或点箭头翻月；点顶上的年月切到滚筒。")) {
                MasudCalendar(single, {
                    single = it
                }, Modifier.fillMaxWidth().semantics { contentDescription = tr("单选日历") })
            }
        }
        panel {
            DemoSection(tr("选一段")) {
                MasudCalendar(range, {
                    range = it
                }, Modifier.fillMaxWidth().semantics { contentDescription = tr("范围日历") })
                val r = range as MasudDateSelection.Range
                val start = r.start
                val end = r.end
                val text = when {
                    start == null -> tr("范围：还没选")

                    end == null -> {
                        val from = formatDate(start)
                        tr("范围：从 $from 开始，再点终点", "Starting $from. Select an end date.", "Desde $from. Selecciona la fecha final.")
                    }

                    else -> {
                        val from = formatDate(start)
                        val to = formatDate(end)
                        val days = (end.epochDay - start.epochDay + 1).toInt()
                        val duration = dayCount(days)
                        tr("范围：$from 到 $to（$duration）", "Range: $from to $to ($duration)", "Del $from al $to ($duration)")
                    }
                }
                MasudBlurText(text, style = MasudTheme.textStyles.subhead, color = cs.onSurfaceVariant)
            }
        }
    }
}

private val SelectionSaver = listSaver<MasudDateSelection, Long?>(
    save = { selection ->
        when (selection) {
            is MasudDateSelection.Single -> listOf(selection.date?.epochDay)
            is MasudDateSelection.Range -> listOf(selection.start?.epochDay, selection.end?.epochDay)
        }
    },
    restore = { days ->
        val start = days.first()?.let { MasudDate.ofEpochDay(it) }
        if (days.size == 1) MasudDateSelection.Single(start) else MasudDateSelection.Range(start, days[1]?.let { MasudDate.ofEpochDay(it) })
    },
)
