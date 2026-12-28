// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import java.io.Serializable
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudAvatar
import ui.masud.basic.MasudBadge
import ui.masud.basic.MasudBrowserSheet
import ui.masud.basic.MasudContextMenu
import ui.masud.basic.MasudItem
import ui.masud.basic.MasudReactionBar
import ui.masud.basic.MasudReactionItem
import ui.masud.basic.MasudToastHost
import ui.masud.basic.MasudWebPreviewCard
import ui.masud.basic.Text
import ui.masud.basic.masudSheetBackdrop
import ui.masud.basic.rememberMasudBrowserState
import ui.masud.basic.rememberMasudToastState
import ui.masud.demo.R
import ui.masud.demo.SupportsWebPreview
import ui.masud.demo.browserUnavailable
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.IconColors
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.copyFeedback
import ui.masud.demo.pages.vibrancy.rememberPreloadedPhotos
import ui.masud.demo.rememberDemoActions
import ui.masud.demo.tr
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListButton
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.list.masudListDivider
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

private val LinkCardRadius = 20.dp
private val LinkCardShape = MasudRoundedRectangle(LinkCardRadius)
private val BubbleRadius = 20.dp
private val BubbleShape = MasudRoundedRectangle(BubbleRadius)
private val ThreadRowRadius = 18.dp
private val ThreadRowShape = MasudRoundedRectangle(ThreadRowRadius)
private val PhotoThumbRadius = 14.dp
private val PhotoThumbShape = MasudRoundedRectangle(PhotoThumbRadius)
private val PreviewPlatterRadius = 24.dp
private val PreviewPlatterShape = MasudRoundedRectangle(PreviewPlatterRadius)
private val HomeIconSize = 60.dp
private val HomeIconCorner = HomeIconSize * 0.2237f
private val HomeIconShape = MasudRoundedRectangle(HomeIconCorner)

// 资源解码前按原图的 3:2 占位，避免加载完后整行移动。
private fun photoAspectRatio(bitmap: ImageBitmap?): Float = if (bitmap == null) 3f / 2f else bitmap.width.toFloat() / bitmap.height

/** 长按预览 */
@Composable
fun ContextMenuPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val actions = rememberDemoActions()
    val browser = rememberMasudBrowserState()
    val toast = rememberMasudToastState()
    val isDark = MasudTheme.colorScheme.isDark

    val chatMessages = rememberDemoList { InitialChatMessages }
    val threads = rememberDemoList<ConversationThread, ThreadState>(
        save = { thread -> ThreadState(thread.id, thread.unread, thread.pinned, thread.muteSetting) },
        restore = { saved ->
            InitialThreads.first { it.id == saved.id }.copy(unread = saved.unread, pinned = saved.pinned, muteSetting = saved.muteSetting)
        },
    ) { InitialThreads }
    val photos = rememberDemoList { InitialPhotos }
    val preloadedPhotos = rememberPreloadedPhotos(PhotoResIds)
    val reactions = remember { buildTapbackReactions() }

    fun openLink(spec: WebLinkSpec) {
        if (!actions.openArticle(browser, spec.url, spec.title, spec.html(isDark))) {
            toast.show(browserUnavailable())
        }
    }

    Box(modifier.fillMaxSize()) {
        DemoPanelsPage(
            entry = entry,
            modifier = Modifier.masudSheetBackdrop(browser.sheetState),
        ) {
            panel("web_links") {
                WebLinksSection(
                    isDark = isDark,
                    coverBitmap = preloadedPhotos[R.drawable.photo_kingfisher],
                    onOpenLink = ::openLink,
                    onCopyLink = { url ->
                        toast.show(actions.copyFeedback(url, tr("已拷贝链接")), subtitle = url)
                    },
                    onShareLink = { spec ->
                        if (!actions.share(spec.url, spec.title)) {
                            toast.show(actions.copyFeedback(spec.url, tr("已拷贝链接")), subtitle = spec.url)
                        }
                    },
                )
            }

            panel("chat_tapback") {
                ChatTapbackSection(
                    messages = chatMessages,
                    reactions = reactions,
                    onSelectReaction = { id, rIdx ->
                        val idx = chatMessages.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val cur = chatMessages[idx]
                            val next = if (cur.reactionIndex == rIdx) -1 else rIdx
                            chatMessages[idx] = cur.copy(reactionIndex = next)
                        }
                    },
                    onAction = { msg, action ->
                        when (action) {
                            "copy" -> {
                                toast.show(actions.copyFeedback(msg.text, tr("已拷贝消息")))
                            }

                            "delete" -> {
                                chatMessages.removeAll { it.id == msg.id }
                                toast.show(tr("已删除消息"))
                            }

                            else -> toast.show(action, subtitle = msg.text)
                        }
                    },
                    onReset = {
                        chatMessages.clear()
                        chatMessages.addAll(InitialChatMessages)
                    },
                )
            }

            panel("thread_peek") {
                ThreadPeekSection(
                    threads = threads,
                    onOpenThread = { thread ->
                        val idx = threads.indexOfFirst { it.id == thread.id }
                        if (idx >= 0 && threads[idx].unread > 0) {
                            threads[idx] = threads[idx].copy(unread = 0)
                        }
                        toast.show(tr("已打开与${thread.name}的对话", "Opened chat with ${thread.name}", "Chat con ${thread.name} abierto"))
                    },
                    onToggleUnread = { id ->
                        val idx = threads.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val cur = threads[idx]
                            threads[idx] = cur.copy(unread = if (cur.unread > 0) 0 else 1)
                        }
                    },
                    onTogglePin = { id ->
                        val idx = threads.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val cur = threads[idx]
                            threads[idx] = cur.copy(pinned = !cur.pinned)
                        }
                    },
                    onSetMute = { id, mute ->
                        val idx = threads.indexOfFirst { it.id == id }
                        if (idx >= 0) threads[idx] = threads[idx].copy(muteSetting = mute)
                    },
                    onDeleteThread = { id ->
                        val removed = threads.firstOrNull { it.id == id }
                        threads.removeAll { it.id == id }
                        if (removed != null) toast.show(tr("已删除会话"))
                    },
                    onReset = {
                        threads.clear()
                        threads.addAll(InitialThreads)
                    },
                )
            }

            panel("photo_grid") {
                PhotoGridSection(
                    photos = photos,
                    bitmaps = preloadedPhotos,
                    onOpenPhoto = { toast.show(it.title, subtitle = it.location) },
                    onToggleFavorite = { id ->
                        val idx = photos.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            val cur = photos[idx]
                            photos[idx] = cur.copy(favorite = !cur.favorite)
                        }
                    },
                    onMoveAlbum = { id, album ->
                        val idx = photos.indexOfFirst { it.id == id }
                        if (idx >= 0) {
                            photos[idx] = photos[idx].copy(album = album)
                            toast.show(tr("已移入「$album」", "Moved to \"$album\"", "Movida a «$album»"))
                        }
                    },
                    onSharePhoto = { photo, mode -> toast.show(mode, subtitle = photo.title) },
                    onDeletePhoto = { id ->
                        photos.removeAll { it.id == id }
                        toast.show(tr("已删除照片"))
                    },
                    onReset = {
                        photos.clear()
                        photos.addAll(InitialPhotos)
                    },
                )
            }

            panel("home_icons") {
                HomeQuickActionsSection(
                    onLaunchApp = { toast.show(tr("已打开${it.name}", "Opened ${it.name}", "${it.name} abierto")) },
                    onQuickAction = { app, action -> toast.show("${app.name}：$action") },
                )
            }
        }

        MasudToastHost(toast)
        MasudBrowserSheet(browser)
    }
}

@Immutable
private class WebLinkSpec(
    val id: String,
    val title: String,
    val summary: String,
    val domain: String,
    val url: String,
    val symbolName: String,
    val html: (isDark: Boolean) -> String,
)

@Composable
private fun WebLinksSection(
    isDark: Boolean,
    coverBitmap: ImageBitmap?,
    onOpenLink: (WebLinkSpec) -> Unit,
    onCopyLink: (String) -> Unit,
    onShareLink: (WebLinkSpec) -> Unit,
) {
    val featured = FeaturedWebLink

    fun buildLinkMenuItems(spec: WebLinkSpec): ImmutableList<MasudItem> {
        val open = MasudItem(
            label = tr("打开链接"),
            icon = { MasudLucideIcon("compass", tint = it) },
            onClick = { onOpenLink(spec) },
        )
        val copy = MasudItem(
            label = tr("拷贝链接"),
            divider = SupportsWebPreview,
            icon = { MasudLucideIcon("copy", tint = it) },
            onClick = { onCopyLink(spec.url) },
        )
        if (!SupportsWebPreview) return persistentListOf(open, copy)
        return persistentListOf(
            open,
            MasudItem(
                label = tr("在内置浏览器中打开"),
                icon = { MasudLucideIcon("globe", tint = it) },
                onClick = { onOpenLink(spec) },
            ),
            copy,
            MasudItem(
                label = tr("分享…"),
                icon = { MasudLucideIcon("share", tint = it) },
                onClick = { onShareLink(spec) },
            ),
        )
    }

    fun preview(spec: WebLinkSpec): (@Composable () -> Unit)? {
        if (!SupportsWebPreview) return null
        return {
            MasudWebPreviewCard(url = spec.url, title = spec.title, html = spec.html(isDark), baseUrl = spec.url)
        }
    }

    val featuredItems = remember(featured) { buildLinkMenuItems(featured) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DemoSection(
            title = tr("链接"),
            footer = if (SupportsWebPreview) tr("长按预览网页，点预览卡片直接打开。") else null,
            padding = 14.dp,
        ) {
            MasudContextMenu(
                items = featuredItems,
                shape = LinkCardShape,
                cornerRadius = LinkCardRadius,
                previewCornerRadius = PreviewPlatterRadius,
                onPreviewClick = { onOpenLink(featured) },
                preview = preview(featured),
            ) {
                RichLinkCard(spec = featured, coverBitmap = coverBitmap, onClick = { onOpenLink(featured) })
            }
        }

        val symbolDividerInset = MasudListDefaults.RowPadding + 24.dp + 16.dp
        MasudListSection {
            ReadingListLinks.forEach { spec ->
                key(spec.id) {
                    val rowItems = remember(spec) { buildLinkMenuItems(spec) }
                    MasudContextMenu(
                        items = rowItems,
                        modifier = Modifier.masudListDivider(symbolDividerInset),
                        shape = ThreadRowShape,
                        cornerRadius = ThreadRowRadius,
                        previewCornerRadius = PreviewPlatterRadius,
                        onPreviewClick = { onOpenLink(spec) },
                        preview = preview(spec),
                    ) {
                        MasudListRow(
                            title = spec.title,
                            subtitle = spec.domain,
                            chevron = true,
                            onClick = { onOpenLink(spec) },
                            leading = { MasudLucideIcon(spec.symbolName, tint = MasudTheme.colorScheme.primary) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RichLinkCard(spec: WebLinkSpec, coverBitmap: ImageBitmap?, onClick: () -> Unit) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val titleStyle = remember(ts.subhead) { ts.subhead.emphasized() }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(LinkCardShape)
            .background(cs.surfaceContainerHigh)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(photoAspectRatio(coverBitmap))
                .background(cs.surfaceContainerHighest),
        ) {
            if (coverBitmap != null) {
                Image(
                    bitmap = coverBitmap,
                    contentDescription = spec.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(
            Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(spec.title, style = titleStyle, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(spec.domain, style = ts.footnote, color = cs.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Immutable
private data class ChatMessage(
    val id: String,
    val avatarText: String,
    val text: String,
    val time: String,
    val mine: Boolean,
    val reactionIndex: Int = -1,
) : Serializable

@Immutable
private class ReactionMeta(val id: String, val label: String, val iconName: String, val tint: Color)

private val ReactionSpecs get() = listOf(
    ReactionMeta("heart", tr("爱心"), "heart", Color(0xFFFF2D55)),
    ReactionMeta("up", tr("赞同"), "thumbs-up", Color(0xFF007AFF)),
    ReactionMeta("down", tr("反对"), "thumbs-down", Color(0xFF8E8E93)),
    ReactionMeta("happy", tr("大笑"), "face-slightly-smiling", Color(0xFFFF9500)),
    ReactionMeta("flame", tr("强调"), "flame", Color(0xFFFF3B30)),
    ReactionMeta("question", tr("疑问"), "circle-question-mark", Color(0xFF5856D6)),
)

private fun buildTapbackReactions(): ImmutableList<MasudReactionItem> = ReactionSpecs.map { spec ->
    MasudReactionItem(
        id = spec.id,
        contentDescription = spec.label,
        selectedTint = spec.tint,
    ) { selected ->
        MasudLucideIcon(
            name = spec.iconName,
            style = MasudIconStyle.Filled,
            tint = if (selected) spec.tint else LocalContentColor.current,
            size = 20.dp,
        )
    }
}.toImmutableList()

private val InitialChatMessages get() = listOf(
    ChatMessage(
        id = "m1",
        avatarText = tr("夏"),
        text = tr("周六下午三点在南山书店门口碰面？"),
        time = "14:18",
        mine = false,
        reactionIndex = 0,
    ),
    ChatMessage(
        id = "m2",
        avatarText = tr("我"),
        text = tr("好，我顺路带两杯冰美式过去。"),
        time = "14:19",
        mine = true,
    ),
    ChatMessage(
        id = "m3",
        avatarText = tr("夏"),
        text = tr("那我先占靠窗那排位置，到了发消息。"),
        time = "14:21",
        mine = false,
    ),
)

@Composable
private fun ChatTapbackSection(
    messages: List<ChatMessage>,
    reactions: ImmutableList<MasudReactionItem>,
    onSelectReaction: (id: String, reactionIndex: Int) -> Unit,
    onAction: (ChatMessage, String) -> Unit,
    onReset: () -> Unit,
) {
    val cardBg = MasudDefaults.groupedContainer()
    DemoSection(
        title = tr("消息"),
        footer = tr("长按气泡贴个表情或选择操作。"),
        padding = 16.dp,
    ) {
        if (messages.isEmpty()) {
            MasudListButton(tr("恢复示例对话"), onClick = onReset, centered = true)
            return@DemoSection
        }
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            messages.forEach { msg ->
                key(msg.id) {
                    val items = remember(msg) {
                        persistentListOf(
                            MasudItem(tr("回复"), icon = { MasudLucideIcon("undo-2", tint = it) }, onClick = { onAction(msg, tr("已引用回复")) }),
                            MasudItem(tr("拷贝"), icon = { MasudLucideIcon("copy", tint = it) }, onClick = { onAction(msg, "copy") }),
                            MasudItem(tr("翻译"), icon = { MasudLucideIcon("languages", tint = it) }, onClick = { onAction(msg, tr("已翻译")) }),
                            MasudItem(tr("转发"), icon = { MasudLucideIcon("redo-2", tint = it) }, onClick = { onAction(msg, tr("已转发")) }),
                            MasudItem(
                                label = tr("删除"),
                                destructive = true,
                                divider = true,
                                icon = { MasudLucideIcon("trash", tint = it) },
                                onClick = { onAction(msg, "delete") },
                            ),
                        )
                    }
                    val reaction = ReactionSpecs.getOrNull(msg.reactionIndex)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = if (reaction != null) 8.dp else 0.dp),
                        horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (!msg.mine) {
                            MasudAvatar(initials = msg.avatarText, size = 30.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Box {
                            // 只包住气泡本身，避免外圈留白带出悬空阴影
                            MasudContextMenu(
                                items = items,
                                shape = BubbleShape,
                                cornerRadius = BubbleRadius,
                                accessory = { close ->
                                    MasudReactionBar(
                                        items = reactions,
                                        selectedIndex = msg.reactionIndex,
                                        onSelect = { idx ->
                                            onSelectReaction(msg.id, idx)
                                            close()
                                        },
                                    )
                                },
                            ) {
                                MessageBubbleSurface(msg)
                            }
                            if (reaction != null) {
                                Box(
                                    Modifier
                                        .align(if (msg.mine) Alignment.TopStart else Alignment.TopEnd)
                                        .offset(x = if (msg.mine) (-6).dp else 6.dp, y = (-9).dp)
                                        .size(24.dp)
                                        .background(reaction.tint, CircleShape)
                                        .border(2.dp, cardBg, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    MasudLucideIcon(reaction.iconName, style = MasudIconStyle.Filled, tint = Color.White, size = 13.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubbleSurface(msg: ChatMessage) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val bubbleBg = if (msg.mine) cs.primary else cs.surfaceContainerHigh
    val textColor = if (msg.mine) cs.onPrimary else cs.onSurface
    val timeColor = if (msg.mine) cs.onPrimary.copy(alpha = 0.72f) else cs.onSurfaceVariant

    Column(
        Modifier
            .widthIn(max = 260.dp)
            .clip(BubbleShape)
            .background(bubbleBg, BubbleShape)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(msg.text, style = ts.body, color = textColor)
        Text(
            msg.time,
            style = ts.labelSmall,
            color = timeColor,
            modifier = Modifier.align(Alignment.End),
        )
    }
}

private data class ThreadState(val id: String, val unread: Int, val pinned: Boolean, val muteSetting: String?) : Serializable

@Immutable
private data class ConversationMessage(val mine: Boolean, val text: String, val time: String)

@Immutable
private data class ConversationThread(
    val id: String,
    val name: String,
    val avatar: String,
    val time: String,
    val unread: Int,
    val pinned: Boolean,
    val muteSetting: String?,
    val messages: ImmutableList<ConversationMessage>,
)

private val InitialThreads get() = listOf(
    ConversationThread(
        id = "t1",
        name = tr("周予安"),
        avatar = tr("予安"),
        time = "15:42",
        unread = 2,
        pinned = true,
        muteSetting = null,
        messages = persistentListOf(
            ConversationMessage(false, tr("周末去美术馆看摄影展吗？我刚预约了两张下午场的票。"), "15:38"),
            ConversationMessage(true, tr("去呀，几点在地铁口碰头？"), "15:40"),
            ConversationMessage(false, tr("两点半在 C 口出来就行，看完还能去隔壁吃晚饭。"), "15:41"),
            ConversationMessage(false, tr("我把电子票二维码发你邮箱了。"), "15:42"),
        ),
    ),
    ConversationThread(
        id = "t2",
        name = tr("陈默"),
        avatar = tr("陈默", "CM", "CM"),
        time = tr("昨天"),
        unread = 0,
        pinned = false,
        muteSetting = null,
        messages = persistentListOf(
            ConversationMessage(false, tr("上次借你的那本《东京风格》我看完了，明早带去工位还你。"), tr("昨天 19:12")),
            ConversationMessage(true, tr("不着急，你慢慢看就行。"), tr("昨天 19:15")),
            ConversationMessage(false, tr("已经放到包里啦，明天见。"), tr("昨天 19:16")),
        ),
    ),
    ConversationThread(
        id = "t3",
        name = tr("物业服务中心"),
        avatar = tr("物业"),
        time = tr("周二"),
        unread = 1,
        pinned = false,
        muteSetting = tr("始终"),
        messages = persistentListOf(
            ConversationMessage(false, tr("温馨提示：本周四上午 9:00 至 11:30 将对地库照明线路进行例行检修。"), tr("周二 10:00")),
            ConversationMessage(false, tr("检修期间车辆进出不受影响，感谢配合。"), tr("周二 10:01")),
        ),
    ),
)

private val MuteDurations get() = persistentListOf(tr("1 小时"), tr("今天"), tr("始终"))

@Composable
private fun ThreadPeekSection(
    threads: List<ConversationThread>,
    onOpenThread: (ConversationThread) -> Unit,
    onToggleUnread: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onSetMute: (String, String?) -> Unit,
    onDeleteThread: (String) -> Unit,
    onReset: () -> Unit,
) {
    val cs = MasudTheme.colorScheme
    if (threads.isEmpty()) {
        MasudListSection(header = tr("会话")) {
            MasudListButton(tr("恢复示例会话"), onClick = onReset, centered = true)
        }
        return
    }
    val sorted = remember(threads.toList()) { threads.sortedByDescending { it.pinned } }
    val dividerInset = MasudListDefaults.RowPadding + 40.dp + MasudListDefaults.LeadingGap

    MasudListSection(
        header = tr("会话"),
        footer = tr("长按一行查看最近几条消息。"),
    ) {
        sorted.forEach { thread ->
            key(thread.id) {
                val menuItems = remember(thread) {
                    val muteSubmenu = buildList {
                        MuteDurations.forEach { option ->
                            add(
                                MasudItem(
                                    label = option,
                                    checked = thread.muteSetting == option,
                                    onClick = { onSetMute(thread.id, option) },
                                ),
                            )
                        }
                        if (thread.muteSetting != null) {
                            add(
                                MasudItem(
                                    label = tr("关闭免打扰"),
                                    divider = true,
                                    onClick = { onSetMute(thread.id, null) },
                                ),
                            )
                        }
                    }.toImmutableList()

                    persistentListOf(
                        MasudItem(
                            label = if (thread.unread > 0) tr("标为已读") else tr("标为未读"),
                            icon = { MasudLucideIcon(if (thread.unread > 0) "mail" else "mail-dot", tint = it) },
                            onClick = { onToggleUnread(thread.id) },
                        ),
                        MasudItem(
                            label = if (thread.pinned) tr("取消置顶") else tr("置顶会话"),
                            icon = { MasudLucideIcon("pin", tint = it) },
                            onClick = { onTogglePin(thread.id) },
                        ),
                        MasudItem(
                            label = tr("消息免打扰"),
                            icon = { MasudLucideIcon("bell-off", tint = it) },
                            submenu = muteSubmenu,
                        ),
                        MasudItem(
                            label = tr("删除会话"),
                            destructive = true,
                            divider = true,
                            icon = { MasudLucideIcon("trash", tint = it) },
                            onClick = { onDeleteThread(thread.id) },
                        ),
                    )
                }

                MasudContextMenu(
                    items = menuItems,
                    modifier = Modifier.masudListDivider(dividerInset),
                    shape = ThreadRowShape,
                    cornerRadius = ThreadRowRadius,
                    previewCornerRadius = PreviewPlatterRadius,
                    onPreviewClick = { onOpenThread(thread) },
                    preview = { ConversationPeekCard(thread) },
                ) {
                    MasudListRow(
                        title = thread.name,
                        subtitle = thread.messages.lastOrNull()?.text.orEmpty(),
                        value = thread.time,
                        leadingStyle = MasudListLeadingStyle.Tile,
                        leadingSize = 40.dp,
                        onClick = { onOpenThread(thread) },
                        leading = {
                            MasudAvatar(initials = thread.avatar, size = 40.dp)
                        },
                        titleTrailing = if (thread.pinned || thread.muteSetting != null) {
                            {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (thread.pinned) {
                                        MasudLucideIcon("pin", style = MasudIconStyle.Filled, tint = cs.primary, size = 13.dp)
                                    }
                                    if (thread.muteSetting != null) {
                                        MasudLucideIcon(
                                            "bell-off",
                                            style = MasudIconStyle.Filled,
                                            tint = cs.onSurfaceVariant,
                                            size = 13.dp,
                                        )
                                    }
                                }
                            }
                        } else {
                            null
                        },
                        status = if (thread.unread > 0) {
                            {
                                MasudBadge(
                                    text = thread.unread.toString(),
                                    color = if (thread.muteSetting != null) cs.outline else cs.primary,
                                    contentColor = Color.White,
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationPeekCard(thread: ConversationThread) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val titleStyle = remember(ts.subhead) { ts.subhead.emphasized() }
    Column(
        Modifier
            .width(348.dp)
            .clip(PreviewPlatterShape)
            .background(MasudDefaults.groupedContainer()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(cs.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MasudAvatar(initials = thread.avatar, size = 36.dp)
            Column(Modifier.weight(1f)) {
                Text(thread.name, style = titleStyle, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val statusText = when {
                    thread.muteSetting != null -> tr("已静音")

                    thread.unread > 0 -> if (thread.unread ==
                        1
                    ) {
                        tr("1 条未读消息", "1 unread message", "1 mensaje sin leer")
                    } else {
                        tr("${thread.unread} 条未读消息", "${thread.unread} unread messages", "${thread.unread} mensajes sin leer")
                    }

                    else -> thread.time
                }
                Text(statusText, style = ts.footnote, color = cs.onSurfaceVariant, maxLines = 1)
            }
            MasudLucideIcon("chevron-right", tint = cs.onSurfaceVariant, size = 16.dp)
        }
        Spacer(Modifier.fillMaxWidth().height(0.5.dp).background(cs.outlineVariant.copy(alpha = 0.5f)))
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            thread.messages.forEach { msg ->
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.mine) Alignment.CenterEnd else Alignment.CenterStart,
                ) {
                    Column(
                        Modifier
                            .widthIn(max = 264.dp)
                            .background(
                                color = if (msg.mine) cs.primary else cs.surfaceContainerHigh,
                                shape = MasudRoundedRectangle(17.dp),
                            )
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = msg.text,
                            style = ts.subhead,
                            color = if (msg.mine) cs.onPrimary else cs.onSurface,
                        )
                        Text(
                            text = msg.time,
                            style = ts.labelSmall,
                            color = if (msg.mine) cs.onPrimary.copy(alpha = 0.72f) else cs.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.End),
                        )
                    }
                }
            }
        }
    }
}

@Immutable
private data class GalleryPhoto(
    val id: String,
    @param:DrawableRes val resId: Int,
    val title: String,
    val location: String,
    val dateText: String,
    val album: String,
    val favorite: Boolean,
) : Serializable

private val InitialPhotos get() = listOf(
    GalleryPhoto("p1", R.drawable.photo_lorikeet, tr("彩虹吸蜜鹦鹉"), tr("捷克 布拉格动物园"), tr("2015年5月7日"), tr("动物"), favorite = true),
    GalleryPhoto("p2", R.drawable.photo_blood_oranges, tr("一篮血橙"), tr("美国 洛杉矶"), tr("2016年11月13日"), tr("美食"), favorite = false),
    GalleryPhoto("p3", R.drawable.photo_kingfisher, tr("普通翠鸟"), tr("台湾 湖内区"), tr("2014年3月27日"), tr("动物"), favorite = false),
    GalleryPhoto("p4", R.drawable.photo_lemons, tr("蓝碗里的柠檬"), tr("美国 科罗拉多斯普林斯"), tr("2017年1月12日"), tr("美食"), favorite = true),
)

private val PhotoResIds = InitialPhotos.map { it.resId }
private val AlbumNames get() = persistentListOf(tr("美食"), tr("动物"), tr("精选照片"))

@Composable
private fun PhotoGridSection(
    photos: List<GalleryPhoto>,
    bitmaps: Map<Int, ImageBitmap>,
    onOpenPhoto: (GalleryPhoto) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMoveAlbum: (String, String) -> Unit,
    onSharePhoto: (GalleryPhoto, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onReset: () -> Unit,
) {
    DemoSection(
        title = tr("相册"),
        footer = tr("长按缩略图查看大图。"),
        container = false,
        cards = true,
    ) {
        if (photos.isEmpty()) {
            MasudListSection {
                MasudListButton(tr("恢复示例照片"), onClick = onReset, centered = true)
            }
            return@DemoSection
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            photos.chunked(2).forEach { rowPhotos ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowPhotos.forEach { photo ->
                        key(photo.id) {
                            val items = remember(photo) {
                                persistentListOf(
                                    MasudItem(
                                        label = tr("分享"),
                                        icon = { MasudLucideIcon("share", tint = it) },
                                        submenu = persistentListOf(
                                            MasudItem(tr("发送原图"), onClick = { onSharePhoto(photo, tr("已发送原图")) }),
                                            MasudItem(tr("拷贝照片"), onClick = { onSharePhoto(photo, tr("已拷贝照片")) }),
                                            MasudItem(tr("存储到文件"), onClick = { onSharePhoto(photo, tr("已存储到文件")) }),
                                        ),
                                    ),
                                    MasudItem(
                                        label = if (photo.favorite) tr("取消个人收藏") else tr("个人收藏"),
                                        icon = { MasudLucideIcon("heart", tint = it) },
                                        onClick = { onToggleFavorite(photo.id) },
                                    ),
                                    MasudItem(
                                        label = tr("添加到相簿"),
                                        icon = { MasudLucideIcon("gallery-vertical-end", tint = it) },
                                        submenu = AlbumNames.map { album ->
                                            MasudItem(
                                                label = album,
                                                checked = photo.album == album,
                                                onClick = { onMoveAlbum(photo.id, album) },
                                            )
                                        }.toImmutableList(),
                                    ),
                                    MasudItem(
                                        label = tr("删除照片"),
                                        destructive = true,
                                        divider = true,
                                        icon = { MasudLucideIcon("trash", tint = it) },
                                        onClick = { onDeletePhoto(photo.id) },
                                    ),
                                )
                            }
                            MasudContextMenu(
                                items = items,
                                modifier = Modifier.weight(1f),
                                shape = PhotoThumbShape,
                                cornerRadius = PhotoThumbRadius,
                                previewCornerRadius = PreviewPlatterRadius,
                                onPreviewClick = { onOpenPhoto(photo) },
                                preview = { PhotoPreviewPlatter(photo, bitmaps[photo.resId]) },
                            ) {
                                PhotoThumbnailTile(photo, bitmaps[photo.resId], onClick = { onOpenPhoto(photo) })
                            }
                        }
                    }
                    if (rowPhotos.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoThumbnailTile(photo: GalleryPhoto, bitmap: ImageBitmap?, onClick: () -> Unit) {
    val cs = MasudTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(PhotoThumbShape)
            .background(cs.surfaceContainerHighest)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = photo.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (photo.favorite) {
            MasudLucideIcon(
                name = "heart",
                style = MasudIconStyle.Filled,
                tint = Color.White,
                size = 15.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
            )
        }
    }
}

@Composable
private fun PhotoPreviewPlatter(photo: GalleryPhoto, bitmap: ImageBitmap?) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val titleStyle = remember(ts.subhead) { ts.subhead.emphasized() }
    val aspect = photoAspectRatio(bitmap)
    Layout(
        modifier = Modifier
            .widthIn(max = 348.dp)
            .clip(PreviewPlatterShape)
            .background(MasudDefaults.groupedContainer()),
        content = {
            Box(Modifier.background(cs.surfaceContainerHighest)) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = photo.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(photo.location, style = titleStyle, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(photo.dateText, style = ts.footnote, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (photo.favorite) {
                    MasudLucideIcon("heart", style = MasudIconStyle.Filled, tint = Color(0xFFFF2D55), size = 18.dp)
                }
            }
        },
    ) { (image, caption), constraints ->
        // 横屏的可用高度取决于下方菜单。先给两行说明留位，再按照片比例收窄托盘。
        val available = (constraints.maxHeight - caption.minIntrinsicHeight(constraints.maxWidth)).coerceAtLeast(0)
        val width = maxOf((available * aspect).roundToInt(), caption.maxIntrinsicWidth(available))
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val label = caption.measure(constraints.copy(minWidth = width, maxWidth = width))
        val height = minOf((width / aspect).roundToInt(), constraints.maxHeight - label.height)
        val picture = image.measure(Constraints.fixed(width, height))
        layout(width, height + label.height) {
            picture.place(0, 0)
            label.place(0, height)
        }
    }
}

@Immutable
private class HomeAppSpec(
    val id: String,
    val name: String,
    val icon: DemoIcon,
    val colors: IconColors,
    val actions: ImmutableList<Pair<String, String>>,
)

private val HomeApps get() = listOf(
    HomeAppSpec(
        id = "camera",
        name = tr("相机"),
        icon = DemoIcons.CAMERA,
        colors = IconColors(Color(0xFF3A3A3C), Color.White),
        actions = persistentListOf(
            tr("自拍") to "user",
            tr("录制视频") to "video",
            tr("拍摄人像") to "camera",
            tr("扫描二维码") to "qr-code",
        ),
    ),
    HomeAppSpec(
        id = "notes",
        name = tr("备忘录"),
        icon = DemoIcons.NOTE,
        colors = IconColors(Color(0xFFFFCC00), Color(0xFF1C1C1E)),
        actions = persistentListOf(
            tr("新建备忘录") to "square-pen",
            tr("新建清单") to "file-text",
            tr("扫描文稿") to "scan",
        ),
    ),
    HomeAppSpec(
        id = "calendar",
        name = tr("日历"),
        icon = DemoIcons.CALENDAR,
        colors = IconColors(Color(0xFFFF3B30), Color.White),
        actions = persistentListOf(
            tr("新建日程") to "plus",
            tr("今日日程") to "calendar",
            tr("搜索日程") to "compass",
        ),
    ),
    HomeAppSpec(
        id = "scanner",
        name = tr("扫一扫"),
        icon = DemoIcons.SCAN,
        colors = IconColors(Color(0xFF007AFF), Color.White),
        actions = persistentListOf(
            tr("扫描二维码") to "qr-code",
            tr("识别文稿") to "scan",
            tr("从相册选取") to "images",
        ),
    ),
)

@Composable
private fun HomeQuickActionsSection(onLaunchApp: (HomeAppSpec) -> Unit, onQuickAction: (HomeAppSpec, String) -> Unit) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    DemoSection(
        title = tr("应用图标"),
        footer = tr("长按图标后不松手，直接滑到选项上松开。"),
        padding = 18.dp,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeApps.forEach { app ->
                key(app.id) {
                    val items = remember(app) {
                        app.actions.map { (label, iconName) ->
                            MasudItem(
                                label = label,
                                icon = { MasudLucideIcon(iconName, tint = it) },
                                onClick = { onQuickAction(app, label) },
                            )
                        }.toImmutableList()
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MasudContextMenu(
                            items = items,
                            shape = HomeIconShape,
                            cornerRadius = HomeIconCorner,
                            menuWidth = 212.dp,
                            onPreviewClick = { onLaunchApp(app) },
                        ) {
                            AppIcon(
                                glyph = app.icon,
                                colors = app.colors,
                                size = HomeIconSize,
                                corner = HomeIconCorner,
                                shape = HomeIconShape,
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onLaunchApp(app) },
                                ),
                            )
                        }
                        Text(app.name, style = ts.labelSmall, color = cs.onSurface, maxLines = 1)
                    }
                }
            }
        }
    }
}

private val FeaturedWebLink get() = WebLinkSpec(
    id = "kingfisher",
    title = tr("普通翠鸟观察笔记"),
    summary = tr("它在哪里停栖、怎样捕鱼，以及怎样分辨雌雄"),
    domain = "fieldjournal.org",
    url = "https://fieldjournal.org/birds/common-kingfisher",
    symbolName = "compass",
    html = { isDark ->
        buildEditorialHtml(
            isDark = isDark,
            kicker = tr("自然观察"),
            title = tr("普通翠鸟观察笔记"),
            meta = tr("学名 Alcedo atthis  |  体长约 16 厘米  |  以小鱼为食"),
            paragraphs = listOf(
                tr("翠鸟常停在水面上方的低枝上，长时间盯着水下。发现小鱼后，它收拢翅膀直接扎进水里，再叼着鱼飞回原来的枝头。"),
                tr("回到枝头后，它常把鱼在树枝上摔打几下，再调转方向从鱼头吞下。观察时待在岸边的遮挡后面，动作放慢，它就不容易被惊飞。"),
            ),
            highlights = listOf(
                tr("常见停栖处") to tr("水面上方的低枝、木桩和岸边石头"),
                tr("分辨雌雄") to tr("雄鸟上下喙都是黑色，雌鸟下喙大部分为橙红色"),
                tr("巢的位置") to tr("土质河岸上挖出的隧道尽头"),
            ),
        )
    },
)

private val ReadingListLinks get() = listOf(
    WebLinkSpec(
        id = "kyoto",
        title = tr("京都町家修缮记录"),
        summary = tr("保留原来的格局，解决屋里暗和冬天返潮"),
        domain = "archnotes.jp",
        url = "https://archnotes.jp/articles/kamogawa-machiya",
        symbolName = "book",
        html = { isDark ->
            buildEditorialHtml(
                isDark = isDark,
                kicker = tr("老房修缮"),
                title = tr("京都町家修缮记录"),
                meta = tr("日本 京都市下京区  |  建造年代 1928 年  |  木造两层"),
                paragraphs = listOf(
                    tr("町家临街的一面很窄，往里很深，中间几间屋子白天也暗。这次保留了原来的栗木地梁和深棕色格子门面，在中庭上方加了一排能打开的高窗，让北面的光照进来。"),
                    tr("鸭川边冬天又湿又冷。地板下的架空层重新铺了竹炭和两层保温板，榻榻米的高度没有变，冬天屋里不再返潮。"),
                ),
                highlights = listOf(
                    tr("面宽与进深") to tr("临街宽 5.4 米，进深 21.8 米，前后各有一个小院"),
                    tr("用到的木料") to tr("柱子用吉野杉，檐廊地板用桧木，拉门糊手工和纸"),
                    tr("夏天通风") to tr("打开前后格子门和天窗，风能从前院穿到后院"),
                ),
            )
        },
    ),
    WebLinkSpec(
        id = "tea",
        title = tr("狮峰龙井的采摘和冲泡"),
        summary = tr("什么时候采、炒茶的火候，以及用玻璃杯怎么泡"),
        domain = "teacraft.cn",
        url = "https://teacraft.cn/notes/spring-longjing",
        symbolName = "leaf",
        html = { isDark ->
            buildEditorialHtml(
                isDark = isDark,
                kicker = tr("风物志"),
                title = tr("狮峰龙井的采摘和冲泡"),
                meta = tr("浙江 杭州西湖产区  |  品种 群体种  |  采摘期 清明前"),
                paragraphs = listOf(
                    tr("白沙泉一带是砂土，山里常有雾，老茶树比平地的晚五到七天发芽。清明前的第一批只采一芽一叶，摊开晾四个小时，散掉青草味再下锅。"),
                    tr("平时喝用敞口的玻璃杯。先倒一点 85℃ 的水把茶叶润湿，闻到豆香后再沿杯壁慢慢加到七分满。不要用开水直接冲，嫩芽会被烫熟。"),
                ),
                highlights = listOf(
                    tr("水温") to tr("85–88℃ 的软水，TDS 在 40–80 mg/L 之间"),
                    tr("茶水比例") to tr("150 毫升水放 3 克茶，能泡三到四次"),
                    tr("存放") to tr("密封避光，放冰箱 0–5℃ 冷藏；拿出来放到室温再开封"),
                ),
            )
        },
    ),
)

private fun buildEditorialHtml(
    isDark: Boolean,
    kicker: String,
    title: String,
    meta: String,
    paragraphs: List<String>,
    highlights: List<Pair<String, String>>,
): String {
    val bg = if (isDark) "#141519" else "#FAF9F6"
    val surface = if (isDark) "#1F2128" else "#FFFFFF"
    val border = if (isDark) "rgba(255,255,255,0.08)" else "rgba(0,0,0,0.07)"
    val fg = if (isDark) "#F2F2F5" else "#1C1C1E"
    val sub = if (isDark) "#A0A2AC" else "#636368"
    val accent = if (isDark) "#5EA8FF" else "#0066CC"
    val bodyHtml = paragraphs.joinToString("") { "<p class=\"p\">$it</p>" }
    val rowsHtml = highlights.joinToString("") { (k, v) ->
        "<div class=\"row\"><div class=\"rk\">$k</div><div class=\"rv\">$v</div></div>"
    }
    return """
<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>$title</title>
<style>
:root{color-scheme:${if (isDark) "dark" else "light"};}
*{box-sizing:border-box;}
html,body{min-height:100%;margin:0;background:$bg;color:$fg;font:15px/1.68 -apple-system,system-ui,sans-serif;}
article{padding:20px 18px 28px;}
.kicker{font-size:12px;font-weight:600;letter-spacing:0.04em;color:$accent;margin-bottom:6px;}
h1{margin:0 0 8px;font-size:20px;line-height:1.32;font-weight:700;}
.meta{font-size:12px;color:$sub;padding-bottom:14px;margin-bottom:14px;border-bottom:1px solid $border;}
.p{margin:0 0 12px;font-size:14.5px;line-height:1.68;color:$fg;}
.box{margin-top:16px;background:$surface;border:1px solid $border;border-radius:14px;padding:4px 14px;}
.row{padding:10px 0;border-bottom:1px solid $border;}
.row:last-child{border-bottom:none;}
.rk{font-size:12px;font-weight:600;color:$sub;margin-bottom:2px;}
.rv{font-size:13.5px;line-height:1.45;color:$fg;}
</style>
</head>
<body>
<article>
<div class="kicker">$kicker</div>
<h1>$title</h1>
<div class="meta">$meta</div>
$bodyHtml
<div class="box">$rowsHtml</div>
</article>
</body>
</html>
    """.trimIndent()
}
