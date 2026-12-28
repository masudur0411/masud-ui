// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudCodeField
import ui.masud.basic.MasudDialog
import ui.masud.basic.MasudDialogAction
import ui.masud.basic.MasudDialogActionRole
import ui.masud.basic.MasudDialogTextField
import ui.masud.basic.MasudInlineTextField
import ui.masud.basic.MasudListFormRow
import ui.masud.basic.MasudListTextFieldRow
import ui.masud.basic.MasudSearchBar
import ui.masud.basic.MasudSuggestionField
import ui.masud.basic.MasudTextField
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoChatBubble
import ui.masud.demo.common.DemoComposerRow
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudRoomVisibility
import ui.masud.list.MasudListSection
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudTheme

/** 文字输入 */
@Composable
fun TextInputPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    // 0 = 没开，1 = 新建文件夹，2 = Wi-Fi 密码
    var dialog by rememberSaveable { mutableIntStateOf(0) }
    var folder by rememberSaveable { mutableStateOf("") }
    var wifi by rememberSaveable { mutableStateOf("") }
    var dialogResult by rememberSaveable { mutableStateOf<String?>(null) }

    DemoPanelsPage(entry, modifier) {
        panel {
            InlineEditSection()
        }
        panel {
            FieldsSection()
        }
        panel {
            DemoSection(tr("多行与字数")) {
                var bio by rememberSaveable { mutableStateOf("") }
                MasudTextField(
                    bio,
                    { bio = it },
                    Modifier.fillMaxWidth(),
                    placeholder = tr("介绍一下自己"),
                    singleLine = false,
                    maxLines = 6,
                    maxLength = 80,
                    supportingText = tr("会显示在你的主页上"),
                )
            }
        }
        panel {
            FormSection()
        }
        panel {
            DemoSection(tr("对话框里的输入框"), footer = dialogResult) {
                MasudButton(
                    onClick = {
                        folder = ""
                        dialog = 1
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) { Text(tr("新建文件夹")) }
                MasudButton(
                    onClick = {
                        wifi = ""
                        dialog = 2
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    style = MasudButtonStyle.Tonal,
                ) { Text(tr("加入 Wi-Fi（密码）")) }
            }
        }
        panel {
            CodeSection()
        }
        panel {
            ComposerSection()
        }
        panel {
            DemoSection(tr("搜索栏")) {
                var q by rememberSaveable { mutableStateOf("") }
                MasudSearchBar(q, { q = it })
            }
        }
        panel {
            SuggestionSection()
        }
    }

    MasudDialog(
        visible = dialog == 1,
        onDismissRequest = { dialog = 0 },
        title = tr("新建文件夹"),
        message = tr("输入这个文件夹的名称。"),
        actions = persistentListOf(
            MasudDialogAction(tr("取消"), MasudDialogActionRole.Cancel) { dialogResult = tr("取消了新建") },
            MasudDialogAction(tr("存储"), MasudDialogActionRole.Primary, enabled = folder.isNotBlank()) {
                dialogResult = tr("已新建文件夹「${folder.trim()}」", "Created folder ${folder.trim()}", "Carpeta creada: ${folder.trim()}")
            },
        ),
    ) {
        MasudDialogTextField(
            folder,
            { folder = it },
            placeholder = tr("名称"),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
    }
    MasudDialog(
        visible = dialog == 2,
        onDismissRequest = { dialog = 0 },
        title = tr("输入「HONOR-1059」的密码"),
        actions = persistentListOf(
            MasudDialogAction(tr("取消"), MasudDialogActionRole.Cancel) { dialogResult = tr("没有加入") },
            MasudDialogAction(tr("加入"), MasudDialogActionRole.Primary, enabled = wifi.length >= 8) { dialogResult = tr("已加入「HONOR-1059」") },
        ),
    ) {
        MasudDialogTextField(wifi, { wifi = it }, placeholder = tr("密码（至少 8 位）"), secure = true)
    }
}

/** 边输入边给候选 */
@Composable
private fun SuggestionSection() {
    val drinks = listOf(
        tr("燕麦拿铁", "Oat latte", "Latte de avena"),
        tr("冰拿铁", "Iced latte", "Latte helado"),
        tr("美式咖啡", "Americano", "Café americano"),
        tr("冰美式", "Iced Americano", "Americano helado"),
        tr("桂花乌龙", "Osmanthus oolong", "Oolong de osmanto"),
        tr("柠檬红茶", "Lemon tea", "Té con limón"),
    )
    var query by rememberSaveable { mutableStateOf("") }
    val matches = drinks.filter { it.contains(query.trim(), ignoreCase = true) && it != query }.toImmutableList()
    DemoSection(tr("输入建议", "Suggestions", "Sugerencias")) {
        MasudSuggestionField(
            value = query,
            onValueChange = { query = it },
            suggestions = matches,
            placeholder = tr("搜索饮品", "Find a drink", "Buscar bebida"),
            onSuggestionSelect = { query = it },
            onSearch = { matches.firstOrNull()?.let { first -> query = first } },
            leading = { Glyph(DemoIcons.SEARCH, LocalContentColor.current) },
        )
    }
}

/** 原地更改：文件名、列表标题 */
@Composable
private fun InlineEditSection() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var name by rememberSaveable { mutableStateOf(tr("周末采购清单")) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf(tr("我的提醒")) }
    var editingTitle by rememberSaveable { mutableStateOf(false) }
    DemoSection(tr("原地更改")) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(DemoIcons.NOTE, Tone.Primary.tile(), 44.dp, corner = 12.dp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                MasudInlineTextField(name, { name = it }, editing, { editing = it }, style = ts.navTitle)
                Text(tr("12 KB，今天 09:41"), style = ts.footnote, color = cs.onSurfaceVariant, maxLines = 1)
            }
            MasudRoomVisibility(!editing) {
                MasudButton(
                    onClick = { editing = true },
                    style = MasudButtonStyle.Tonal,
                    minHeight = 34.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
                ) { Text(tr("重命名"), style = ts.subhead) }
            }
        }
        MasudInlineTextField(
            title,
            { title = it },
            editingTitle,
            { editingTitle = it },
            modifier = Modifier.padding(horizontal = 4.dp),
            style = ts.largeTitle,
            color = cs.primary,
        )
    }
}

/** 普通输入框：图标、清除、校验、密码 */
@Composable
private fun FieldsSection() {
    val cs = MasudTheme.colorScheme
    var nick by rememberSaveable { mutableStateOf("") }
    var mail by rememberSaveable { mutableStateOf("") }
    var editingMail by remember { mutableStateOf(false) }
    var pwd by rememberSaveable { mutableStateOf("") }
    var pwdError by rememberSaveable { mutableStateOf<String?>(null) }
    var attempts by rememberSaveable { mutableIntStateOf(0) }
    var signedIn by rememberSaveable { mutableStateOf(false) }
    val missingAt = mail.isNotEmpty() && '@' !in mail
    DemoSection(tr("输入框"), footer = tr("正确密码是 masud。")) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MasudTextField(
                nick,
                { nick = it },
                Modifier.fillMaxWidth(),
                placeholder = tr("昵称"),
                leading = { Glyph(DemoIcons.USER, cs.onSurfaceVariant, size = 20) },
            )
            MasudTextField(
                mail,
                {
                    mail = it
                    signedIn = false
                },
                Modifier.fillMaxWidth(),
                placeholder = tr("邮箱"),
                error = if (missingAt && !editingMail) tr("邮箱里少了 @") else null,
                leading = { Glyph(DemoIcons.LINK, cs.onSurfaceVariant, size = 20) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onFocusChange = { editingMail = it },
            )
            MasudTextField(
                pwd,
                {
                    pwd = it
                    pwdError = null
                    signedIn = false
                },
                Modifier.fillMaxWidth(),
                placeholder = tr("密码"),
                secure = true,
                error = pwdError,
                shakeTrigger = attempts,
                leading = { Glyph(DemoIcons.LOCK, cs.onSurfaceVariant, size = 20) },
            )
            MasudButton(
                onClick = {
                    if (pwd == "masud") {
                        signedIn = true
                        pwdError = null
                    } else {
                        pwdError = tr("密码不对，再试一次")
                        attempts++
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally),
                enabled = pwd.isNotEmpty() && !missingAt,
            ) { MasudBlurText(if (signedIn) tr("已登录") else tr("登录")) }
        }
    }
}

/** 设置式表单 */
@Composable
private fun FormSection() {
    var first by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var mail by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var birthday by rememberSaveable { mutableStateOf<String?>(tr("3月14日")) }
    MasudListSection(header = tr("表单")) {
        MasudListTextFieldRow(first, { first = it }, label = tr("姓名"), placeholder = tr("必填"))
        MasudListTextFieldRow(
            phone,
            { phone = it },
            label = tr("电话"),
            placeholder = tr("手机号"),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )
        MasudListTextFieldRow(
            mail,
            { mail = it },
            label = tr("邮箱"),
            placeholder = "name@example.com",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        MasudListFormRow(tr("生日"), birthday, onClick = { birthday = if (birthday == null) tr("3月14日") else null }, placeholder = tr("添加生日"))
    }
    MasudListSection(header = tr("备注")) {
        MasudListTextFieldRow(note, { note = it }, placeholder = tr("添加备注"), singleLine = false)
    }
}

/** 验证码：6 格 */
@Composable
private fun CodeSection() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var code by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }
    var attempts by rememberSaveable { mutableIntStateOf(0) }
    var passed by rememberSaveable { mutableStateOf(false) }
    DemoSection(tr("验证码"), footer = tr("输入 123456 通过。")) {
        Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(tr("验证码已发送到 138 **** 0000"), style = ts.subhead, color = cs.onSurfaceVariant)
            MasudCodeField(
                code,
                {
                    code = it
                    wrong = false
                    passed = false
                },
                error = wrong,
                shakeTrigger = attempts,
                onComplete = {
                    if (it == "123456") {
                        passed = true
                    } else {
                        wrong = true
                        attempts++
                    }
                },
            )
            MasudBlurText(
                when {
                    passed -> tr("验证通过")
                    wrong -> tr("验证码不对")
                    else -> tr("60 秒后可以重新发送")
                },
                style = ts.footnote,
                color = when {
                    passed -> cs.primary
                    wrong -> cs.error
                    else -> cs.onSurfaceVariant
                },
            )
        }
    }
}

/** iMessage 式输入栏 */
@Composable
private fun ComposerSection() {
    val sent = rememberDemoList { listOf(tr("晚上一起吃饭吗？")) }
    DemoSection(tr("消息输入栏")) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            sent.forEach { m -> DemoChatBubble(true, m) }
        }
        DemoComposerRow(tr("信息"), { m ->
            sent.add(m)
            if (sent.size > 4) sent.removeAt(0)
        })
    }
}
