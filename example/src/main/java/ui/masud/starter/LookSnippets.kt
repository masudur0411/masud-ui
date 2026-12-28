// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.starter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ui.masud.basic.MasudButton
import ui.masud.basic.Text
import ui.masud.ios.Ios
import ui.masud.m3.M3ControlStyle
import ui.masud.m3.Material
import ui.masud.theme.MasudListStyle
import ui.masud.theme.MasudLookColors
import ui.masud.theme.MasudLookScope
import ui.masud.theme.MasudLooks
import ui.masud.theme.MasudTheme

// 「随心配」文档的例子。文档里的片段取自 snippet 标记之间，由 check_docs.py 核对是否一致。

@Composable
private fun App() = Unit

@Composable
private fun SettingsPreview() = Unit

@Composable
internal fun LookSnippet() {
    // snippet: look
    MasudTheme(look = MasudLooks.Ios) { App() }
    // end snippet
}

// snippet: look-customize
private val MyLook = MasudLooks.Ios.customize {
    colors = MasudLookColors.Wallpaper // 从壁纸取色
    lists = MasudListStyle.Separate // 列表每行分开
    controls = M3ControlStyle // Material 3 的开关、滑块和勾选框
    glass = null // 不用液态玻璃
}
// end snippet

@Composable
internal fun CustomLookSnippet() {
    MasudTheme(look = MyLook) { App() }
}

@Composable
internal fun SwitchLookSnippet() {
    // snippet: look-switch
    var look by remember { mutableStateOf(MasudLooks.Masud) }

    MasudTheme(look = look) {
        MasudButton(onClick = { look = MasudLooks.Ios }) { Text("换成 iOS") }
    }
    // end snippet
}

@Composable
internal fun LookScopeSnippet() {
    // snippet: look-scope
    MasudLookScope(MasudLooks.Material) { SettingsPreview() }
    // end snippet
}
