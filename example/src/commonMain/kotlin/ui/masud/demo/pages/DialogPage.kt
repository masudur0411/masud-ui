// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudConfirmationDialog
import ui.masud.basic.MasudConfirmationDialogBox
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.MasudDialogDismissReason
import ui.masud.basic.MasudHoldButton
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoFooterSlot
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Tone
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.theme.MasudTheme

/** 对话框与确认：警告框、操作确认、长按确认按钮 */
@Composable
fun DialogPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    // 0 = 没开，1 = 两个按钮，2 = 三个按钮，3 = 一个按钮
    var open by rememberSaveable { mutableIntStateOf(0) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var draftOpen by rememberSaveable { mutableStateOf(false) }
    // 草稿的去向：0 = 还没选，1 = 已保存，2 = 已删除，3 = 继续编辑
    var draftResult by rememberSaveable { mutableIntStateOf(0) }
    val close = { open = 0 }

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("警告框"), container = false, footer = tr("按住按钮在按钮之间滑动，松手选中；用返回手势拖动关闭。")) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudButton(onClick = { open = 1 }) { Text(tr("删除笔记")) }
                    MasudButton(onClick = { open = 2 }, style = MasudButtonStyle.Tonal) { Text(tr("照片权限")) }
                    MasudButton(onClick = { open = 3 }, style = MasudButtonStyle.Tonal) { Text(tr("加入网络")) }
                }
            }
        }
        panel {
            DemoSection(tr("未保存的草稿", "Unsaved draft", "Borrador sin guardar"), container = false) {
                MasudButton(onClick = { draftOpen = true }, style = MasudButtonStyle.Tonal) {
                    Text(tr("关闭草稿", "Close draft", "Cerrar borrador"))
                }
                DemoFooterSlot(
                    when (draftResult) {
                        1 -> tr("草稿已保存", "Draft saved", "Borrador guardado")
                        2 -> tr("草稿已删除", "Draft deleted", "Borrador eliminado")
                        3 -> tr("继续编辑草稿", "Still editing the draft", "Sigues editando el borrador")
                        else -> null
                    },
                    inset = 0.dp,
                )
            }
        }
        panel {
            DemoSection(tr("操作确认"), container = false, footer = tr("按住「删除…」直接滑到选项上松手；点外面取消。")) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudConfirmationDialogBox(
                        expanded = confirm,
                        onExpandedChange = { confirm = it },
                        actions = persistentListOf(
                            MasudDialogAction(tr("删除照片"), MasudDialogActionRole.Destructive) {},
                            MasudDialogAction(tr("仅从相簿移除")) {},
                        ),
                        title = tr("这张照片会从所有设备上删除。"),
                    ) { Text(tr("删除…")) }
                    MasudButton({ sheet = true }, style = MasudButtonStyle.Tonal) { Text(tr("处理文稿")) }
                }
            }
        }
        panel {
            DemoSection(tr("长按确认"), container = false) {
                MasudHoldButton({}, Modifier.semantics { contentDescription = tr("按住删除") }) {
                    Text(tr("按住删除全部"))
                }
            }
        }
    }

    MasudDialog(
        visible = open == 1,
        onDismissRequest = close,
        title = tr("删除这条笔记？"),
        message = tr("「周末采购清单」会从所有设备上删除，删除后无法恢复。"),
        actions = persistentListOf(
            MasudDialogAction(tr("取消"), MasudDialogActionRole.Cancel) {},
            MasudDialogAction(tr("删除"), MasudDialogActionRole.Destructive) {},
        ),
    )
    MasudDialog(
        visible = open == 2,
        onDismissRequest = close,
        title = tr("允许「相机」访问你的照片？"),
        message = tr("用来保存你拍的照片，以及从相册里挑一张做头像。"),
        icon = { AppIcon(DemoIcons.CAMERA, Tone.Primary.tile(), 64.dp, corner = 16.dp) },
        actions = persistentListOf(
            MasudDialogAction(tr("允许完全访问"), MasudDialogActionRole.Primary) {},
            MasudDialogAction(tr("限制访问…")) {},
            MasudDialogAction(tr("不允许"), MasudDialogActionRole.Cancel) {},
        ),
    )
    MasudDialog(
        visible = open == 3,
        onDismissRequest = close,
        title = tr("已加入网络"),
        message = tr("下次在范围内会自动连接「HONOR-1059」。"),
        actions = persistentListOf(MasudDialogAction(tr("好"), MasudDialogActionRole.Primary) {}),
    )
    MasudDialog(
        visible = draftOpen,
        title = tr("保存这篇草稿？", "Save this draft?", "¿Guardar este borrador?"),
        actions = persistentListOf(
            MasudDialogAction(tr("不保存", "Don't save", "No guardar"), MasudDialogActionRole.Destructive) { draftResult = 2 },
            MasudDialogAction(tr("保存", "Save", "Guardar"), MasudDialogActionRole.Primary) { draftResult = 1 },
        ),
        onDismiss = { reason ->
            draftOpen = false
            if (reason != MasudDialogDismissReason.Action) draftResult = 3
        },
        dismissOnOutsideTap = true,
    )
    MasudConfirmationDialog(
        visible = sheet,
        onDismissRequest = { sheet = false },
        actions = persistentListOf(
            MasudDialogAction(tr("存储到文件")) {},
            MasudDialogAction(tr("拷贝链接")) {},
            MasudDialogAction(tr("删除"), MasudDialogActionRole.Destructive) {},
            MasudDialogAction(tr("取消"), MasudDialogActionRole.Cancel) {},
        ),
        title = tr("要怎么处理这个文稿？"),
    )
}
