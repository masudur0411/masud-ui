// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudIconButton
import ui.masud.basic.MasudTextField
import ui.masud.basic.MasudTextFieldDefaults
import ui.masud.basic.Text
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudTheme

/** iMessage 式输入栏，文字输入页和侧边栏聊天页共用；[onSend] 收到去掉首尾空白的文字。 */
@Composable
internal fun DemoComposerRow(placeholder: String, onSend: (String) -> Unit, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    var msg by rememberSaveable { mutableStateOf("") }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // 默认尺寸等于输入框高度，两者同一条中线
        MasudIconButton(
            onClick = {},
            modifier = Modifier.semantics { contentDescription = tr("添加附件", "Add attachment", "Añadir un archivo adjunto") },
        ) { Glyph(DemoIcons.PLUS, cs.onSurface, size = 22) }
        MasudTextField(
            msg,
            { msg = it },
            Modifier.weight(1f),
            placeholder = placeholder,
            singleLine = false,
            maxLines = 5,
            clearButton = false,
            trailing = {
                MasudBlurCrossfade(msg.isNotBlank()) { canSend ->
                    if (canSend) {
                        MasudIconButton(
                            onClick = {
                                onSend(msg.trim())
                                msg = ""
                            },
                            modifier = Modifier.semantics { contentDescription = tr("发送消息", "Send message", "Enviar mensaje") },
                            size = MasudTextFieldDefaults.TrailingButtonSize,
                            style = MasudButtonStyle.Filled,
                            colors = MasudButtonDefaults.colors(MasudButtonStyle.Filled),
                        ) { Glyph(DemoIcons.ARROW_UP, cs.onPrimary, size = 18) }
                    } else {
                        Box(Modifier.size(MasudTextFieldDefaults.TrailingButtonSize), contentAlignment = Alignment.Center) {
                            Glyph(DemoIcons.MIC, cs.onSurfaceVariant, size = 22)
                        }
                    }
                }
            },
        )
    }
}

/** 聊天气泡：自己发的靠右加气泡，对方直接铺在页面上 */
@Composable
internal fun DemoChatBubble(mine: Boolean, text: String) {
    val cs = MasudTheme.colorScheme
    Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        if (mine) {
            Box(
                Modifier
                    .widthIn(max = 280.dp)
                    .background(cs.primary, MasudRoundedRectangle(18.dp))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) { Text(text, style = MasudTheme.textStyles.body, color = cs.onPrimary) }
        } else {
            Text(text, Modifier.padding(horizontal = 2.dp, vertical = 4.dp), style = MasudTheme.textStyles.body, color = cs.onSurface)
        }
    }
}
