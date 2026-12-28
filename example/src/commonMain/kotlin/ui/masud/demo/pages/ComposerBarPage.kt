// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.io.Serializable
import ui.masud.basic.MasudChipGroup
import ui.masud.basic.MasudComposerBar
import ui.masud.basic.MasudComposerIconButton
import ui.masud.basic.MasudComposerReplyBanner
import ui.masud.basic.MasudMessageBubble
import ui.masud.basic.MasudMessageBubbleDefaults
import ui.masud.basic.MasudMessageRow
import ui.masud.basic.MasudRemovableChip
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudToastHost
import ui.masud.basic.MasudToolbarScaffold
import ui.masud.basic.Text
import ui.masud.basic.rememberMasudToastState
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.rememberDemoList
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.effect.elastic.masudPressDeform
import ui.masud.effect.mask.MasudFadeEdges
import ui.masud.effect.mask.MasudFadeMaskDefaults
import ui.masud.effect.mask.masudFadeMask
import ui.masud.effect.overscroll.masudContainedScroll
import ui.masud.effect.overscroll.rememberMasudOverscrollEffect
import ui.masud.list.MasudListRow
import ui.masud.shape.MasudCapsule
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

@Immutable
private data class ComposerChatMessage(
    val id: Int,
    val sender: String,
    val text: String,
    val outgoing: Boolean,
    val replySender: String? = null,
    val replySnippet: String? = null,
    val attachments: List<String> = emptyList(),
) : Serializable

private enum class TrayOption(val icon: DemoIcon, val tone: Tone) {
    Album(DemoIcons.IMAGE, Tone.Primary),
    Camera(DemoIcons.CAMERA, Tone.Secondary),
    File(DemoIcons.NOTE, Tone.Tertiary),
    Location(DemoIcons.PIN, Tone.Primary),
    ;

    val label: String
        get() = when (this) {
            Album -> tr("相册")
            Camera -> tr("拍摄")
            File -> tr("文件")
            Location -> tr("位置")
        }

    val attachmentName: String
        get() = when (this) {
            Album -> tr("IMG_2307.JPG")
            Camera -> tr("IMG_2311.HEIC")
            File -> tr("行程单.PDF")
            Location -> tr("杭州西湖景区")
        }
}

private val InitialMessages get() = listOf(
    ComposerChatMessage(
        id = 1,
        sender = tr("林知夏"),
        text = tr("周六去西湖骑车吗？看天气预报全天都是晴天。"),
        outgoing = false,
    ),
    ComposerChatMessage(
        id = 2,
        sender = tr("我"),
        text = tr("好啊，早上九点在龙翔桥地铁口见？"),
        outgoing = true,
    ),
    ComposerChatMessage(
        id = 3,
        sender = tr("林知夏"),
        text = tr("行，我带相机和野餐垫，中午在草坪上吃三明治。"),
        outgoing = false,
    ),
)

/** 消息输入栏 */
@Composable
fun ComposerBarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val toastState = rememberMasudToastState()
    val density = LocalDensity.current

    val messages = rememberDemoList { InitialMessages }
    var nextId by rememberSaveable { mutableIntStateOf(InitialMessages.size + 1) }
    var draft by rememberSaveable { mutableStateOf("") }
    var trayExpanded by rememberSaveable { mutableStateOf(false) }
    var replyingToId by rememberSaveable { mutableIntStateOf(1) }
    var attachments by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var showVoiceAction by rememberSaveable { mutableStateOf(true) }
    var disabled by rememberSaveable { mutableStateOf(false) }

    val replyingMessage = messages.firstOrNull { it.id == replyingToId }
    val chatListState = rememberLazyListState()
    val chatOverscroll = rememberMasudOverscrollEffect()
    var composerHeightPx by remember { mutableIntStateOf(0) }
    val composerHeightDp = with(density) { composerHeightPx.toDp() }

    var visibleMessages by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(messages.size) {
        if (messages.size > visibleMessages) {
            visibleMessages = messages.size
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    val canSend = draft.isNotBlank() || attachments.isNotEmpty()
    val stageBg = cs.surfaceContainer

    Box(modifier.fillMaxSize()) {
        DemoPanelsPage(entry) {
            panel("stage") {
                DemoSection(
                    title = tr("对话"),
                    padding = 0.dp,
                    footer = tr("点消息气泡引用回复，点加号添加附件。"),
                ) {
                    MasudToolbarScaffold(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(demoPreviewHeight(380.dp))
                            .consumeWindowInsets(WindowInsets.navigationBars.union(WindowInsets.ime)),
                        background = stageBg,
                        toolbar = {
                            MasudComposerBar(
                                value = draft,
                                onValueChange = { draft = it },
                                onSend = {
                                    val body = draft.trim().ifEmpty { tr("已发送附件") }
                                    messages += ComposerChatMessage(
                                        id = nextId++,
                                        sender = tr("我"),
                                        text = body,
                                        outgoing = true,
                                        replySender = replyingMessage?.sender,
                                        replySnippet = replyingMessage?.text,
                                        attachments = attachments,
                                    )
                                    draft = ""
                                    attachments = emptyList()
                                    replyingToId = -1
                                    trayExpanded = false
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .onSizeChanged { composerHeightPx = it.height },
                                enabled = !disabled,
                                canSend = canSend,
                                trayExpanded = trayExpanded,
                                onTrayExpandedChange = { trayExpanded = it },
                                replyBanner = replyingMessage?.let { target ->
                                    {
                                        MasudComposerReplyBanner(
                                            sender = target.sender,
                                            previewText = target.text,
                                            onDismiss = { replyingToId = -1 },
                                        )
                                    }
                                },
                                attachmentsRow = if (attachments.isNotEmpty()) {
                                    {
                                        MasudChipGroup(contentPadding = PaddingValues(0.dp)) {
                                            for (item in attachments) {
                                                MasudRemovableChip(
                                                    label = item,
                                                    onRemove = { attachments = attachments - item },
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    null
                                },
                                secondaryAction = if (showVoiceAction) {
                                    {
                                        MasudComposerIconButton(
                                            onClick = { toastState.show(tr("开始录音")) },
                                            enabled = !disabled,
                                            modifier = Modifier.semantics { contentDescription = tr("语音输入") },
                                        ) {
                                            Glyph(DemoIcons.MIC, LocalContentColor.current, size = 18)
                                        }
                                    }
                                } else {
                                    null
                                },
                                attachmentTray = {
                                    ComposerAttachmentGrid(
                                        onPick = { option ->
                                            if (option.attachmentName !in attachments) {
                                                attachments = attachments + option.attachmentName
                                            }
                                            val name = option.attachmentName
                                            toastState.show(tr("已添加「$name」", "Added “$name”", "Se añadió «$name»"))
                                        },
                                    )
                                },
                            )
                        },
                    ) {
                        LazyColumn(
                            state = chatListState,
                            overscrollEffect = chatOverscroll,
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 14.dp,
                                bottom = (composerHeightDp + 12.dp).coerceAtLeast(72.dp),
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .masudFadeMask(
                                    edges = MasudFadeEdges(top = MasudFadeMaskDefaults.Extent),
                                    amount = { if (chatListState.canScrollBackward) 1f else 0f },
                                )
                                .masudContainedScroll(chatOverscroll),
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                ChatBubbleItem(
                                    message = msg,
                                    onQuote = { replyingToId = msg.id },
                                )
                            }
                        }
                    }
                }
            }

            panel("bubbles") {
                DemoSection(tr("聊天气泡", "Message bubbles", "Burbujas de mensaje"), container = false) { MessageBubbleDemo() }
            }

            panel("settings") {
                DemoSettingsSection(tr("设置")) {
                    MasudListRow(
                        title = tr("引用回复"),
                        subtitle = tr("在输入框上方显示被引用的消息"),
                        trailing = {
                            MasudSwitch(
                                checked = replyingMessage != null,
                                onCheckedChange = { on ->
                                    replyingToId = if (on) messages.firstOrNull()?.id ?: -1 else -1
                                },
                            )
                        },
                    )
                    MasudListRow(
                        title = tr("显示语音按钮"),
                        subtitle = tr("关闭后未输入文字时显示发送按钮"),
                        trailing = { MasudSwitch(showVoiceAction, { showVoiceAction = it }) },
                    )
                    MasudListRow(
                        title = tr("禁用输入栏"),
                        trailing = { MasudSwitch(disabled, { disabled = it }) },
                    )
                }
            }
        }

        MasudToastHost(toastState)
    }
}

@Composable
private fun ChatBubbleItem(message: ComposerChatMessage, onQuote: () -> Unit) {
    val cs = MasudTheme.colorScheme
    val quoteShape = remember { MasudRoundedRectangle(10.dp) }
    val colors = MasudMessageBubbleDefaults.colors(message.outgoing)
    val fg = colors.content
    val subFg = fg.copy(alpha = 0.72f)

    MasudMessageRow(message.outgoing) {
        MasudMessageBubble(
            outgoing = message.outgoing,
            modifier = Modifier
                .masudPressDeform()
                .clickable(
                    remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClick = onQuote,
                ),
            colors = colors,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (!message.outgoing) {
                    Text(
                        message.sender,
                        style = MasudTheme.textStyles.labelSmall.emphasized(),
                        color = cs.primary,
                        maxLines = 1,
                    )
                }
                if (message.replySender != null && message.replySnippet != null) {
                    Row(
                        Modifier
                            .height(IntrinsicSize.Min)
                            .background(
                                if (message.outgoing) fg.copy(alpha = 0.12f) else MasudDefaults.fill(),
                                quoteShape,
                            )
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Spacer(Modifier.width(2.5.dp).fillMaxHeight().background(fg, MasudCapsule))
                        Column {
                            Text(message.replySender, style = MasudTheme.textStyles.labelSmall.emphasized(), color = fg, maxLines = 1)
                            Text(
                                message.replySnippet,
                                style = MasudTheme.textStyles.labelSmall,
                                color = subFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (message.attachments.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (att in message.attachments) {
                            Box(
                                Modifier
                                    .background(
                                        if (message.outgoing) fg.copy(alpha = 0.12f) else MasudDefaults.fill(),
                                        MasudCapsule,
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(att, style = MasudTheme.textStyles.labelSmall, color = fg, maxLines = 1)
                            }
                        }
                    }
                }
                Text(message.text)
            }
        }
    }
}

@Composable
private fun ComposerAttachmentGrid(onPick: (TrayOption) -> Unit) {
    val cs = MasudTheme.colorScheme
    val cardShape = remember { MasudRoundedRectangle(20.dp) }

    Row(
        Modifier
            .fillMaxWidth()
            .background(MasudDefaults.groupedContainer(), cardShape)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (option in TrayOption.entries) {
            Column(
                Modifier
                    .weight(1f)
                    .masudPressDeform()
                    .clickable(
                        remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = { onPick(option) },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AppIcon(option.icon, option.tone.tile(), size = 48.dp, corner = 14.dp)
                Text(
                    option.label,
                    style = MasudTheme.textStyles.footnote,
                    color = cs.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}
