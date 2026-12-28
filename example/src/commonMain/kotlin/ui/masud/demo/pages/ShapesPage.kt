// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.masud.anim.MasudMotionTokens
import ui.masud.anim.MasudSprings
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudChip
import ui.masud.basic.MasudChipGroup
import ui.masud.basic.MasudEmptyState
import ui.masud.basic.MasudMorphBox
import ui.masud.basic.MasudMorphBoxDefaults
import ui.masud.basic.MasudSearchBar
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudSwitch
import ui.masud.basic.MasudToastHost
import ui.masud.basic.Text
import ui.masud.basic.masudSheetBackdrop
import ui.masud.basic.rememberMasudToastState
import ui.masud.basic.rememberSaveableMasudSheetState
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.common.Code
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.common.GalleryReflow
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.rememberGalleryListState
import ui.masud.demo.common.rememberGalleryReflow
import ui.masud.demo.copyFeedback
import ui.masud.demo.rememberDemoActions
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudBlurVisibility
import ui.masud.effect.content.MasudMorphIcon
import ui.masud.effect.content.masudBounce
import ui.masud.effect.elastic.masudPressDeform
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.LocalMasudListItemSpacing
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSectionHeader
import ui.masud.list.masudListSection
import ui.masud.list.rows
import ui.masud.navigation.MasudTitleBarDefaults
import ui.masud.shape.MasudCapsule
import ui.masud.shape.MasudCornerScaleInfo
import ui.masud.shape.MasudExpressiveShapes
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.shape.MasudShapeCategory
import ui.masud.shape.MasudShapeInfo
import ui.masud.shape.masudBorder
import ui.masud.shape.rememberMasudMorphShape
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

/** 形状与变形 */
@Composable
fun ShapesPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val inset = MasudTitleBarDefaults.readableHorizontalPadding(maxWidth)
        ShapesContent(entry, maxWidth - inset * 2)
    }
}

@Composable
private fun ShapesContent(entry: CatalogEntry, bodyWidth: Dp) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val actions = rememberDemoActions()
    val toast = rememberMasudToastState()
    val sheet = rememberSaveableMasudSheetState()

    val catalog = MasudExpressiveShapes.catalog
    val defaultId = remember(catalog) {
        catalog.firstOrNull { it.shape == MasudExpressiveShapes.Cookie9Sided }?.id ?: catalog.first().id
    }
    var pickedId by rememberSaveable { mutableStateOf(defaultId) }
    var query by rememberSaveable { mutableStateOf("") }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }

    val currentShape = remember(pickedId, catalog) {
        MasudExpressiveShapes.byId(pickedId) ?: catalog.first()
    }
    val filter = ShapeFilters[filterIndex]
    val polygonResults = remember(query, filter) {
        if (filter.cornersOnly) {
            emptyList()
        } else {
            val source = if (filter.materialOnly) MasudExpressiveShapes.materialCatalog else MasudExpressiveShapes.catalog
            val found = MasudExpressiveShapes.search(query = query, category = filter.category, source = source)
            val terms = localizedSearchTerms(query)
            if (terms.isEmpty()) {
                found
            } else {
                val extra = source.filter { info ->
                    (filter.category == null || info.category == filter.category) && info !in found && info.matchesSpanish(terms)
                }
                found + extra
            }
        }
    }
    val polygonSections = remember(polygonResults, query, filter) {
        when {
            polygonResults.isEmpty() -> emptyList()

            filterIndex == 0 && query.isBlank() -> MasudShapeCategory.entries.mapNotNull { cat ->
                val group = polygonResults.filter { it.category == cat }
                group.takeIf { it.isNotEmpty() }?.let { countTitle(cat.localizedTitle, it.size) to it }
            }

            query.isNotBlank() -> listOf(countTitle(tr("结果"), polygonResults.size) to polygonResults)

            else -> listOf(countTitle(filter.sectionTitle, polygonResults.size) to polygonResults)
        }
    }
    val cornerResults = remember(query, filter) {
        if (filter.includeCorners) {
            val found = MasudExpressiveShapes.searchCorners(query)
            val terms = localizedSearchTerms(query)
            if (terms.isEmpty()) {
                found
            } else {
                found + MasudExpressiveShapes.cornerScaleCatalog.filter { it !in found && it.matchesLocalized(terms) }
            }
        } else {
            emptyList()
        }
    }
    val columns = ((bodyWidth - 16.dp) / 76.dp).toInt().coerceIn(4, 9)
    val movement = rememberGalleryReflow(columns)
    val sectionRows = remember(polygonSections, columns) {
        polygonSections.map { (title, items) -> title to items.chunked(columns) }
    }
    val firstHeader = 6
    val list = rememberGalleryListState(firstHeader = firstHeader, columns = columns, sizes = polygonSections.map { it.second.size })

    val cellTitleStyle = remember(ts.labelSmall) { ts.labelSmall.copy(textAlign = TextAlign.Center) }
    val cellSubStyle = remember(ts.labelSmall) { ts.labelSmall.copy(textAlign = TextAlign.Center) }
    val onPickShape = remember(sheet) {
        { info: MasudShapeInfo ->
            pickedId = info.id
            sheet.show()
        }
    }
    val stepShape = remember(catalog) {
        { delta: Int ->
            val idx = catalog.indexOfFirst { it.id == pickedId }.coerceAtLeast(0)
            pickedId = catalog[(idx + delta + catalog.size) % catalog.size].id
        }
    }
    val randomShape = remember(catalog) {
        {
            val candidates = catalog.filter { it.id != pickedId }
            pickedId = (candidates.randomOrNull() ?: catalog.first()).id
        }
    }
    val onCopy = remember(actions, toast) {
        { code: String ->
            toast.show(actions.copyFeedback(code, tr("已复制代码")), subtitle = code.lineSequence().firstOrNull().orEmpty())
        }
    }

    DemoPage(entry, Modifier.masudSheetBackdrop(sheet), list = list) {
        demoItem(key = "stage") {
            MorphStageSection(currentShape, onStep = stepShape, onRandom = randomShape)
        }
        demoItem(key = "indicators") {
            MorphIndicatorsSection()
        }
        demoItem(key = "interactive") {
            InteractiveShapesSection()
        }
        demoItem(key = "polygon-lab") {
            PolygonLabSection()
        }
        demoItem(key = "catalog-filter") {
            Column(Modifier.fillMaxWidth()) {
                MasudListSectionHeader(tr("全部形状"))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MasudSearchBar(
                        query,
                        { query = it },
                        placeholder = tr("搜索形状，中英文都行"),
                    )
                    MasudChipGroup(contentPadding = PaddingValues(0.dp), bleed = 16.dp) {
                        ShapeFilters.forEachIndexed { i, item ->
                            MasudChip(item.label, selected = filterIndex == i, onClick = { filterIndex = i })
                        }
                    }
                }
            }
        }
        if (sectionRows.isEmpty() && cornerResults.isEmpty()) {
            demoItem(key = "empty") {
                MasudEmptyState(
                    tr("没有找到「$query」", "No Results for “$query”", "Sin resultados para «$query»"),
                    message = tr("换个词试试：可搜英文名（Cookie9Sided）、标签（scallop）或中文（曲奇、幽灵、胶囊）"),
                    icon = { MasudLucideIcon("search", tint = cs.onSurfaceVariant, size = 44.dp) },
                )
            }
        }
        var firstRowIndex = firstHeader + 1
        sectionRows.forEach { (title, rows) ->
            item(key = "h-$title", contentType = "header") {
                MasudListSectionHeader(title, Modifier.keepBelow(0.dp))
            }
            shapeRows(
                section = title,
                rows = rows,
                columns = columns,
                movement = movement,
                list = list,
                firstRowIndex = firstRowIndex,
                selectedId = pickedId,
                titleStyle = cellTitleStyle,
                subStyle = cellSubStyle,
                onPick = onPickShape,
            )
            firstRowIndex += rows.size + 1
        }
        if (cornerResults.isNotEmpty()) {
            masudListSection(
                key = "corner-scale",
                header = if (query.isNotBlank()) countTitle(tr("圆角档位"), cornerResults.size) else tr("圆角档位"),
            ) {
                rows(cornerResults, key = { it.id }) { corner ->
                    CornerScaleRow(corner, onCopy = onCopy)
                }
            }
        }
        demoItem(key = "usage") {
            DemoSection(tr("用法")) {
                Code(
                    "val shape = rememberMasudMorphShape(MasudExpressiveShapes.Cookie9Sided)\n" +
                        "MasudMorphBox(shape = MasudExpressiveShapes.Sunny, onClick = { }) { }\n" +
                        "MasudMorphIndicator(progress = { progress })\n" +
                        "MasudExpressiveShapes.search(\"曲奇\")",
                )
            }
        }
    }

    ShapeDetailSheet(sheet, currentShape, onCopy = onCopy)
    MasudToastHost(toast)
}

@Composable
private fun MorphStageSection(current: MasudShapeInfo, onStep: (Int) -> Unit, onRandom: () -> Unit) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val actions = rememberDemoActions()
    val windowFocused = LocalWindowInfo.current.isWindowFocused

    var renderMode by rememberSaveable { mutableIntStateOf(0) }
    var springIndex by rememberSaveable { mutableIntStateOf(0) }
    var autoPlay by rememberSaveable { mutableStateOf(false) }
    var bounce by remember { mutableIntStateOf(0) }
    val currentOnStep by rememberUpdatedState(onStep)

    LaunchedEffect(autoPlay, windowFocused) {
        if (!autoPlay || !windowFocused) return@LaunchedEffect
        while (true) {
            delay(1800L)
            currentOnStep(1)
        }
    }

    val activeSpec: AnimationSpec<Float> = remember(springIndex) {
        when (springIndex) {
            0 -> MasudSprings.snappy(300)
            1 -> MasudMotionTokens.Bounce
            else -> MasudMotionTokens.Page
        }
    }
    val pressedTarget = remember(current.shape) {
        if (current.shape == MasudExpressiveShapes.Sunny) MasudExpressiveShapes.Cookie6Sided else MasudExpressiveShapes.Sunny
    }
    val outlineMorphShape = rememberMasudMorphShape(current.shape, spec = activeSpec)
    val iconName = remember(current.id, current.category) { stageIconFor(current) }
    val vector = remember(iconName) { actions.vector(iconName, MasudIconStyle.Filled) }

    val centerTitle = remember(ts.titleMedium) { ts.titleMedium.copy(textAlign = TextAlign.Center) }
    val centerSub = remember(ts.footnote) { ts.footnote.copy(textAlign = TextAlign.Center) }
    val boxColors = if (renderMode == 1) {
        MasudMorphBoxDefaults.colors(cs.surfaceContainerLow, cs.primary)
    } else {
        MasudMorphBoxDefaults.colors()
    }

    DemoSection(null, container = false, footer = tr("按住形状变形，点一下弹起。")) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            MasudMorphBox(
                shape = current.shape,
                pressedShape = pressedTarget,
                colors = boxColors,
                spec = activeSpec,
                onClick = { bounce++ },
                modifier = Modifier
                    .size(136.dp)
                    .then(if (renderMode == 1) Modifier.masudBorder(2.5.dp, cs.primary, outlineMorphShape) else Modifier)
                    .masudBounce(bounce.takeIf { it > 0 }),
            ) {
                MasudBlurVisibility(renderMode == 2 && vector != null) {
                    if (vector != null) {
                        MasudMorphIcon(vector, tint = LocalContentColor.current, size = 56.dp)
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            MasudBlurText(
                current.localizedTitle,
                style = centerTitle,
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            )
            MasudBlurText(
                current.kotlinPropertyName(),
                style = centerSub,
                color = cs.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            )
        }
        MasudSegmentedControl(renderMode, { renderMode = it }, StageRenderModes, Modifier.fillMaxWidth())
        MasudButtonGroup(Modifier.fillMaxWidth()) {
            MasudButton({ onStep(-1) }, Modifier.weight(1f), style = MasudButtonStyle.Tonal) { Text(tr("上一个")) }
            MasudButton(onRandom, Modifier.weight(1f), style = MasudButtonStyle.Tonal) { Text(tr("换一个", "Shuffle", "Aleatorio")) }
            MasudButton({ onStep(1) }, Modifier.weight(1f), style = MasudButtonStyle.Tonal) { Text(tr("下一个")) }
        }
    }
    DemoSettingsSection(title = null) {
        Toggles(tr("弹性"), SpringPresetOptions, springIndex) { springIndex = it }
        MasudListRow(
            tr("自动轮播"),
            subtitle = tr("每 1.8 秒切换下一个形状"),
            trailing = { MasudSwitch(autoPlay, { autoPlay = it }) },
        )
    }
}

private fun LazyListScope.shapeRows(
    section: String,
    rows: List<List<MasudShapeInfo>>,
    columns: Int,
    movement: GalleryReflow,
    list: LazyListState,
    firstRowIndex: Int,
    selectedId: String,
    titleStyle: TextStyle,
    subStyle: TextStyle,
    onPick: (MasudShapeInfo) -> Unit,
) {
    rows.forEachIndexed { r, row ->
        item(key = "$section-$r-${row.first().id}", contentType = "shapes") {
            Layout(
                content = {
                    row.forEach { info ->
                        ShapeCell(info, selected = info.id == selectedId, titleStyle = titleStyle, subStyle = subStyle, onPick = onPick)
                    }
                },
                modifier = Modifier
                    .then(if (r < rows.lastIndex) Modifier.keepBelow(10.dp) else Modifier)
                    .fillMaxWidth(),
            ) { measurables, constraints ->
                val total = constraints.maxWidth
                val tile = ShapeTileSize.roundToPx()
                val cell = total / columns
                val placeables = measurables.map { it.measure(Constraints(minWidth = cell, maxWidth = cell)) }
                val height = placeables.maxOfOrNull { it.height } ?: 0
                val stride = height + 10.dp.roundToPx()
                layout(total, height) {
                    val first = if (movement.progress.value < 1f) list.firstVisibleItemIndex - firstRowIndex else 0
                    movement.place(this, placeables, r, first, total, tile, stride)
                }
            }
        }
    }
}

@Composable
private fun ShapeCell(
    info: MasudShapeInfo,
    selected: Boolean,
    titleStyle: TextStyle,
    subStyle: TextStyle,
    onPick: (MasudShapeInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MasudTheme.colorScheme
    var taps by remember { mutableIntStateOf(0) }
    val onClick = remember(info, onPick) {
        {
            taps++
            onPick(info)
        }
    }
    val propName = remember(info.id, info.kebabName) { info.kotlinPropertyName() }
    Column(
        modifier
            .masudPressDeform()
            .catalogTarget(ShapeTileBgShape)
            .clickable(interactionSource = null, indication = null, onClick = onClick)
            .semantics { contentDescription = "${info.localizedTitle} $propName" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(ShapeTileSize)
                .background(MasudDefaults.groupedContainer(), ShapeTileBgShape)
                .then(if (selected) Modifier.masudBorder(1.5.dp, cs.primary, ShapeTileBgShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .masudBounce(taps.takeIf { it > 0 })
                    .background(if (selected) cs.primary else cs.primaryContainer, info.shape),
            )
        }
        Text(
            info.localizedTitle,
            style = titleStyle,
            color = cs.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        )
        Text(
            propName,
            style = subStyle,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        )
    }
}

@Composable
private fun CornerScaleRow(corner: MasudCornerScaleInfo, onCopy: (String) -> Unit) {
    val cs = MasudTheme.colorScheme
    val shape = resolveCornerScaleShape(corner)
    val tokenCode = "MasudTheme.shapes.${corner.id}"
    MasudListRow(
        title = corner.localizedTitle,
        subtitle = countTitle(corner.localizedUsage, tokenCode),
        value = if (corner.radiusDp < 0) tr("胶囊") else "${corner.radiusDp} dp",
        leadingStyle = MasudListLeadingStyle.Tile,
        leadingSize = 36.dp,
        leading = {
            Box(
                Modifier
                    .size(36.dp)
                    .background(cs.primaryContainer, shape)
                    .masudBorder(1.5.dp, cs.primary, shape),
            )
        },
        onClick = { onCopy(tokenCode) },
    )
}

@Composable
private fun resolveCornerScaleShape(corner: MasudCornerScaleInfo): Shape {
    val shapes = MasudTheme.shapes
    return when (corner.id) {
        "extraSmall" -> shapes.extraSmall
        "small" -> shapes.small
        "medium" -> shapes.medium
        "large" -> shapes.large
        "largeIncreased" -> shapes.largeIncreased
        "extraLarge" -> shapes.extraLarge
        "extraLargeIncreased" -> shapes.extraLargeIncreased
        "extraExtraLarge" -> shapes.extraExtraLarge
        "full" -> shapes.full
        else -> if (corner.radiusDp < 0) MasudCapsule else remember(corner.radiusDp) { MasudRoundedRectangle(corner.radiusDp.dp) }
    }
}

@Composable
private fun Modifier.keepBelow(gap: Dp): Modifier {
    val spacing = LocalMasudListItemSpacing.current
    return layout { m, c ->
        val p = m.measure(c)
        val cut = (spacing - gap).roundToPx().coerceIn(0, p.height)
        layout(p.width, p.height - cut) { p.place(0, 0) }
    }
}

private fun stageIconFor(info: MasudShapeInfo): String = when {
    info.kebabName.contains("heart") -> "heart"
    info.kebabName.contains("sunny") -> "sun"
    info.kebabName.contains("shield") -> "shield-check"
    info.kebabName.contains("drop") -> "droplet"
    info.kebabName.contains("flower") || info.kebabName.contains("clover") -> "flower"
    info.kebabName.contains("arrow") -> "arrow-up"
    info.category == MasudShapeCategory.BurstAndStar -> "sparkles"
    info.category == MasudShapeCategory.CookieAndOrganic -> "leaf"
    info.category == MasudShapeCategory.PlayfulAndSymbol -> "face-slightly-smiling"
    else -> "shapes"
}

/** 「标题（数量）」：中文用全角括号，其他语言用半角 */
private fun countTitle(title: String, count: Any): String = tr("$title（$count）", "$title ($count)", "$title ($count)")

private class ShapeFilter(
    val label: String,
    val sectionTitle: String,
    val category: MasudShapeCategory? = null,
    val materialOnly: Boolean = false,
    val includeCorners: Boolean = false,
    val cornersOnly: Boolean = false,
)

private val ShapeFilters get() = listOf(
    ShapeFilter(tr("全部"), tr("全部形状"), includeCorners = true),
    ShapeFilter(tr("基础几何"), tr("基础几何"), category = MasudShapeCategory.Geometric),
    ShapeFilter(tr("曲奇与花叶"), tr("曲奇与花叶"), category = MasudShapeCategory.CookieAndOrganic),
    ShapeFilter(tr("星芒光辉"), tr("星芒光辉"), category = MasudShapeCategory.BurstAndStar),
    ShapeFilter(tr("符号与趣味"), tr("符号与趣味"), category = MasudShapeCategory.PlayfulAndSymbol),
    ShapeFilter("Material 3", tr("Material 3 形状"), materialOnly = true),
    ShapeFilter(tr("圆角档位"), tr("圆角档位"), includeCorners = true, cornersOnly = true),
)

private val StageRenderModes get() = persistentListOf(tr("填充"), tr("描边"), tr("带图标"))
private val SpringPresetOptions get() = listOf(tr("干脆") to 0, tr("高弹") to 1, tr("沉稳") to 2)
private val ShapeTileSize = 60.dp
private val ShapeTileBgShape = MasudRoundedRectangle(18.dp)
