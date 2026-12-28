// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.collections.immutable.persistentListOf
import ui.masud.anim.MasudSprings
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudContainedMorphIndicator
import ui.masud.basic.MasudMorphBox
import ui.masud.basic.MasudMorphIndicator
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudSheet
import ui.masud.basic.MasudSheetHeader
import ui.masud.basic.MasudSheetScaffold
import ui.masud.basic.MasudSheetState
import ui.masud.basic.Text
import ui.masud.demo.common.Code
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.demoSheetPresentation
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.masudBounce
import ui.masud.effect.elastic.masudPressDeform
import ui.masud.effect.glow.masudPressGlow
import ui.masud.effect.glow.rememberMasudGlowState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListCard
import ui.masud.list.MasudListSection
import ui.masud.list.MasudListSliderRow
import ui.masud.shape.MasudExpressiveShapes
import ui.masud.shape.MasudPolygon
import ui.masud.shape.MasudShapeInfo
import ui.masud.shape.MasudSuperellipse
import ui.masud.shape.masudBorder
import ui.masud.shape.rememberMasudAnimatedCornerShape
import ui.masud.shape.rememberMasudInteractivePolygonShape
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized
import ui.masud.utils.rememberMasudHaptics

/** 变形加载指示器 */
@Composable
internal fun MorphIndicatorsSection() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var progress by rememberSaveable { mutableFloatStateOf(0.35f) }
    val percentStyle = remember(ts.titleMedium) {
        ts.titleMedium.emphasized().copy(fontFeatureSettings = "tnum")
    }

    DemoSection(tr("加载指示器")) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudMorphIndicator(modifier = Modifier.size(26.dp))
            MasudMorphIndicator(modifier = Modifier.size(38.dp), color = cs.tertiary)
            MasudContainedMorphIndicator(modifier = Modifier.size(46.dp))
            MasudContainedMorphIndicator(
                modifier = Modifier.size(52.dp),
                containerShape = IndicatorSuperellipseShape,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudMorphIndicator(progress = { progress }, modifier = Modifier.size(44.dp))
            MasudContainedMorphIndicator(progress = { progress }, modifier = Modifier.size(52.dp))
            Text("${(progress * 100).roundToInt()}%", style = percentStyle, color = cs.onSurface)
        }
    }
    MasudListCard {
        MasudListSliderRow(
            value = progress,
            onValueChange = { progress = it },
            valueRange = 0f..1f,
            title = tr("进度"),
            valueText = "${(progress * 100).roundToInt()}%",
            supportingText = tr("拖动查看各阶段的形状"),
        )
    }
}

/** 按压与选中变形 */
@Composable
internal fun InteractiveShapesSection() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val haptics = rememberMasudHaptics()

    DemoSection(tr("选中变形")) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PolygonToggleSpecs.forEachIndexed { index, item ->
                var selected by rememberSaveable(item.iconName) { mutableStateOf(index == 0) }
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val shape = rememberMasudInteractivePolygonShape(
                    pressed = pressed,
                    selected = selected,
                    restShape = item.restShape,
                    pressedShape = MasudExpressiveShapes.Cookie6Sided,
                    selectedShape = item.selectedShape,
                )
                val glow = rememberMasudGlowState()
                val bgColor by animateColorAsState(
                    if (selected) cs.primary else cs.surfaceContainerHighest,
                    ToggleColorSpring,
                    label = "toggleBg",
                )
                val fgColor by animateColorAsState(
                    if (selected) cs.onPrimary else cs.onSurface,
                    ToggleColorSpring,
                    label = "toggleFg",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier
                            .size(60.dp)
                            .masudPressDeform()
                            .background(bgColor, shape)
                            .masudPressGlow(glow, shape)
                            .clickable(interactionSource = interactionSource, indication = null) {
                                selected = !selected
                                haptics.tick()
                            }
                            .semantics {
                                role = Role.Checkbox
                                this.selected = selected
                                contentDescription = item.label
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        MasudLucideIcon(
                            item.iconName,
                            style = if (selected) MasudIconStyle.Filled else MasudIconStyle.Outline,
                            tint = fgColor,
                            size = 24.dp,
                        )
                    }
                    Text(item.label, style = ts.footnote, color = cs.onSurfaceVariant)
                }
            }
        }
    }

    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    var chipExpanded by rememberSaveable { mutableStateOf(false) }
    val subheadBold = remember(ts.subhead) { ts.subhead.emphasized() }
    DemoSection(
        tr("连接按钮组"),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ConnectedGroupLabels.forEachIndexed { index, title ->
                val isSelected = selectedSegment == index
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val leftRadius = when {
                    pressed -> 12.dp
                    isSelected || index == 0 -> 24.dp
                    else -> 8.dp
                }
                val rightRadius = when {
                    pressed -> 12.dp
                    isSelected || index == ConnectedGroupLabels.lastIndex -> 24.dp
                    else -> 8.dp
                }
                val itemShape = rememberMasudAnimatedCornerShape(
                    topLeft = leftRadius,
                    topRight = rightRadius,
                    bottomRight = rightRadius,
                    bottomLeft = leftRadius,
                )
                val glow = rememberMasudGlowState()
                val bg by animateColorAsState(
                    if (isSelected) cs.primary else cs.surfaceContainerHighest,
                    ToggleColorSpring,
                    label = "connBg",
                )
                val fg by animateColorAsState(
                    if (isSelected) cs.onPrimary else cs.onSurface,
                    ToggleColorSpring,
                    label = "connFg",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(48.dp)
                        .masudPressDeform()
                        .background(bg, itemShape)
                        .masudPressGlow(glow, itemShape)
                        .clickable(interactionSource = interactionSource, indication = null) {
                            if (selectedSegment != index) {
                                selectedSegment = index
                                haptics.tick()
                            }
                        }
                        .semantics {
                            role = Role.RadioButton
                            selected = isSelected
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        title,
                        style = if (isSelected) subheadBold else ts.subhead,
                        color = fg,
                    )
                }
            }
        }
        val singleCornerShape = rememberMasudAnimatedCornerShape(if (chipExpanded) 24.dp else 10.dp)
        Box(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .masudPressDeform()
                .background(cs.secondaryContainer, singleCornerShape)
                .masudBorder(1.dp, cs.secondary.copy(alpha = 0.35f), singleCornerShape)
                .clickable(interactionSource = null, indication = null) {
                    chipExpanded = !chipExpanded
                    haptics.tick()
                },
            contentAlignment = Alignment.Center,
        ) {
            MasudBlurText(
                if (chipExpanded) tr("胶囊圆角（点一下收紧）") else tr("小圆角（点一下展开）"),
                style = ts.footnote,
                color = cs.onSecondaryContainer,
            )
        }
    }
}

/** 多边形生成器 */
@Composable
internal fun PolygonLabSection() {
    var vertices by rememberSaveable { mutableIntStateOf(6) }
    var innerRadius by rememberSaveable { mutableFloatStateOf(0.65f) }
    var rounding by rememberSaveable { mutableFloatStateOf(0.24f) }
    var bounce by remember { mutableIntStateOf(0) }

    val qInner = (innerRadius * 100).roundToInt() / 100f
    val qRounding = (rounding * 100).roundToInt() / 100f
    val isRegular = qInner >= 0.99f
    val customPolygon = remember(vertices, qInner, qRounding) {
        if (isRegular) {
            MasudPolygon.regular(vertices = vertices, rounding = qRounding)
        } else {
            MasudPolygon.star(verticesPerRadius = vertices, innerRadius = qInner, rounding = qRounding)
        }
    }
    val codeLine = remember(vertices, qInner, qRounding, isRegular) {
        if (isRegular) {
            String.format(Locale.US, "MasudPolygon.regular(vertices = %d, rounding = %.2ff)", vertices, qRounding)
        } else {
            String.format(
                Locale.US,
                "MasudPolygon.star(verticesPerRadius = %d, innerRadius = %.2ff, rounding = %.2ff)",
                vertices,
                qInner,
                qRounding,
            )
        }
    }

    DemoSection(tr("多边形生成器")) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            MasudMorphBox(
                shape = customPolygon,
                pressedShape = MasudExpressiveShapes.Circle,
                onClick = { bounce++ },
                modifier = Modifier
                    .size(124.dp)
                    .masudBounce(bounce.takeIf { it > 0 }),
            ) {}
        }
        Code(codeLine)
    }
    MasudListSection {
        MasudListSliderRow(
            value = vertices.toFloat(),
            onValueChange = { vertices = it.roundToInt().coerceIn(3, 12) },
            valueRange = 3f..12f,
            steps = 8,
            title = tr("顶点数"),
            valueText = "$vertices",
        )
        MasudListSliderRow(
            value = innerRadius,
            onValueChange = { innerRadius = it },
            valueRange = 0.35f..1.0f,
            title = tr("内凹比例"),
            valueText = if (isRegular) tr("1.00（正多边形）") else String.format(Locale.US, "%.2f", qInner),
            supportingText = tr("拉满即为正多边形"),
        )
        MasudListSliderRow(
            value = rounding,
            onValueChange = { rounding = it },
            valueRange = 0f..0.6f,
            title = tr("圆角半径"),
            valueText = String.format(Locale.US, "%.2f", qRounding),
        )
    }
}

/** 形状详情面板 */
@Composable
internal fun ShapeDetailSheet(state: MasudSheetState, info: MasudShapeInfo, onCopy: (String) -> Unit) {
    var codeTab by rememberSaveable { mutableIntStateOf(0) }
    var previewPhase by rememberSaveable(info.id) { mutableIntStateOf(0) }

    MasudSheet(state, presentation = demoSheetPresentation()) {
        val cs = MasudTheme.colorScheme
        val ts = MasudTheme.textStyles
        val propName = remember(info.id, info.kebabName) { info.kotlinPropertyName() }
        val altFirst = if (info.shape == MasudExpressiveShapes.Circle) {
            MasudExpressiveShapes.VerySunny to "VerySunny"
        } else {
            MasudExpressiveShapes.Circle to "Circle"
        }
        val altSecond = if (info.shape == MasudExpressiveShapes.Sunny) {
            MasudExpressiveShapes.Cookie9Sided to "Cookie9Sided"
        } else {
            MasudExpressiveShapes.Sunny to "Sunny"
        }
        val title = info.localizedTitle
        val first = altFirst.second
        val second = altSecond.second
        val (previewShape, previewHint) = when (previewPhase % 3) {
            0 -> info.shape to tr("$title（点一下看变形）", "$title (tap to morph)", "$title (toca para transformar)")
            1 -> altFirst.first to tr("已变到 $first（再点继续切换）", "Now $first (tap again)", "Ahora: $first (toca de nuevo)")
            else -> altSecond.first to tr("已变到 $second（再点回到原形状）", "Now $second (tap to go back)", "Ahora: $second (toca para volver)")
        }
        val hintStyle = remember(ts.footnote) { ts.footnote.copy(textAlign = TextAlign.Center) }
        val code = remember(propName, codeTab) { buildShapeSnippet(propName, codeTab) }

        MasudSheetScaffold(
            header = {
                MasudSheetHeader(
                    title,
                    actions = {
                        MasudBarIconButton(
                            { state.hide() },
                            Modifier.semantics { contentDescription = tr("关闭", "Close", "Cerrar") },
                        ) { Glyph(DemoIcons.CLOSE, cs.onSurface) }
                    },
                )
            },
        ) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MasudMorphBox(
                    shape = previewShape,
                    pressedShape = altFirst.first,
                    onClick = { previewPhase = (previewPhase + 1) % 3 },
                    modifier = Modifier.size(128.dp),
                ) {}
                MasudBlurText(
                    previewHint,
                    style = hintStyle,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                )
            }
            Text(
                info.description(propName),
                style = ts.subhead,
                color = cs.onSurfaceVariant,
            )
            MasudSegmentedControl(codeTab, { codeTab = it }, CodeModeLabels, Modifier.fillMaxWidth())
            Code(code)
            MasudButton({ onCopy(code) }, Modifier.align(Alignment.CenterHorizontally)) { Text(tr("复制代码")) }
        }
    }
}

internal fun MasudShapeInfo.kotlinPropertyName(): String {
    if ('-' !in id && id.firstOrNull()?.isUpperCase() == true) return id
    val raw = if ('-' in kebabName) kebabName else id
    return raw.split('-', '_').filter { it.isNotEmpty() }.joinToString("") { part ->
        part.replaceFirstChar { it.uppercaseChar() }
    }
}

private fun buildShapeSnippet(propName: String, tab: Int): String = when (tab) {
    0 -> "Box(Modifier.size(64.dp).background(color, MasudExpressiveShapes.$propName))"

    1 ->
        "val shape = rememberMasudMorphShape(\n" +
            "    if (active) MasudExpressiveShapes.$propName else MasudExpressiveShapes.Circle,\n" +
            ")\n" +
            "Box(Modifier.size(72.dp).background(color, shape))"

    else ->
        "MasudMorphBox(\n" +
            "    shape = MasudExpressiveShapes.$propName,\n" +
            "    pressedShape = MasudExpressiveShapes.Sunny,\n" +
            "    onClick = { /* ${tr("处理点击")} */ },\n" +
            "    modifier = Modifier.size(96.dp),\n" +
            ") {\n" +
            "    MasudLucideIcon(\"sparkles\")\n" +
            "}"
}

@Immutable
private class PolygonToggleSpec(val label: String, val iconName: String, val restShape: MasudPolygon, val selectedShape: MasudPolygon)

private val PolygonToggleSpecs get() = listOf(
    PolygonToggleSpec(tr("收藏", "Favorite", "Favorito"), "heart", MasudExpressiveShapes.Circle, MasudExpressiveShapes.Heart),
    PolygonToggleSpec(tr("晴天"), "sun", MasudExpressiveShapes.Squircle, MasudExpressiveShapes.Sunny),
    PolygonToggleSpec(tr("守护"), "shield-check", MasudExpressiveShapes.Squircle, MasudExpressiveShapes.Shield),
    PolygonToggleSpec(tr("四叶"), "leaf", MasudExpressiveShapes.Circle, MasudExpressiveShapes.Clover4Leaf),
)

private val ConnectedGroupLabels get() = listOf(tr("日视图"), tr("周视图"), tr("月视图"))
private val CodeModeLabels get() = persistentListOf(tr("静态"), tr("变形"), tr("容器"))
private val IndicatorSuperellipseShape = MasudSuperellipse(5f)
private val ToggleColorSpring = MasudSprings.smooth<androidx.compose.ui.graphics.Color>(280)
