// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudAvatar
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudIconButton
import ui.masud.basic.MasudShareAction
import ui.masud.basic.MasudShareContact
import ui.masud.basic.MasudSharePreview
import ui.masud.basic.MasudShareSheet
import ui.masud.basic.MasudShareSheetDefaults
import ui.masud.basic.MasudShareTarget
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudToastHost
import ui.masud.basic.Text
import ui.masud.basic.masudSheetBackdrop
import ui.masud.basic.rememberMasudToastState
import ui.masud.basic.rememberSaveableMasudSheetState
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.list.MasudListButton
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

private enum class SharePreset(val icon: DemoIcon, val tone: Tone) {
    Photo(DemoIcons.IMAGE, Tone.Primary),
    Document(DemoIcons.NOTE, Tone.Secondary),
    WebLink(DemoIcons.BROWSER, Tone.Tertiary),
    ;

    val label: String
        get() = when (this) {
            Photo -> tr("照片")
            Document -> tr("文档")
            WebLink -> tr("链接")
        }

    val title: String
        get() = when (this) {
            Photo -> tr("IMG_4821.HEIC")
            Document -> tr("旅行预算表.pdf")
            WebLink -> "fieldjournal.org/trails"
        }

    val subtitle: String
        get() = when (this) {
            Photo -> tr("4032 × 3024，实况照片")
            Document -> tr("PDF 文档，共 6 页")
            WebLink -> tr("杭州周边徒步路线")
        }

    val optionsLabel: String
        get() = when (this) {
            Photo -> tr("选项")
            Document -> tr("格式")
            WebLink -> tr("发送方式")
        }
}

@Immutable
private class ActionMeta(
    val id: String,
    val label: String,
    val subtitle: String? = null,
    val group: Int = 0,
    val destructive: Boolean = false,
    val icon: DemoIcon,
)

private val DefaultPinnedIds = listOf("copy", "save", "qrcode")
private val DefaultUnpinnedIds = listOf("bookmark", "pin-home", "find", "print", "hide")

private val AllActionCatalog get() = listOf(
    ActionMeta("copy", tr("拷贝"), group = 0, icon = DemoIcons.COPY),
    ActionMeta("save", tr("存储到文件"), subtitle = tr("云盘或本地文件夹"), group = 0, icon = DemoIcons.NOTE),
    ActionMeta("qrcode", tr("生成二维码"), group = 0, icon = DemoIcons.QR_CODE),
    ActionMeta("bookmark", tr("添加书签"), group = 1, icon = DemoIcons.STAR),
    ActionMeta("pin-home", tr("添加到主屏幕"), group = 1, icon = DemoIcons.PIN),
    ActionMeta("find", tr("在页面中查找"), group = 1, icon = DemoIcons.SEARCH),
    ActionMeta("print", tr("打印"), group = 2, icon = DemoIcons.SCAN),
    ActionMeta("hide", tr("不感兴趣"), group = 2, destructive = true, icon = DemoIcons.FLAG),
).associateBy { it.id }

/** 分享面板 */
@Composable
fun ShareSheetPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val sheetState = rememberSaveableMasudSheetState()
    val toastState = rememberMasudToastState()
    val cs = MasudTheme.colorScheme

    var preset by rememberSaveable { mutableStateOf(SharePreset.Photo) }
    var dismissOnSelect by rememberSaveable { mutableStateOf(true) }
    var showContacts by rememberSaveable { mutableStateOf(true) }
    var pinnedIds by rememberSaveable { mutableStateOf(DefaultPinnedIds) }
    var unpinnedIds by rememberSaveable { mutableStateOf(DefaultUnpinnedIds) }

    val contacts = remember(cs) {
        persistentListOf(
            MasudShareContact(
                id = "lin",
                name = tr("林知夏"),
                channelLabel = tr("隔空投送"),
                avatar = {
                    MasudAvatar(
                        initials = tr("知夏"),
                        size = MasudShareSheetDefaults.ContactAvatarSize,
                        background = SolidColor(cs.primaryContainer),
                        contentColor = cs.onPrimaryContainer,
                    )
                },
                badge = { AppIcon(DemoIcons.WIFI, Tone.Primary.tile(), size = 17.dp, corner = 8.5.dp) },
                onClick = { toastState.show(tr("已隔空投送给林知夏")) },
            ),
            MasudShareContact(
                id = "zhou",
                name = tr("周予安"),
                channelLabel = tr("信息"),
                avatar = {
                    MasudAvatar(
                        initials = tr("予安"),
                        size = MasudShareSheetDefaults.ContactAvatarSize,
                        background = SolidColor(cs.secondaryContainer),
                        contentColor = cs.onSecondaryContainer,
                    )
                },
                badge = { AppIcon(DemoIcons.CHAT, Tone.Secondary.tile(), size = 17.dp, corner = 8.5.dp) },
                onClick = { toastState.show(tr("已发送给周予安")) },
            ),
            MasudShareContact(
                id = "group",
                name = tr("周末徒步群"),
                channelLabel = tr("信息"),
                avatar = {
                    MasudAvatar(
                        initials = tr("徒步"),
                        size = MasudShareSheetDefaults.ContactAvatarSize,
                        background = SolidColor(cs.tertiaryContainer),
                        contentColor = cs.onTertiaryContainer,
                    )
                },
                badge = { AppIcon(DemoIcons.CHAT, Tone.Secondary.tile(), size = 17.dp, corner = 8.5.dp) },
                onClick = { toastState.show(tr("已转发到周末徒步群")) },
            ),
            MasudShareContact(
                id = "chen",
                name = tr("陈默"),
                channelLabel = tr("附近的设备"),
                avatar = {
                    MasudAvatar(
                        initials = tr("陈默", "CM", "CM"),
                        size = MasudShareSheetDefaults.ContactAvatarSize,
                        background = SolidColor(cs.surfaceContainerHighest),
                        contentColor = cs.onSurface,
                    )
                },
                badge = { AppIcon(DemoIcons.PHONE, Tone.Primary.tile(), size = 17.dp, corner = 8.5.dp) },
                onClick = { toastState.show(tr("正在发送给陈默")) },
            ),
            MasudShareContact(
                id = "su",
                name = tr("苏晚"),
                channelLabel = tr("信息"),
                avatar = { MasudAvatar(initials = tr("苏晚", "SW", "SW"), size = MasudShareSheetDefaults.ContactAvatarSize) },
                badge = { AppIcon(DemoIcons.CHAT, Tone.Secondary.tile(), size = 17.dp, corner = 8.5.dp) },
                onClick = { toastState.show(tr("已发送给苏晚")) },
            ),
        )
    }

    val targets = remember {
        persistentListOf(
            MasudShareTarget(
                id = "airdrop",
                label = tr("隔空投送"),
                icon = {
                    AppIcon(
                        glyph = DemoIcons.WIFI,
                        colors = Tone.Primary.tile(),
                        size = MasudShareSheetDefaults.TargetIconSize,
                        corner = MasudShareSheetDefaults.TargetIconCorner,
                    )
                },
                onClick = { toastState.show(tr("已打开隔空投送")) },
            ),
            MasudShareTarget(
                id = "messages",
                label = tr("信息"),
                icon = {
                    AppIcon(
                        glyph = DemoIcons.CHAT,
                        colors = Tone.Secondary.tile(),
                        size = MasudShareSheetDefaults.TargetIconSize,
                        corner = MasudShareSheetDefaults.TargetIconCorner,
                    )
                },
                onClick = { toastState.show(tr("已新建信息")) },
            ),
            MasudShareTarget(
                id = "notes",
                label = tr("备忘录"),
                icon = {
                    AppIcon(
                        glyph = DemoIcons.NOTE,
                        colors = Tone.Tertiary.tile(),
                        size = MasudShareSheetDefaults.TargetIconSize,
                        corner = MasudShareSheetDefaults.TargetIconCorner,
                    )
                },
                onClick = { toastState.show(tr("已存到备忘录")) },
            ),
            MasudShareTarget(
                id = "link-share",
                label = tr("拷贝链接"),
                icon = {
                    AppIcon(
                        glyph = DemoIcons.LINK,
                        colors = Tone.Neutral.tile(),
                        size = MasudShareSheetDefaults.TargetIconSize,
                        corner = MasudShareSheetDefaults.TargetIconCorner,
                    )
                },
                onClick = { toastState.show(tr("已拷贝链接")) },
            ),
            MasudShareTarget(
                id = "browser",
                label = tr("浏览器"),
                icon = {
                    AppIcon(
                        glyph = DemoIcons.BROWSER,
                        colors = Tone.Primary.tile(),
                        size = MasudShareSheetDefaults.TargetIconSize,
                        corner = MasudShareSheetDefaults.TargetIconCorner,
                    )
                },
                onClick = { toastState.show(tr("已在浏览器中打开")) },
            ),
        )
    }

    val actions = remember(pinnedIds, unpinnedIds, preset) {
        buildList {
            for (id in pinnedIds) {
                val meta = AllActionCatalog[id] ?: continue
                add(
                    MasudShareAction(
                        id = meta.id,
                        label = meta.label,
                        subtitle = meta.subtitle,
                        destructive = meta.destructive,
                        pinned = true,
                        group = meta.group,
                        icon = { tint -> Glyph(meta.icon, tint) },
                        onClick = { toastState.show(tr("已执行「${meta.label}」", "${meta.label} done", "${meta.label}: hecho")) },
                    ),
                )
            }
            for (id in unpinnedIds) {
                val meta = AllActionCatalog[id] ?: continue
                add(
                    MasudShareAction(
                        id = meta.id,
                        label = meta.label,
                        subtitle = meta.subtitle,
                        destructive = meta.destructive,
                        pinned = false,
                        group = meta.group,
                        icon = { tint -> Glyph(meta.icon, tint) },
                        onClick = { toastState.show(tr("已执行「${meta.label}」", "${meta.label} done", "${meta.label}: hecho")) },
                    ),
                )
            }
        }.toImmutableList()
    }

    val preview = remember(preset) {
        MasudSharePreview(
            title = preset.title,
            subtitle = preset.subtitle,
            optionsLabel = preset.optionsLabel,
            onOptionsClick = {
                toastState.show(tr("已打开${preset.optionsLabel}", "Opened ${preset.optionsLabel}", "${preset.optionsLabel} abierto"))
            },
            thumbnail = {
                AppIcon(
                    glyph = preset.icon,
                    colors = preset.tone.tile(),
                    size = MasudShareSheetDefaults.PreviewThumbnailSize,
                    corner = MasudShareSheetDefaults.PreviewThumbnailCorner,
                )
            },
        )
    }

    val orderModified = pinnedIds != DefaultPinnedIds || unpinnedIds != DefaultUnpinnedIds

    Box(modifier.fillMaxSize()) {
        DemoPanelsPage(entry, Modifier.masudSheetBackdrop(sheetState)) {
            panel("preview") {
                DemoSection(
                    title = tr("分享内容"),
                    footer = tr("往上拉展开全屏，点面板底部的「编辑操作…」调整常用项。"),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AppIcon(preset.icon, preset.tone.tile(), size = 52.dp, corner = 14.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                preset.title,
                                style = MasudTheme.textStyles.body.emphasized(),
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                preset.subtitle,
                                style = MasudTheme.textStyles.footnote,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    MasudIconButton(
                        onClick = { sheetState.show() },
                        modifier = Modifier.align(Alignment.CenterHorizontally).semantics { contentDescription = tr("分享") },
                        style = MasudButtonStyle.Filled,
                    ) { Glyph(DemoIcons.SHARE, LocalContentColor.current) }
                }
            }

            panel("settings") {
                DemoSettingsSection(tr("设置")) {
                    Toggles(
                        label = tr("内容"),
                        options = SharePreset.entries.map { it.label to it },
                        value = preset,
                        onChange = { preset = it },
                    )
                    MasudListRow(
                        title = tr("显示最近联系人"),
                        trailing = { MasudSwitch(showContacts, { showContacts = it }) },
                    )
                    MasudListRow(
                        title = tr("点选后自动关闭"),
                        trailing = { MasudSwitch(dismissOnSelect, { dismissOnSelect = it }) },
                    )
                }
            }

            panel("favorites") {
                MasudListSection(
                    header = tr("常用操作"),
                ) {
                    if (pinnedIds.isEmpty()) {
                        MasudListRow(title = tr("没有常用操作"), enabled = false)
                    } else {
                        pinnedIds.forEachIndexed { idx, id ->
                            val meta = AllActionCatalog[id] ?: return@forEachIndexed
                            MasudListRow(
                                title = meta.label,
                                value = tr("第 ${idx + 1} 项", "#${idx + 1}", "N.º ${idx + 1}"),
                                leading = { Glyph(meta.icon, cs.primary) },
                            )
                        }
                    }
                    if (orderModified) {
                        MasudListButton(
                            text = tr("恢复默认顺序"),
                            onClick = {
                                pinnedIds = DefaultPinnedIds
                                unpinnedIds = DefaultUnpinnedIds
                                toastState.show(tr("已恢复默认顺序"))
                            },
                        )
                    }
                }
            }
        }

        MasudShareSheet(
            state = sheetState,
            preview = preview,
            contacts = if (showContacts) contacts else persistentListOf(),
            targets = targets,
            actions = actions,
            dismissOnSelect = dismissOnSelect,
            onActionsOrderChange = { updated ->
                pinnedIds = updated.filter { it.pinned }.map { it.id }
                unpinnedIds = updated.filter { !it.pinned }.map { it.id }
            },
        )

        MasudToastHost(toastState)
    }
}
