// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudSwitch
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.DemoPhoto
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoPhotoSet
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.common.tab
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.list.MasudListRow
import ui.masud.navigation.MasudNavigationRail
import ui.masud.navigation.MasudNavigationRailDefaults
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.LocalMasudContentMaxWidth
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.window.MasudDesktopTopBar
import ui.masud.window.MasudDesktopTopBarScaffold
import ui.masud.window.MasudWindowControlLabels
import ui.masud.window.MasudWindowControlsStyle
import ui.masud.window.MasudWindowTrafficLightOrder

private val ControlsStyleOptions
    get() = listOf(
        tr("圆点", "Dots", "Puntos") to MasudWindowControlsStyle.TrafficLights,
        tr("图标", "Icons", "Iconos") to MasudWindowControlsStyle.Windows,
    )

private val TrafficLightOrderOptions
    get() = listOf(
        tr("最右", "Right", "Derecha") to MasudWindowTrafficLightOrder.RightAligned,
        tr("最左", "Left", "Izquierda") to MasudWindowTrafficLightOrder.MacOs,
    )

private val StageMaxWidth = 960.dp

/** 桌面窗口：一个能点的图库小应用，顶栏横跨侧栏和正文，标题栏、返回和层级都在同一条里 */
@Composable
internal fun DesktopWindowPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var controlsStyle by rememberSaveable { mutableStateOf(MasudWindowControlsStyle.TrafficLights) }
    var dotOrder by rememberSaveable { mutableStateOf(MasudWindowTrafficLightOrder.RightAligned) }
    var active by rememberSaveable { mutableStateOf(true) }
    val narrow = LocalMasudContentMaxWidth.current

    CompositionLocalProvider(LocalMasudContentMaxWidth provides StageMaxWidth + MasudDefaults.PageHorizontalPadding * 2) {
        DemoPage(entry, modifier) {
            demoItem(key = "stage") {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    GalleryWindow(
                        controlsStyle = controlsStyle,
                        dotOrder = dotOrder,
                        active = active,
                        modifier = Modifier.fillMaxWidth().height(if (maxWidth < 600.dp) 420.dp else 520.dp),
                    )
                }
            }
            demoItem(key = "controls") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    Column(Modifier.widthIn(max = narrow)) {
                        DemoSettingsSection(tr("窗口按钮", "Window buttons", "Botones de ventana")) {
                            Toggles(tr("样式", "Style", "Estilo"), ControlsStyleOptions, controlsStyle) { controlsStyle = it }
                            if (controlsStyle == MasudWindowControlsStyle.TrafficLights) {
                                Toggles(tr("关闭按钮", "Close button", "Botón de cierre"), TrafficLightOrderOptions, dotOrder) { dotOrder = it }
                            }
                            MasudListRow(
                                title = tr("窗口在前台", "Window focused", "Ventana activa"),
                                trailing = { MasudSwitch(active, { active = it }) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryWindow(
    controlsStyle: MasudWindowControlsStyle,
    dotOrder: MasudWindowTrafficLightOrder,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    var section by rememberSaveable { mutableIntStateOf(0) }
    var opened by rememberSaveable { mutableStateOf<String?>(null) }
    val photos = rememberDemoPhotos(DemoPhotoSet)
    val surface = MasudDefaults.groupedContainer()
    val shown = when (section) {
        1 -> DemoPhotoSet.filter { it.animal }
        2 -> DemoPhotoSet.filterNot { it.animal }
        else -> DemoPhotoSet
    }
    val names = listOf(
        tr("全部照片", "All photos", "Todas"),
        tr("动物", "Animals", "Animales"),
        tr("食物", "Food", "Comida"),
    )
    val photo = shown.firstOrNull { it.id == opened }
    val rail = persistentListOf(
        DemoIcons.IMAGE.tab(names[0]),
        DemoIcons.HEART.tab(names[1]),
        DemoIcons.SUN.tab(names[2]),
    )

    MasudDesktopTopBarScaffold(
        modifier = modifier.clip(MasudTheme.shapes.extraLarge),
        background = surface,
        topBar = {
            MasudDesktopTopBar(
                breadcrumbs = if (photo == null) persistentListOf(names[section]) else persistentListOf(names[section], photo.title),
                onMinimize = {},
                onToggleMaximize = {},
                onClose = {},
                windowActive = active,
                canNavigateBack = photo != null,
                onNavigateBack = { opened = null },
                onBreadcrumbClick = { opened = null },
                background = surface,
                backgroundProgress = { 0f },
                controlsStyle = controlsStyle,
                trafficLightOrder = dotOrder,
                labels = MasudWindowControlLabels(
                    back = tr("返回"),
                    close = tr("关闭", "Close", "Cerrar"),
                    minimize = tr("最小化", "Minimize", "Minimizar"),
                    maximize = tr("最大化", "Maximize", "Maximizar"),
                    restore = tr("还原", "Restore", "Restaurar"),
                ),
            )
        },
        navigationRail = {
            MasudNavigationRail(
                items = rail,
                selectedIndex = section,
                onSelect = {
                    section = it
                    opened = null
                },
                modifier = Modifier.fillMaxHeight(),
                colors = MasudNavigationRailDefaults.colors(container = surface),
            )
        },
    ) {
        MasudBlurCrossfade(section to photo?.id, Modifier.fillMaxSize()) { (_, id) ->
            val open = DemoPhotoSet.firstOrNull { it.id == id }
            if (open != null) {
                DemoPhotoImage(
                    open,
                    photos,
                    Modifier
                        .fillMaxSize()
                        .padding(end = StageInset, bottom = StageInset)
                        .clip(PhotoShape),
                )
            } else {
                PhotoGrid(shown, photos) { opened = it.id }
            }
        }
    }
}

private val StageInset = 12.dp

// 与窗口外框同心：外框圆角减去四周留白
private val PhotoShape = MasudRoundedRectangle(16.dp)

@Composable
private fun PhotoGrid(items: List<DemoPhoto>, loaded: Map<Int, ImageBitmap>, onOpen: (DemoPhoto) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(148.dp),
        modifier = Modifier.fillMaxSize(),
        state = rememberLazyGridState(),
        contentPadding = PaddingValues(end = StageInset, bottom = StageInset),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        flingBehavior = MasudScrollDefaults.flingBehavior(),
    ) {
        items(items, key = { it.id }) { photo ->
            DemoPhotoImage(
                photo,
                loaded,
                Modifier.aspectRatio(1f).clip(PhotoShape).clickable { onOpen(photo) },
            )
        }
    }
}
