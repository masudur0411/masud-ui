// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:modifier-missing-check")

package ui.masud.starter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.MasudToastHost
import ui.masud.basic.Text
import ui.masud.basic.rememberMasudToastState
import ui.masud.effect.overscroll.ProvideMasudOverscroll
import ui.masud.list.MasudListRow
import ui.masud.list.masudListSection
import ui.masud.list.rows
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.navigation.MasudLazyLargeTitleScaffold
import ui.masud.navigation.MasudNavHost
import ui.masud.navigation.rememberMasudNavigator
import ui.masud.theme.MasudTheme
import ui.masud.utils.masudEnableEdgeToEdge

// 「快速开始」教程的完整代码。文档里的片段取自 snippet 标记之间，由 check_docs.py 核对是否一致。

// snippet: activity
class NotesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        masudEnableEdgeToEdge() // 写在 super.onCreate 前面
        super.onCreate(savedInstanceState)
        setContent { NotesApp() }
    }
}
// end snippet

// snippet: app
@Composable
fun NotesApp() {
    val notes = remember { mutableStateListOf("买牛奶", "给妈妈打电话", "周五交报告") }
    MasudTheme {
        val nav = rememberMasudNavigator("notes") // 第一页的名字
        val toast = rememberMasudToastState()
        ProvideMasudOverscroll {
            MasudNavHost(nav) { route ->
                if (route == "notes") {
                    NotesScreen(notes, onOpen = { note -> nav.push("note/$note") })
                } else {
                    val note = route.removePrefix("note/")
                    NoteScreen(
                        note = note,
                        onDelete = {
                            notes.remove(note)
                            nav.pop()
                            toast.show("已删除")
                        },
                    )
                }
            }
            MasudToastHost(toast) // 放在导航外面，返回上一页时提示不会消失
        }
    }
}
// end snippet

// snippet: list
@Composable
fun NotesScreen(notes: List<String>, onOpen: (String) -> Unit) {
    MasudLazyLargeTitleScaffold(title = "记事") {
        masudListSection(key = "notes") {
            rows(notes, key = { it }) { note ->
                MasudListRow(title = note, chevron = true, onClick = { onOpen(note) })
            }
        }
    }
}
// end snippet

// snippet: detail
@Composable
fun NoteScreen(note: String, onDelete: () -> Unit) {
    var asking by remember { mutableStateOf(false) }
    MasudLazyCompactTitleScaffold(
        title = "记事",
        navigationIcon = { MasudBackButton() },
    ) {
        item { Text(note, style = MasudTheme.textStyles.headlineSmall) }
        item {
            MasudButton(onClick = { asking = true }, style = MasudButtonStyle.Tonal) {
                Text("删除这条记事")
            }
        }
    }
    MasudDialog(
        visible = asking,
        onDismissRequest = { asking = false },
        title = "删除这条记事？",
        message = "删除后无法恢复。",
        actions = persistentListOf(
            MasudDialogAction("取消", MasudDialogActionRole.Cancel),
            MasudDialogAction("删除", MasudDialogActionRole.Destructive) { onDelete() },
        ),
    )
}
// end snippet
