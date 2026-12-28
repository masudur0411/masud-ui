// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlinx.collections.immutable.persistentListOf
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.tr
import ui.masud.list.MasudListPickerRow
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.picker.MasudDate
import ui.masud.picker.MasudDateField
import ui.masud.picker.MasudDatePicker
import ui.masud.picker.MasudDurationPicker
import ui.masud.picker.MasudTime
import ui.masud.picker.MasudTimeField
import ui.masud.picker.MasudTimePicker
import ui.masud.picker.MasudWheelPicker
import ui.masud.picker.MasudWheelPickerGroup

/** 滚筒与时间日期：通用滚筒、时间 / 日期 / 时长滚筒、表单里的紧凑日期和菜单式选择 */
@Composable
fun PickerPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var fruit by rememberSaveable { mutableIntStateOf(2) }
    var size by rememberSaveable { mutableIntStateOf(1) }
    var tone by rememberSaveable { mutableIntStateOf(0) }
    var time by rememberSaveable(stateSaver = TimeSaver) { mutableStateOf(MasudTime(14, 30)) }
    var date by rememberSaveable(stateSaver = DateSaver) { mutableStateOf(MasudDate(2026, 1, 31)) }
    var duration by rememberSaveable { mutableLongStateOf(5100L) }
    var fieldDate by rememberSaveable(stateSaver = DateSaver) { mutableStateOf(MasudDate(2026, 10, 17)) }
    var fieldTime by rememberSaveable(stateSaver = TimeSaver) { mutableStateOf(MasudTime(9, 0)) }
    var repeat by rememberSaveable { mutableIntStateOf(0) }

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("滚筒")) {
                MasudWheelPicker(
                    Fruits,
                    fruit,
                    { fruit = it },
                    Modifier.fillMaxWidth().semantics { contentDescription = tr("水果滚筒") },
                )
                MasudWheelPickerGroup(Modifier.fillMaxWidth()) {
                    MasudWheelPicker(Sizes, size, { size = it }, Modifier.weight(1f))
                    MasudWheelPicker(Tones, tone, { tone = it }, Modifier.weight(1.4f))
                }
            }
        }
        panel {
            DemoSection(tr("日期和时间")) {
                MasudTimePicker(
                    time,
                    { time = it },
                    Modifier.fillMaxWidth().semantics { contentDescription = tr("时间滚筒") },
                )
                MasudDatePicker(date, { date = it }, Modifier.fillMaxWidth().semantics { contentDescription = tr("日期滚筒") })
                MasudDurationPicker(duration, { duration = it }, Modifier.fillMaxWidth())
            }
        }
        panel {
            MasudListSection(header = tr("表单里")) {
                MasudListRow(tr("日期"), trailing = { MasudDateField(fieldDate, { fieldDate = it }) })
                MasudListRow(tr("时间"), trailing = { MasudTimeField(fieldTime, { fieldTime = it }, minuteInterval = 5) })
                MasudListPickerRow(tr("重复"), Repeats, repeat, { repeat = it })
            }
        }
        panel { DateRangeFieldDemo() }
    }
}

private val DateSaver = Saver<MasudDate, Long>(save = { it.epochDay }, restore = { MasudDate.ofEpochDay(it) })
private val TimeSaver = Saver<MasudTime, IntArray>(
    save = { intArrayOf(it.hour, it.minute, it.second) },
    restore = { MasudTime(it[0], it[1], it[2]) },
)

private val Fruits get() = persistentListOf(tr("苹果"), tr("香蕉"), tr("樱桃"), tr("榴莲"), tr("葡萄"), tr("芒果"), tr("橙子"), tr("桃子"), tr("西瓜"))
private val Sizes get() = persistentListOf(tr("小"), tr("中"), tr("大"), tr("超大"))
private val Tones get() = persistentListOf(tr("午夜蓝"), tr("森林绿"), tr("珊瑚红"), tr("奶油白"), tr("石墨灰"), tr("薰衣草"))
private val Repeats get() = persistentListOf(tr("永不"), tr("每天"), tr("工作日"), tr("每周"), tr("每月"))
