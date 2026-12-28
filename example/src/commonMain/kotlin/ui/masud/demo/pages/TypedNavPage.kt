// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.Code
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.effect.elastic.masudPressDeform
import ui.masud.effect.glow.masudPressGlow
import ui.masud.effect.glow.rememberMasudGlowState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.LocalMasudNavTitleSharedKey
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.navigation.MasudPageTransition
import ui.masud.navigation.masudNavSharedElement
import ui.masud.navigation.masudNavSource
import ui.masud.navigation.typed.MasudTypedNavHost
import ui.masud.navigation.typed.MasudTypedNavigator
import ui.masud.navigation.typed.rememberMasudTypedNavigator
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

@Serializable
private object TypedMenuKey

@Serializable
private data class TypedDetailKey(val id: Long)

@Serializable
private data class TypedCardKey(val album: String)

private const val TypedSourceKey = "typednav.source.coast"
private const val TypedCoverKey = "typednav.cover.coast"
private const val TypedTitleKey = "typednav.title.coast"
private const val TypedBarAction = "typednav.action"

private val TypedSourceCardShape = MasudRoundedRectangle(MasudListDefaults.SectionCorner)
private val TypedSourceCoverShape = MasudRoundedRectangle(MasudListDefaults.SectionCorner - MasudListDefaults.RowPadding)

/** 类型化导航：key 即路由，整页自成一个演示栈 */
@Composable
fun TypedNavPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val nav = rememberMasudTypedNavigator(TypedMenuKey)
    MasudTypedNavHost(nav, modifier = modifier) {
        entry<TypedMenuKey> { TypedNavMenu(entry, nav) }
        entry<TypedDetailKey> { key -> TypedNavDetail(nav, key) }
        entry<TypedCardKey> { key -> TypedCardDetail(nav, key) }
    }
}

@Composable
private fun TypedNavMenu(entry: CatalogEntry, nav: MasudTypedNavigator) {
    val scope = rememberCoroutineScope()
    DemoPage(
        entry,
        actions = { TypedStarBarButton() },
    ) {
        demoItem {
            MasudListSection(
                header = tr("类型化推入"),
                footer = tr("往右滑返回；长按返回按钮跳回更早的一页。"),
            ) {
                TypedMenuRow(tr("推入详情页"), value = "DetailKey(1)") { nav.push(TypedDetailKey(1)) }
                TypedMenuRow(tr("连续推入三页"), value = "DetailKey(1..3)") {
                    scope.launch {
                        for (i in 1..3) {
                            nav.push(TypedDetailKey(i.toLong()))
                            delay(120)
                        }
                    }
                }
            }
        }
        demoItem {
            DemoSection(
                tr("从卡片展开"),
                container = false,
                cards = true,
            ) {
                TypedSourceCard(onClick = { nav.push(TypedCardKey("coast"), MasudPageTransition.IosZoom, from = TypedSourceKey) })
            }
        }
        demoItem {
            DemoSection(tr("用法")) {
                Code(
                    "val nav = rememberMasudTypedNavigator(HomeKey)\n" +
                        "MasudTypedNavHost(nav) {\n" +
                        "    entry<HomeKey> { … }\n" +
                        "    entry<DetailKey> { nav.push(DetailKey(id)) }\n" +
                        "}",
                )
            }
        }
    }
}

@Composable
private fun TypedNavDetail(nav: MasudTypedNavigator, key: TypedDetailKey) {
    MasudLazyCompactTitleScaffold(
        title = tr("详情 ${key.id}", "Detail ${key.id}", "Detalle ${key.id}"),
        navigationIcon = {
            MasudBackButton(history = { route -> nav.decodeRoute(route)?.let(::typedNavTitle) ?: route })
        },
        actions = { TypedStarBarButton() },
    ) {
        demoItem {
            MasudListSection(
                header = tr("key 数据"),
            ) {
                MasudListRow(tr("id"), value = key.id.toString())
                MasudListRow(tr("路由"), value = nav.masudNavigator.current.substringAfter(':'))
                MasudListRow(
                    tr("再推一页"),
                    value = "DetailKey(${key.id + 1})",
                    chevron = true,
                    onClick = { nav.push(TypedDetailKey(key.id + 1)) },
                )
            }
        }
    }
}

@Composable
private fun TypedCardDetail(nav: MasudTypedNavigator, key: TypedCardKey) {
    val tile = Tone.Tertiary.tile()
    CompositionLocalProvider(LocalMasudNavTitleSharedKey provides TypedTitleKey) {
        MasudLazyCompactTitleScaffold(
            title = typedAlbumTitle(key.album),
            navigationIcon = {
                MasudBackButton(history = { route -> nav.decodeRoute(route)?.let(::typedNavTitle) ?: route })
            },
            actions = { TypedStarBarButton() },
        ) {
            demoItem(key = "cover") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .masudNavSharedElement(TypedCoverKey, shape = TypedSourceCardShape)
                        .background(tile.container, TypedSourceCardShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Glyph(DemoIcons.SUN, tile.content, size = 84, filled = true)
                }
            }
            demoItem(key = "meta") {
                MasudListSection(header = tr("详情"), footer = tr("往右滑可跟手缩回原卡片。")) {
                    MasudListRow(tr("地点"), value = tr("东山岛"))
                    MasudListRow(tr("日期"), value = tr("5 月 12 日"))
                    MasudListRow(tr("数量"), value = tr("18 张"))
                }
            }
        }
    }
}

@Composable
private fun TypedStarBarButton() {
    var starred by rememberSaveable { mutableStateOf(false) }
    MasudBarIconButton(onClick = { starred = !starred }, navId = TypedBarAction, contentKey = "star") {
        MasudLucideIcon(
            "star",
            style = if (starred) MasudIconStyle.Filled else MasudIconStyle.Outline,
            contentDescription = tr("收藏"),
        )
    }
}

@Composable
private fun TypedMenuRow(title: String, value: String, onClick: () -> Unit) {
    MasudListRow(
        title,
        onClick = onClick,
        value = value,
        chevron = true,
        leadingStyle = MasudListLeadingStyle.Tile,
        leading = {
            AppIcon(DemoIcons.TYPED_NAV, Tone.Primary.tile(), MasudListDefaults.LeadingSize, corner = MasudListDefaults.LeadingCorner)
        },
    )
}

@Composable
private fun TypedSourceCard(onClick: () -> Unit) {
    val bg = MasudDefaults.groupedContainer()
    val glow = rememberMasudGlowState()
    val tile = Tone.Tertiary.tile()
    Row(
        Modifier
            .fillMaxWidth()
            .masudPressDeform()
            .masudNavSource(TypedSourceKey, MasudListDefaults.SectionCorner, bg)
            .background(bg, TypedSourceCardShape)
            .masudPressGlow(glow, TypedSourceCardShape)
            .catalogTarget(TypedSourceCardShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(MasudListDefaults.RowPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MasudListDefaults.RowPadding),
    ) {
        Box(
            Modifier
                .size(width = 96.dp, height = 60.dp)
                .masudNavSharedElement(TypedCoverKey, shape = TypedSourceCoverShape)
                .background(tile.container, TypedSourceCoverShape),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(DemoIcons.SUN, tile.content, size = 28, filled = true)
        }
        Column(Modifier.weight(1f)) {
            Text(
                tr("海岸日出"),
                style = MasudTheme.textStyles.navTitle,
                color = MasudTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.masudNavSharedElement(TypedTitleKey, contentScale = ContentScale.Fit),
            )
            Text(
                tr("18 张照片"),
                style = MasudTheme.textStyles.subhead,
                color = MasudTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Glyph(DemoIcons.CHEVRON_RIGHT, MasudListDefaults.colors().chevron, size = 18)
    }
}

private fun typedNavTitle(key: Any): String = when (key) {
    TypedMenuKey -> tr("类型化导航", "Typed Navigation", "Navegación tipada")
    is TypedDetailKey -> tr("详情 ${key.id}", "Detail ${key.id}", "Detalle ${key.id}")
    is TypedCardKey -> typedAlbumTitle(key.album)
    else -> key.toString()
}

private fun typedAlbumTitle(album: String): String = when (album) {
    "coast" -> tr("海岸日出")
    else -> album
}
