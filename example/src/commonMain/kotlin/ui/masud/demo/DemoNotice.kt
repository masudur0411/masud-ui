// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudCheckbox
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.Text
import ui.masud.theme.MasudTheme
import ui.masud.utils.rememberMasudHaptics

/** 每次启动弹一次的演示应用提示；按住才能关闭，引导盖着时不弹。 */
@Composable
internal fun DemoNotice(appearance: DemoAppearance, visible: Boolean, onCloseNotice: () -> Unit) {
    var dontShow by rememberSaveable { mutableStateOf(false) }
    val haptics = rememberMasudHaptics()
    MasudDialog(
        visible = visible,
        onDismissRequest = {
            onCloseNotice()
            if (dontShow) appearance.hideNotice = true
        },
        title = tr("这是一个演示应用"),
        message = tr("Masud 仍在开发中，部分页面可能卡顿或显示异常。"),
        actions = persistentListOf(MasudDialogAction(tr("按住关闭"), MasudDialogActionRole.Primary, holdToConfirm = true)),
        dismissOnBack = false,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .toggleable(dontShow, role = Role.Checkbox, interactionSource = null, indication = null) {
                    haptics.tick()
                    dontShow = it
                },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudCheckbox(dontShow, onCheckedChange = null)
            Text(tr("不再提示"), style = MasudTheme.textStyles.body, color = MasudTheme.colorScheme.onSurface)
        }
    }
}
