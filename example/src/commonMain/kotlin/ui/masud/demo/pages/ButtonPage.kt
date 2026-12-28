// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudFloatingActionButton
import ui.masud.basic.MasudHeroIconButton
import ui.masud.basic.MasudIconButton
import ui.masud.basic.MasudItem
import ui.masud.basic.MasudLabeledIconButton
import ui.masud.basic.MasudLabeledIconDropdown
import ui.masud.basic.MasudToolbarScaffold
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudCounterText
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

/** 按钮 */
@Composable
fun ButtonPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val spacing = 8.dp
    var playing by rememberSaveable { mutableStateOf(false) }
    var elapsed by rememberSaveable { mutableLongStateOf(84L) }
    var drafts by rememberSaveable { mutableIntStateOf(3) }
    val behavior = MasudButtonDefaults.behavior()
    val tap: () -> Unit = {}

    LaunchedEffect(playing) {
        while (playing) {
            delay(1_000L)
            elapsed++
        }
    }

    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(
                tr("播放控制"),
                container = false,
            ) {
                val displaySmall = MasudTheme.textStyles.displaySmall
                val timeStyle = remember(displaySmall) {
                    displaySmall.copy(fontFeatureSettings = "tnum")
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        MasudCounterText(
                            elapsed,
                            style = timeStyle,
                            format = { "${it / 60}:${"%02d".format(it % 60)}" },
                        )
                        MasudBlurText(
                            if (playing) tr("正在播放第 14 期") else tr("已暂停"),
                            style = MasudTheme.textStyles.subhead,
                            color = MasudTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MasudIconButton(
                            onClick = { elapsed = (elapsed - 15L).coerceAtLeast(0L) },
                            style = MasudButtonStyle.Tonal,
                            size = MasudButtonDefaults.IconSize,
                            behavior = behavior,
                        ) {
                            MasudLucideIcon(
                                "rewind",
                                style = MasudIconStyle.Filled,
                                size = MasudButtonDefaults.IconGlyphMedium,
                                contentDescription = tr("后退 15 秒"),
                            )
                        }
                        MasudHeroIconButton(
                            onClick = { playing = !playing },
                            size = MasudButtonDefaults.IconSizeHero,
                        ) {
                            MasudBlurCrossfade(playing) { isPlaying ->
                                MasudLucideIcon(
                                    if (isPlaying) "pause" else "play",
                                    style = MasudIconStyle.Filled,
                                    size = MasudButtonDefaults.IconGlyphHero,
                                    contentDescription = if (isPlaying) tr("暂停") else tr("播放"),
                                )
                            }
                        }
                        MasudIconButton(
                            onClick = { elapsed += 15L },
                            style = MasudButtonStyle.Tonal,
                            size = MasudButtonDefaults.IconSize,
                            behavior = behavior,
                        ) {
                            MasudLucideIcon(
                                "fast-forward",
                                style = MasudIconStyle.Filled,
                                size = MasudButtonDefaults.IconGlyphMedium,
                                contentDescription = tr("快进 15 秒"),
                            )
                        }
                    }
                }
            }
        }
        panel {
            DemoSection(
                tr("悬浮按钮"),
                container = false,
            ) {
                val cs = MasudTheme.colorScheme
                val stageBg = MasudDefaults.groupedContainer()
                MasudToolbarScaffold(
                    toolbar = {
                        MasudFloatingActionButton(
                            onClick = { drafts++ },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(MasudDefaults.PageHorizontalPadding),
                        ) {
                            MasudLucideIcon(
                                "plus",
                                size = MasudButtonDefaults.IconGlyphFloating,
                                contentDescription = tr("新建速记"),
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(MasudRoundedRectangle(26.dp)),
                    background = stageBg,
                ) {
                    Column(
                        Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(tr("随手记"), style = MasudTheme.textStyles.body.emphasized(), color = cs.onSurface)
                            MasudCounterText(
                                drafts.toLong(),
                                style = MasudTheme.textStyles.subhead,
                                color = cs.primary,
                                format = { if (it == 1L) tr("1 条", "1 note", "1 nota") else tr("$it 条", "$it notes", "$it notas") },
                            )
                        }
                        Text(
                            tr("买两袋中深烘咖啡豆，顺路去楼下驿站把周末到的包裹取回来。"),
                            style = MasudTheme.textStyles.subhead,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        panel {
            DemoSection(
                tr("样式"),
                container = false,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudButton(tap, style = MasudButtonStyle.Filled, behavior = behavior) { Text(tr("保存")) }
                    MasudButton(tap, style = MasudButtonStyle.Tonal, behavior = behavior) { Text(tr("导出")) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudButton(tap, style = MasudButtonStyle.Outlined, behavior = behavior) { Text(tr("描边")) }
                    MasudButton(tap, style = MasudButtonStyle.Text, behavior = behavior) { Text(tr("稍后")) }
                }
                // 主题没开液态玻璃时，玻璃样式退回填充、色调
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudButton(tap, style = MasudButtonStyle.ProminentGlass, behavior = behavior) { Text(tr("玻璃填充")) }
                    MasudButton(tap, style = MasudButtonStyle.Glass, behavior = behavior) { Text(tr("玻璃")) }
                }
            }
        }
        panel {
            DemoSection(
                tr("带文字的图标按钮", "Labeled icon buttons", "Botones de icono con texto"),
                container = false,
            ) {
                PhotoActions()
            }
        }
        panel {
            DemoSection(
                tr("加载中", "Loading", "Cargando"),
                container = false,
            ) {
                LoadingButtonDemo()
            }
        }
        panel {
            DemoSection(
                tr("危险操作", "Destructive actions", "Acciones destructivas"),
                container = false,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudButton(tap, colors = MasudButtonDefaults.destructiveColors(), behavior = behavior) {
                        Text(tr("删除照片", "Delete photo", "Eliminar foto"))
                    }
                    MasudButton(
                        tap,
                        style = MasudButtonStyle.Tonal,
                        colors = MasudButtonDefaults.destructiveColors(MasudButtonStyle.Tonal),
                        behavior = behavior,
                    ) { Text(tr("退出登录", "Sign out", "Cerrar sesión")) }
                }
            }
        }
        panel {
            DemoSection(
                tr("按钮组"),
                container = false,
            ) {
                val groupBehavior = MasudButtonDefaults.groupBehavior()
                MasudButtonGroup(spacing = spacing, behavior = groupBehavior) {
                    listOf(
                        DemoIcons.SHARE to tr("分享"),
                        DemoIcons.EDIT to tr("编辑"),
                        DemoIcons.PIN to tr("置顶"),
                        DemoIcons.TRASH to tr("删除"),
                    ).forEach { (icon, _) ->
                        MasudIconButton(tap, style = MasudButtonStyle.Glass, behavior = behavior) {
                            Glyph(icon, LocalContentColor.current, size = 22)
                        }
                    }
                }
                MasudButtonGroup(spacing = spacing, behavior = groupBehavior) {
                    listOf(tr("粗体"), tr("斜体"), tr("下划线")).forEach { t ->
                        MasudButton(tap, style = MasudButtonStyle.Glass, behavior = behavior) { Text(t) }
                    }
                }
                // 样式不同的按钮不融合
                MasudButtonGroup(spacing = spacing, behavior = groupBehavior) {
                    MasudButton(tap, style = MasudButtonStyle.Glass, behavior = behavior) { Text(tr("取消")) }
                    MasudButton(tap, style = MasudButtonStyle.ProminentGlass, behavior = behavior) { Text(tr("完成")) }
                }
            }
        }
    }
}

@Composable
private fun PhotoActions() {
    var favorite by rememberSaveable { mutableStateOf(false) }
    var moreOpen by remember { mutableStateOf(false) }
    val copyLink = tr("拷贝链接", "Copy link", "Copiar enlace")
    val delete = tr("删除", "Delete", "Eliminar")
    val items = remember(copyLink, delete) {
        persistentListOf(
            MasudItem(copyLink, icon = { Glyph(DemoIcons.LINK, it) }),
            MasudItem(delete, destructive = true, icon = { Glyph(DemoIcons.TRASH, it) }),
        )
    }
    Row(Modifier.fillMaxWidth()) {
        MasudLabeledIconButton(
            onClick = {},
            label = tr("分享", "Share", "Compartir"),
            modifier = Modifier.weight(1f),
        ) { Glyph(DemoIcons.SHARE, LocalContentColor.current) }
        MasudLabeledIconButton(
            onClick = { favorite = !favorite },
            label = if (favorite) tr("取消收藏", "Unfavorite", "Quitar favorito") else tr("收藏", "Favorite", "Favorito"),
            modifier = Modifier.weight(1f),
        ) { Glyph(DemoIcons.HEART, LocalContentColor.current, filled = favorite) }
        MasudLabeledIconButton(
            onClick = {},
            label = tr("下载原图", "Download original", "Descargar original"),
            modifier = Modifier.weight(1f),
        ) { MasudLucideIcon("download", size = MasudButtonDefaults.IconGlyphMedium) }
        MasudLabeledIconDropdown(
            expanded = moreOpen,
            onExpandedChange = { moreOpen = it },
            items = items,
            onItemClick = {},
            label = tr("更多", "More", "Más"),
            modifier = Modifier.weight(1f),
        ) { MasudLucideIcon("ellipsis", size = MasudButtonDefaults.IconGlyphMedium) }
    }
}
