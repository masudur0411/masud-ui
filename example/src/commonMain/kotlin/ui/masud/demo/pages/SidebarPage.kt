// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoChatBubble
import ui.masud.demo.common.DemoComposerRow
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.demoReadableWidth
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.demoStatusBarTop
import ui.masud.demo.rememberDemoNavigation
import ui.masud.demo.tablet.LocalTabletNavigation
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.rememberMasudBarBackdrop
import ui.masud.effect.mask.masudScrollEdgeBlur
import ui.masud.effect.mask.masudScrollFadeMask
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.list.MasudListSectionFooter
import ui.masud.navigation.LocalMasudTitleBarReservation
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.navigation.MasudNavHost
import ui.masud.navigation.MasudScrollEdgeDefaults
import ui.masud.navigation.MasudSidebarHeader
import ui.masud.navigation.MasudSidebarHeaderButton
import ui.masud.navigation.MasudSidebarItem
import ui.masud.navigation.MasudSidebarLayout
import ui.masud.navigation.MasudSidebarProfileRow
import ui.masud.navigation.MasudSidebarSectionHeader
import ui.masud.navigation.MasudSidebarStyle
import ui.masud.navigation.MasudTitleBar
import ui.masud.navigation.MasudTitleBarDefaults
import ui.masud.navigation.rememberMasudNavigator
import ui.masud.navigation.rememberMasudSidebarState
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

private class Chat(val id: Int, val title: String, val group: String, val messages: List<Pair<Boolean, String>>)

private val Chats get() = listOf(
    Chat(0, tr("周末去哪儿玩"), tr("今天"), listOf(true to tr("周末想带家人出去走走，有什么推荐？"), false to tr("可以考虑近郊的湿地公园：路程一小时内，步道平缓，适合老人小孩。"))),
    Chat(
        1,
        tr("Compose 里的弹簧动画"),
        tr("今天"),
        listOf(
            true to tr("spring 的 dampingRatio 和 stiffness 怎么选？"),
            false to tr("先定「多久停稳」，再定「要不要回弹」：不回弹用 1，轻微回弹用 0.8 左右。"),
        ),
    ),
    Chat(2, tr("番茄炒蛋的做法"), tr("昨天"), listOf(true to tr("番茄炒蛋先放番茄还是先放蛋？"), false to tr("先炒蛋，盛出；再炒番茄出汁，最后把蛋倒回去。"))),
    Chat(3, tr("给朋友写生日祝福"), tr("昨天"), listOf(true to tr("帮我写一句简短的生日祝福。"), false to tr("生日快乐，新的一岁身体健康，工作顺利。"))),
    Chat(4, tr("读书笔记：设计心理学"), tr("前 7 天"), listOf(true to tr("总结一下「示能」是什么意思。"), false to tr("物体本身暗示它可以怎样被使用，比如门把手暗示「拉」。"))),
    Chat(5, tr("旅行打包清单"), tr("前 7 天"), listOf(true to tr("三天两夜的行李要带什么？"), false to tr("证件、充电器、两套换洗衣物、雨具、常用药。"))),
    Chat(6, tr("英文邮件润色"), tr("前 7 天"), listOf(true to tr("帮我把这封邮件改得更礼貌一些。"), false to tr("可以把开头换成 “I hope this message finds you well.”"))),
)

/**
 * 侧边栏演示，模拟一个聊天应用。子页默认右划是返回，这里模拟独立应用，所以显式打开 swipeToOpen。
 */
@Composable
fun SidebarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    // 内层侧栏和设置页是独立示例。让整个抽屉在全局顶栏下方滑动。
    if (LocalTabletNavigation.current == null) {
        SidebarDemo(modifier)
    } else {
        CompositionLocalProvider(LocalMasudTitleBarReservation provides null) {
            SidebarDemo(modifier.padding(top = MasudTitleBarDefaults.Height))
        }
    }
}

@Composable
private fun SidebarDemo(modifier: Modifier = Modifier) {
    val outer = rememberDemoNavigation()
    val sidebar = rememberMasudSidebarState()
    val sidebarList = rememberLazyListState()
    val nav = rememberMasudNavigator("chat")
    var style by rememberSaveable { mutableStateOf(MasudSidebarStyle.Push) }
    var current by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val ids = remember { -1..Chats.lastIndex }
    val sentByChat = ids.associateWith { rememberDemoList<String> { emptyList() } }
    val cs = MasudTheme.colorScheme
    // 并排时侧栏一直留着，只有抽屉选完才收起
    val closeDrawer = { if (style != MasudSidebarStyle.Docked) sidebar.close() }

    MasudSidebarLayout(
        state = sidebar,
        modifier = modifier.background(
            MasudDefaults.groupedBackground(),
        ).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        style = style,
        swipeToOpen = true,
        sidebar = {
            MasudSidebarHeader(query, { query = it }, placeholder = tr("搜索对话")) {
                MasudSidebarHeaderButton(onClick = {
                    current = -1
                    closeDrawer()
                }) { Glyph(DemoIcons.EDIT, cs.onSurface, size = 18) }
            }
            val shown = remember(query) { Chats.filter { query.isBlank() || it.title.contains(query.trim()) } }
            val grouped = remember(shown) { shown.groupBy { it.group } }
            LazyColumn(
                Modifier
                    .weight(1f)
                    .masudScrollFadeMask(sidebarList),
                state = sidebarList,
                contentPadding = PaddingValues(bottom = 12.dp),
                flingBehavior = MasudScrollDefaults.flingBehavior(),
            ) {
                grouped.forEach { (group, chats) ->
                    item(key = "h-$group") { MasudSidebarSectionHeader(group) }
                    items(chats, key = { it.id }) { chat ->
                        MasudSidebarItem(
                            chat.title,
                            onClick = {
                                current = chat.id
                                closeDrawer()
                            },
                            selected = current == chat.id,
                        )
                    }
                }
            }
            MasudSidebarProfileRow(
                tr("小果"),
                onClick = {
                    closeDrawer()
                    if (nav.current != "settings") nav.push("settings")
                },
                subtitle = tr("设置与侧边栏样式"),
            )
            MasudSidebarItem(
                tr("退出示例"),
                onClick = { outer.back() },
                leading = { Glyph(DemoIcons.BACK, cs.onSurfaceVariant, size = 18) },
            )
        },
    ) {
        MasudNavHost(nav) { route ->
            when (route) {
                "settings" -> SidebarSettings(style) { style = it }

                else -> ChatScreen(
                    chat = Chats.getOrNull(current),
                    sentMessages = { id -> sentByChat.getValue(id) },
                    onMenu = { sidebar.toggle() },
                    onNew = { current = -1 },
                    onSend = { id, msg -> sentByChat.getValue(id).add(msg) },
                )
            }
        }
    }
}

@Composable
private fun ChatScreen(
    chat: Chat?,
    sentMessages: (Int) -> List<String>,
    onMenu: () -> Unit,
    onNew: () -> Unit,
    onSend: ((Int, String) -> Unit)? = null,
) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val activeId = chat?.id ?: -1
    val top = demoStatusBarTop() + MasudTitleBarDefaults.Height
    // 每个对话各自保存滚动位置与已发送消息，切对话淡出期间旧消息不消失
    val ids = remember { -1..Chats.lastIndex }
    val listStates = ids.associateWith { rememberLazyListState() }
    val current = listStates.getValue(activeId)
    val barBackdrop = rememberMasudBarBackdrop()
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MasudDefaults.groupedBackground())
            .demoReadableWidth(),
    ) {
        val inset = MasudTitleBarDefaults.readableHorizontalPadding(maxWidth)
        Column(Modifier.fillMaxSize()) {
            MasudBlurCrossfade(activeId, Modifier.weight(1f).fillMaxWidth().masudBackdropSource(barBackdrop)) { id ->
                val c = Chats.getOrNull(id)
                val listState = listStates.getValue(id)
                val sent = sentMessages(id)
                LazyColumn(
                    Modifier.fillMaxSize().masudScrollEdgeBlur(top, MasudScrollEdgeDefaults.progress(listState)),
                    state = listState,
                    contentPadding = PaddingValues(start = inset, end = inset, top = top + 8.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    flingBehavior = MasudScrollDefaults.flingBehavior(),
                ) {
                    if (c == null) {
                        item {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = if (MasudDefaults.isCompactHeight()) MasudDefaults.StageSpacing else 120.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Glyph(DemoIcons.CHAT, cs.primary, size = 44, filled = true)
                                Text(tr("有什么可以帮你？"), Modifier.padding(top = 12.dp), style = ts.titleLarge, color = cs.onSurface)
                                Text(
                                    tr("在页面任意位置往右划，或点左上角打开侧边栏"),
                                    Modifier.padding(top = 6.dp),
                                    style = ts.subhead,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(c.messages.size) { i -> DemoChatBubble(c.messages[i].first, c.messages[i].second) }
                    }
                    items(sent.size) { i -> DemoChatBubble(true, sent[i]) }
                }
            }
            DemoComposerRow(
                tr("问点什么"),
                { onSend?.invoke(activeId, it) },
                Modifier
                    // 浮动侧边栏会藏起小白条，用不随显隐变化的安全区，输入栏才不跳
                    .windowInsetsPadding(demoNavigationBars())
                    .imePadding()
                    .padding(horizontal = inset - 4.dp, vertical = 8.dp),
            )
        }
        MasudTitleBar(
            title = chat?.title ?: tr("新对话"),
            backgroundProgress = MasudScrollEdgeDefaults.progress(current),
            backdrop = barBackdrop,
            navigationIcon = {
                MasudBarIconButton(
                    onClick = onMenu,
                    modifier = Modifier.semantics { contentDescription = tr("打开对话列表", "Show conversations", "Mostrar conversaciones") },
                    navId = "sidebar-menu",
                    contentKey = DemoIcons.SIDEBAR,
                ) { Glyph(DemoIcons.SIDEBAR, cs.onSurface) }
            },
            actions = {
                MasudBarIconButton(
                    onClick = onNew,
                    modifier = Modifier.semantics { contentDescription = tr("新对话") },
                    navId = "sidebar-new",
                    contentKey = DemoIcons.EDIT,
                ) { Glyph(DemoIcons.EDIT, cs.onSurface, size = 20) }
            },
        )
    }
}

@Composable
private fun SidebarSettings(style: MasudSidebarStyle, onStyle: (MasudSidebarStyle) -> Unit) {
    MasudLazyCompactTitleScaffold(title = tr("设置"), navigationIcon = { MasudBackButton() }) {
        demoItem {
            MasudListSection(header = tr("侧边栏样式")) {
                MasudListRow(tr("推开"), checked = style == MasudSidebarStyle.Push, onClick = { onStyle(MasudSidebarStyle.Push) })
                MasudListRow(tr("浮动面板"), checked = style == MasudSidebarStyle.Floating, onClick = { onStyle(MasudSidebarStyle.Floating) })
                MasudListRow(
                    tr("常驻并排（平板）", "Docked (tablet)", "Fija (tableta)"),
                    checked = style == MasudSidebarStyle.Docked,
                    onClick = { onStyle(MasudSidebarStyle.Docked) },
                )
            }
        }
        demoItem {
            MasudListSectionFooter(tr("在这一页往右划是返回。"))
        }
    }
}
