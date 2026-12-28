// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:modifier-missing-check")

package ui.masud.starter

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.MasudDialogDismissReason
import ui.masud.basic.MasudSheet
import ui.masud.basic.MasudSheetContent
import ui.masud.basic.MasudSheetHeader
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudTabItem
import ui.masud.basic.Text
import ui.masud.basic.rememberMasudSheetState
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListInputRow
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLargeTitleScaffold
import ui.masud.navigation.MasudTabScaffold
import ui.masud.theme.ColorSchemeMode
import ui.masud.theme.MasudTheme
import ui.masud.theme.ThemeController
import ui.masud.theme.masudGlassMaterials

// 组件文档开头的最小用法。文档里的片段取自 snippet 标记之间，由 check_docs.py 核对是否一致。

// snippet: playback
@Composable
fun PlaybackScreen() {
    var autoplay by rememberSaveable { mutableStateOf(false) }

    MasudLargeTitleScaffold(title = "播放") {
        MasudListSection {
            MasudListRow(
                title = "自动播放下一集",
                trailing = { MasudSwitch(checked = autoplay, onCheckedChange = { autoplay = it }) },
            )
        }
    }
}
// end snippet

@Composable
internal fun ButtonSnippet(save: () -> Unit) {
    // snippet: button
    MasudButton(onClick = { save() }) {
        Text("保存音轨")
    }
    // end snippet
}

@Composable
internal fun ListSnippet(openWifi: () -> Unit) {
    // snippet: list-section
    var bluetooth by remember { mutableStateOf(true) }

    MasudListSection(header = "网络") {
        MasudListRow(title = "无线局域网", value = "已连接", chevron = true, onClick = { openWifi() })
        MasudListRow(
            title = "蓝牙",
            trailing = { MasudSwitch(checked = bluetooth, onCheckedChange = { bluetooth = it }) },
        )
    }
    // end snippet
}

@Composable
internal fun ListInputSnippet() {
    // snippet: list-input
    var port by rememberSaveable { mutableIntStateOf(7890) }

    MasudListSection {
        MasudListInputRow(
            title = "端口",
            value = port.toString(),
            onConfirm = { port = it.toInt() },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            inputFilter = { it.filter(Char::isDigit) },
            validate = { if (it.toIntOrNull() in 1..65535) null else "请输入 1 到 65535" },
        )
    }
    // end snippet
}

@Composable
internal fun DialogDismissSnippet(save: () -> Unit, discard: () -> Unit, keepEditing: () -> Unit) {
    // snippet: dialog-dismiss
    var asking by remember { mutableStateOf(true) }

    MasudDialog(
        visible = asking,
        title = "保存这篇草稿？",
        actions = persistentListOf(
            MasudDialogAction("不保存", MasudDialogActionRole.Destructive) { discard() },
            MasudDialogAction("保存", MasudDialogActionRole.Primary) { save() },
        ),
        onDismiss = { reason ->
            asking = false
            if (reason != MasudDialogDismissReason.Action) keepEditing()
        },
        dismissOnOutsideTap = true,
    )
    // end snippet
}

@Composable
internal fun SheetSnippet() {
    // snippet: sheet
    val sheet = rememberMasudSheetState()

    MasudButton(onClick = { sheet.show() }) {
        Text("打开面板")
    }
    MasudSheet(state = sheet) {
        MasudSheetHeader(title = "面板标题")
        MasudSheetContent {
            Text("面板内容")
        }
    }
    // end snippet
}

// snippet: large-title
@Composable
fun LibraryScreen(albums: List<String>, onOpen: (String) -> Unit) {
    // 根页面用大标题。点进去的页面换成 MasudCompactTitleScaffold，参数一样
    MasudLargeTitleScaffold(title = "专辑") {
        MasudListSection {
            albums.forEach { album ->
                MasudListRow(title = album, chevron = true, onClick = { onOpen(album) })
            }
        }
    }
}
// end snippet

@Composable
internal fun TabSnippet(home: @Composable () -> Unit, settings: @Composable () -> Unit) {
    // snippet: tabs
    val tabs = remember {
        persistentListOf(
            MasudTabItem("首页") { tint -> MasudLucideIcon("house", tint = tint) },
            MasudTabItem("设置") { tint -> MasudLucideIcon("settings", tint = tint) },
        )
    }

    MasudTabScaffold(items = tabs) { index ->
        if (index == 0) home() else settings()
    }
    // end snippet
}

@Composable
internal fun ThemeColorSnippet() {
    // snippet: theme-color
    val controller = remember { ThemeController(ColorSchemeMode.System, keyColor = Color(0xFF3F7D58)) }

    MasudTheme(controller = controller) {
        NotesScreen(notes = emptyList(), onOpen = {})
    }
    // end snippet
}

@Composable
internal fun ThemeGlassSnippet() {
    // snippet: theme-glass
    MasudTheme(materials = masudGlassMaterials()) {
        NotesScreen(notes = emptyList(), onOpen = {})
    }
    // end snippet
}
