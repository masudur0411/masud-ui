// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudHeroIconButton
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.CatalogGroup
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.pages.DropdownPage
import ui.masud.demo.pages.MaskPage
import ui.masud.demo.pages.MetaballPage
import ui.masud.demo.pages.SliderPage
import ui.masud.effect.content.MasudThemeRevealHost
import ui.masud.effect.content.masudBlur
import ui.masud.effect.content.rememberMasudThemeRevealState
import ui.masud.effect.mask.MasudFadeEdges
import ui.masud.effect.mask.masudProgressiveBlur
import ui.masud.effect.mask.masudScrollEdgeBlur
import ui.masud.effect.metaball.MasudBlob
import ui.masud.effect.metaball.MasudMetaballColors
import ui.masud.effect.metaball.MasudMetaballFrame
import ui.masud.effect.metaball.drawMasudMetaball
import ui.masud.effect.metaball.rememberMasudMetaballRenderer
import ui.masud.effect.overscroll.ProvideMasudOverscroll
import ui.masud.icons.MasudLucide
import ui.masud.icons.MasudLucideIcon
import ui.masud.ios.LocalIosPalette
import ui.masud.ios.MasudIosTheme
import ui.masud.list.MasudListIconTile
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyLargeTitleScaffold
import ui.masud.navigation.MasudNavHost
import ui.masud.navigation.MasudTitleBar
import ui.masud.navigation.rememberMasudNavigator
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.ProvideMasudIcons

@Composable
internal fun EffectsDemo(start: String = "home", onDarkChange: (Boolean) -> Unit = {}) {
    var dark by remember { mutableStateOf(false) }
    LaunchedEffect(dark, onDarkChange) { onDarkChange(dark) }
    val reveal = rememberMasudThemeRevealState()
    val scenes = remember(reveal) {
        listOf(
            CatalogEntry("glass", tr("液态玻璃", "Liquid Glass", "Vidrio líquido"), CatalogGroup.Effects, DemoIcons.VIBRANCY) {
                EffectsGallery(it.title)
            },
            CatalogEntry("blur", tr("模糊", "Blur", "Desenfoque"), CatalogGroup.Effects, DemoIcons.BLUR_FX) {
                BlurScene(it.title)
            },
            CatalogEntry("reveal", tr("主题揭幕", "Theme reveal", "Cambio de tema"), CatalogGroup.Effects, DemoIcons.MOON) {
                RevealScene(it.title) { reveal.reveal { dark = !dark } }
            },
            CatalogEntry("ball", tr("融球与阴影", "Metaball shadows", "Sombras"), CatalogGroup.Effects, DemoIcons.LINK) {
                BallScene(it.title)
            },
        )
    }
    val pages = remember(scenes) { (scenes + OriginalPages).associateBy { it.id } }
    val nav = rememberMasudNavigator(if (start in pages) start else "home")
    MasudThemeRevealHost(reveal, Modifier.fillMaxSize()) {
        MasudIosTheme(isDark = dark, glass = true, blur = true) {
            ProvideMasudIcons(MasudLucide.Provider) {
                ProvideMasudOverscroll {
                    MasudNavHost(nav, Modifier.fillMaxSize(), predictiveBack = true) { route ->
                        val page = pages[route]
                        if (page == null) {
                            MasudLazyLargeTitleScaffold(title = tr("效果", "Effects", "Efectos")) {
                                item { EffectsLinks(scenes) { nav.push(it) } }
                                item { EffectsLinks(OriginalPages) { nav.push(it) } }
                            }
                        } else {
                            page.page(page)
                        }
                    }
                }
            }
        }
    }
}

private val OriginalPages = listOf(
    CatalogEntry("metaball", "融球连接", CatalogGroup.Effects, DemoIcons.METABALL) { MetaballPage(it) },
    CatalogEntry("mask", "渐变遮罩", CatalogGroup.Effects, DemoIcons.MASK) { MaskPage(it) },
    CatalogEntry("dropdown", "选择列表", CatalogGroup.Components, DemoIcons.DROPDOWN) { DropdownPage(it) },
    CatalogEntry("slider", "滑块", CatalogGroup.Components, DemoIcons.SLIDER) { SliderPage(it) },
)

@Composable
private fun EffectsLinks(entries: List<CatalogEntry>, open: (String) -> Unit) {
    val palette = LocalIosPalette.current
    MasudListSection {
        entries.forEach { entry ->
            val color = when (entry.id) {
                "glass" -> palette.teal
                "blur" -> palette.blue
                "reveal" -> palette.indigo
                "ball" -> palette.pink
                "metaball" -> palette.purple
                "mask" -> palette.orange
                "dropdown" -> palette.green
                else -> palette.blue
            }
            MasudListRow(
                title = entry.title,
                onClick = { open(entry.id) },
                leading = {
                    MasudListIconTile(color) { MasudLucideIcon(entry.glyph.name, size = 18.dp) }
                },
                leadingStyle = MasudListLeadingStyle.Tile,
                chevron = true,
            )
        }
    }
}

@Composable
internal fun EffectsTitle(title: String) {
    MasudTitleBar(title = title, navigationIcon = { MasudBackButton(history = ::routeTitle) })
}

@Composable
private fun BlurScene(title: String) {
    Column(Modifier.fillMaxSize().background(MasudDefaults.groupedBackground()).navigationBarsPadding()) {
        EffectsTitle(title)
        Column(Modifier.weight(1f).padding(horizontal = MasudDefaults.PageHorizontalPadding).padding(bottom = 16.dp)) {
            val strip = Modifier.weight(1f).fillMaxWidth()
            BlurStrip(tr("背景", "Background", "Fondo"), strip, Modifier.masudBlur { 7.dp })
            BlurStrip(
                tr("渐进", "Progressive", "Progresivo"),
                strip,
                Modifier.masudProgressiveBlur(MasudFadeEdges(bottom = 112.dp)),
            )
            BlurStrip(tr("滚动边缘", "Scroll edge", "Borde"), strip, Modifier.masudScrollEdgeBlur(top = 72.dp))
        }
    }
}

@Composable
private fun BlurStrip(label: String, modifier: Modifier = Modifier, effectModifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp), style = MasudTheme.textStyles.subhead)
        EffectsPrint(0, Modifier.fillMaxSize().clip(MasudTheme.shapes.extraLarge).then(effectModifier))
    }
}

@Composable
private fun RevealScene(title: String, toggle: () -> Unit) {
    val dark = MasudTheme.colorScheme.isDark
    Box(Modifier.fillMaxSize().background(MasudDefaults.groupedBackground())) {
        EffectsPrint(0, Modifier.fillMaxSize())
        EffectsTitle(title)
        MasudHeroIconButton(onClick = toggle, modifier = Modifier.align(Alignment.Center), size = MasudButtonDefaults.IconSizeHero) {
            MasudLucideIcon(
                if (dark) "sun" else "moon",
                size = 34.dp,
                contentDescription = if (dark) tr("浅色", "Light", "Claro") else tr("深色", "Dark", "Oscuro"),
            )
        }
    }
}

@Composable
private fun BallScene(title: String) {
    val palette = LocalIosPalette.current
    val scheme = MasudTheme.colorScheme
    val renderer = rememberMasudMetaballRenderer()
    val shadow = MasudTheme.shadows.floating.resolve(LocalDensity.current, scheme.isDark)
    val colors = MasudMetaballColors(palette.blue, palette.indigo, scheme.shadow)
    Box(Modifier.fillMaxSize().background(MasudDefaults.groupedBackground())) {
        Canvas(Modifier.fillMaxSize()) {
            val unit = minOf(size.minDimension / 360f, 1.5.dp.toPx())
            val left = center + Offset(-53f, 15f) * unit
            val right = center + Offset(83f, -23f) * unit
            fun circle(at: Offset, radius: Float) = MasudBlob(Rect(at, radius * unit), radius * unit)
            val frame = MasudMetaballFrame(circle(left, 82f), circle(right, 53f), fuse = 60f * unit)
            drawMasudMetaball(renderer, frame, colors, shadow)
        }
        EffectsTitle(title)
    }
}
