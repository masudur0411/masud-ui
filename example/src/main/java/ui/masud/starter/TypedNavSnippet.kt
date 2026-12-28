// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.starter

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.Text
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLargeTitleScaffold
import ui.masud.navigation.MasudPageTransition
import ui.masud.navigation.typed.MasudTypedNavHost
import ui.masud.navigation.typed.rememberMasudTypedNavigator

// 类型化导航文档开头的最小用法。文档里的片段取自 snippet 标记之间，由 check_docs.py 核对是否一致。

// snippet: typed-nav
@Serializable
object HomeKey

@Serializable
data class DetailKey(val id: Long)

@Composable
fun TypedNavScreen() {
    val nav = rememberMasudTypedNavigator(HomeKey)
    MasudTypedNavHost(nav) {
        entry<HomeKey> {
            TypedHomePage(onOpen = { id -> nav.push(DetailKey(id)) })
        }
        entry<DetailKey>(transition = MasudPageTransition.IosPush) { key ->
            TypedDetailPage(key.id)
        }
    }
}
// end snippet

@Composable
private fun TypedHomePage(onOpen: (Long) -> Unit) {
    MasudLargeTitleScaffold(title = "收件箱") {
        MasudListSection {
            MasudListRow(title = "项目周报", subtitle = "周五发出", chevron = true, onClick = { onOpen(42L) })
        }
    }
}

@Composable
private fun TypedDetailPage(id: Long) {
    MasudLargeTitleScaffold(
        title = "邮件",
        navigationIcon = { MasudBackButton() },
        actions = { MasudBarIconButton(onClick = {}) { MasudLucideIcon("star") } },
    ) {
        MasudListSection {
            MasudListRow(title = "编号", value = id.toString())
            MasudListRow(title = "状态", trailing = { Text("未读") })
        }
    }
}
