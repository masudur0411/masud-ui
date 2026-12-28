// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudSwitch
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhoto
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.demoPhoto
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.routeTitle
import ui.masud.demo.tr
import ui.masud.list.MasudListCard
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.navigation.MasudNavigator
import ui.masud.navigation.MasudPageTransition
import ui.masud.navigation.masudNavSource
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

internal const val PageTransitionsRoutePrefix = "page-transitions/"

/** 页面切换动画全预设独立演示页（Android 与桌面端共用） */
@Composable
fun PageTransitionsPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val nav = MasudNavigator.current
    var slowMotion by rememberSaveable { mutableStateOf(false) }
    val targetScale = if (slowMotion) 3f else 1f
    val platformDefault = MasudPageTransition.PlatformDefault

    SideEffect {
        nav?.durationScale = targetScale
    }
    DisposableEffect(nav) {
        onDispose {
            if (nav != null && nav.backStack.none { it == "page-transitions" || it.startsWith(PageTransitionsRoutePrefix) }) {
                nav.durationScale = 1f
            }
        }
    }

    DemoPanelsPage(entry, modifier) {
        panel(key = "speed-and-desktop") {
            MasudListSection {
                MasudListRow(
                    title = tr("放慢 3 倍", "3x slow motion", "Cámara lenta 3x"),
                    onClick = {
                        val next = !slowMotion
                        slowMotion = next
                        nav?.durationScale = if (next) 3f else 1f
                    },
                    toggleableState = ToggleableState(slowMotion),
                    role = Role.Switch,
                    trailing = {
                        MasudSwitch(checked = slowMotion, onCheckedChange = null)
                    },
                )
            }

            MasudListSection(
                header = tr("桌面", "Desktop", "Escritorio"),
            ) {
                PresetRow(
                    spec = presetDemoSpec(MasudPageTransition.DesktopVertical),
                    platformDefault = platformDefault,
                    onClick = {
                        nav?.push(
                            "$PageTransitionsRoutePrefix${MasudPageTransition.DesktopVertical.name}",
                            MasudPageTransition.DesktopVertical,
                        )
                    },
                )
            }
        }

        panel(key = "card-morph") {
            DemoSection(
                title = tr("从卡片展开", "Expand from card", "Expandir desde tarjeta"),
                container = false,
                cards = true,
            ) {
                val cardLiftSpec = presetDemoSpec(MasudPageTransition.MasudCardLift)
                val cardLiftSourceKey = "page-transitions.source.masud-card-lift"
                MasudListCard(
                    modifier = Modifier.masudNavSource(
                        key = cardLiftSourceKey,
                        cornerRadius = MasudListDefaults.SectionCorner,
                        color = MasudDefaults.groupedContainer(),
                    ),
                ) {
                    PresetRow(
                        spec = cardLiftSpec,
                        platformDefault = platformDefault,
                        onClick = {
                            nav?.push(
                                route = "$PageTransitionsRoutePrefix${MasudPageTransition.MasudCardLift.name}",
                                transition = MasudPageTransition.MasudCardLift,
                                from = cardLiftSourceKey,
                            )
                        },
                    )
                }

                val zoomSpec = presetDemoSpec(MasudPageTransition.IosZoom)
                val zoomSourceKey = "page-transitions.source.ios-zoom"
                MasudListCard(
                    modifier = Modifier.masudNavSource(
                        key = zoomSourceKey,
                        cornerRadius = MasudListDefaults.SectionCorner,
                        color = MasudDefaults.groupedContainer(),
                    ),
                ) {
                    PresetRow(
                        spec = zoomSpec,
                        platformDefault = platformDefault,
                        onClick = {
                            nav?.push(
                                route = "$PageTransitionsRoutePrefix${MasudPageTransition.IosZoom.name}",
                                transition = MasudPageTransition.IosZoom,
                                from = zoomSourceKey,
                            )
                        },
                    )
                }

                val containerSpec = presetDemoSpec(MasudPageTransition.MaterialContainerTransform)
                val containerSourceKey = "page-transitions.source.m3-container"
                MasudListCard(
                    modifier = Modifier.masudNavSource(
                        key = containerSourceKey,
                        cornerRadius = MasudListDefaults.SectionCorner,
                        color = MasudDefaults.groupedContainer(),
                    ),
                ) {
                    PresetRow(
                        spec = containerSpec,
                        platformDefault = platformDefault,
                        onClick = {
                            nav?.push(
                                route = "$PageTransitionsRoutePrefix${MasudPageTransition.MaterialContainerTransform.name}",
                                transition = MasudPageTransition.MaterialContainerTransform,
                                from = containerSourceKey,
                            )
                        },
                    )
                }
            }
        }

        panel(key = "ios") {
            MasudListSection(
                header = tr("Masud", "Masud", "Masud"),
            ) {
                listOf(
                    MasudPageTransition.MasudDepthPush,
                    MasudPageTransition.MasudBottomPush,
                    MasudPageTransition.MasudBlurFade,
                ).forEach { preset ->
                    val spec = presetDemoSpec(preset)
                    PresetRow(
                        spec = spec,
                        platformDefault = platformDefault,
                        onClick = { nav?.push("$PageTransitionsRoutePrefix${preset.name}", preset) },
                    )
                }
            }

            MasudListSection(
                header = tr("iOS", "iOS", "iOS"),
            ) {
                listOf(
                    MasudPageTransition.IosPush,
                    MasudPageTransition.IosModal,
                    MasudPageTransition.IosCover,
                ).forEach { preset ->
                    val spec = presetDemoSpec(preset)
                    PresetRow(
                        spec = spec,
                        platformDefault = platformDefault,
                        onClick = { nav?.push("$PageTransitionsRoutePrefix${preset.name}", preset) },
                    )
                }
            }
        }

        panel(key = "material3") {
            MasudListSection(
                header = tr("Material 3", "Material 3", "Material 3"),
            ) {
                listOf(
                    MasudPageTransition.MaterialSharedAxisX,
                    MasudPageTransition.MaterialSharedAxisY,
                    MasudPageTransition.MaterialSharedAxisZ,
                    MasudPageTransition.MaterialFadeThrough,
                    MasudPageTransition.MaterialFade,
                ).forEach { preset ->
                    val spec = presetDemoSpec(preset)
                    PresetRow(
                        spec = spec,
                        platformDefault = platformDefault,
                        onClick = { nav?.push("$PageTransitionsRoutePrefix${preset.name}", preset) },
                    )
                }
            }
        }
    }
}

/** 各转场打开的详情页：一张照片，方便看清位移、缩放和圆角 */
@Composable
fun PageTransitionDetailPage(presetKey: String, modifier: Modifier = Modifier) {
    val preset = MasudPageTransition.entries.firstOrNull { it.name.equals(presetKey, ignoreCase = true) }
        ?: MasudPageTransition.PlatformDefault
    val spec = presetDemoSpec(preset)
    val photos = remember(spec.photo) { listOf(spec.photo) }
    val loaded = rememberDemoPhotos(photos)

    MasudLazyCompactTitleScaffold(
        title = spec.rowTitle,
        modifier = modifier,
        navigationIcon = { MasudBackButton(history = ::routeTitle) },
    ) {
        demoItem(key = "photo") {
            DemoPhotoImage(
                spec.photo,
                loaded,
                Modifier
                    .fillMaxWidth()
                    .demoPreviewHeight(0.9f, 440.dp)
                    .clip(MasudTheme.shapes.extraLarge),
            )
        }
        demoItem(key = "preset") {
            MasudListSection {
                MasudListRow(title = tr("照片"), value = spec.photo.title)
                MasudListRow(title = "MasudPageTransition", value = preset.name)
            }
        }
    }
}

internal fun pageTransitionRouteTitle(presetKey: String): String {
    val preset = MasudPageTransition.entries.firstOrNull { it.name.equals(presetKey, ignoreCase = true) }
        ?: return presetKey
    return presetDemoSpec(preset).rowTitle
}

@Composable
private fun PresetRow(spec: PresetDemoSpec, platformDefault: MasudPageTransition, onClick: () -> Unit) {
    MasudListRow(
        title = spec.rowTitle,
        value = if (spec.preset == platformDefault) tr("默认", "Default", "Predet.") else null,
        chevron = true,
        onClick = onClick,
    )
}

@Immutable
private class PresetDemoSpec(val preset: MasudPageTransition, val rowTitle: String, val photo: DemoPhoto)

private fun presetDemoSpec(preset: MasudPageTransition): PresetDemoSpec {
    val (title, photo) = when (preset) {
        MasudPageTransition.DesktopVertical -> tr("纵向共享轴", "Vertical shared axis", "Eje compartido vertical") to "macarons"
        MasudPageTransition.IosPush -> tr("横向侧推", "Horizontal push", "Empuje horizontal") to "lemons"
        MasudPageTransition.IosModal -> tr("底部模态面板", "Modal sheet", "Hoja modal") to "blueberries"
        MasudPageTransition.IosCover -> tr("全屏覆盖", "Full-screen cover", "Cubierta completa") to "jellyfish"
        MasudPageTransition.IosZoom -> tr("卡片缩放", "Card zoom", "Zoom desde tarjeta") to "kingfisher"
        MasudPageTransition.MasudDepthPush -> tr("景深侧推", "Depth push", "Empuje con profundidad") to "bumblebee"
        MasudPageTransition.MasudCardLift -> tr("卡片抬升", "Card lift", "Elevación de tarjeta") to "lorikeet"
        MasudPageTransition.MasudBottomPush -> tr("底部上推", "Bottom push", "Empuje inferior") to "strawberries"
        MasudPageTransition.MasudBlurFade -> tr("柔焦交叉", "Blur crossfade", "Fundido con desenfoque") to "ladybug"
        MasudPageTransition.MaterialSharedAxisX -> tr("水平共享轴", "Shared axis X", "Eje compartido X") to "blood_oranges"
        MasudPageTransition.MaterialSharedAxisY -> tr("垂直共享轴", "Shared axis Y", "Eje compartido Y") to "macarons"
        MasudPageTransition.MaterialSharedAxisZ -> tr("纵深共享轴", "Shared axis Z", "Eje compartido Z") to "lemons"
        MasudPageTransition.MaterialFadeThrough -> tr("淡入穿透", "Fade through", "Fundido cruzado") to "blueberries"
        MasudPageTransition.MaterialFade -> tr("淡入淡出", "Fade", "Fundido") to "jellyfish"
        MasudPageTransition.MaterialContainerTransform -> tr("容器变换", "Container transform", "Transformación de contenedor") to "kingfisher"
    }
    return PresetDemoSpec(preset, title, demoPhoto(photo))
}
