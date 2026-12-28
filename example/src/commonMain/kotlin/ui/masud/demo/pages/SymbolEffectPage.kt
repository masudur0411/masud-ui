// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudStepper
import ui.masud.basic.MasudSwitch
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.elastic.masudPressDeform
import ui.masud.effect.glow.masudPressGlow
import ui.masud.effect.glow.rememberMasudGlowState
import ui.masud.effect.symbol.MasudDiscreteSymbolEffect
import ui.masud.effect.symbol.MasudIndefiniteSymbolEffect
import ui.masud.effect.symbol.MasudSymbol
import ui.masud.effect.symbol.MasudSymbolBounceDirection
import ui.masud.effect.symbol.MasudSymbolEffect
import ui.masud.effect.symbol.MasudSymbolEffectOptions
import ui.masud.effect.symbol.MasudSymbolReplaceStyle
import ui.masud.effect.symbol.MasudSymbolRotateDirection
import ui.masud.effect.symbol.MasudSymbolScaleDirection
import ui.masud.effect.symbol.MasudSymbolVisibility
import ui.masud.effect.symbol.MasudSymbolWiggleDirection
import ui.masud.effect.symbol.MasudVariableColorStyle
import ui.masud.effect.symbol.MasudVariableColorSymbol
import ui.masud.effect.symbol.masudSymbolEffect
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.icons.rememberMasudLucideIcon
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.list.MasudListSliderRow
import ui.masud.shape.MasudConcentric
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.LocalContentColor
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

/** 符号效果 */
@Composable
fun SymbolEffectPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var speedIndex by rememberSaveable { mutableIntStateOf(1) }
    var repeatCount by rememberSaveable { mutableIntStateOf(1) }
    val speed = SpeedValues[speedIndex]
    val options = remember(repeatCount, speed) { MasudSymbolEffectOptions(repeatCount = repeatCount, speed = speed) }

    var recording by rememberSaveable { mutableStateOf(false) }
    var syncing by rememberSaveable { mutableStateOf(false) }
    var indexing by rememberSaveable { mutableStateOf(false) }
    var pinned by rememberSaveable { mutableStateOf(false) }

    DemoPanelsPage(entry, modifier) {
        panel(key = "discrete") {
            DemoSection(
                title = tr("点按触发"),
                container = false,
                cards = true,
            ) {
                DiscreteEffectGrid(options)
            }
        }
        panel(key = "options") {
            DemoSettingsSection(
                title = tr("播放设置"),
            ) {
                Toggles(tr("速度"), SpeedOptions, speedIndex) { speedIndex = it }
                MasudListRow(
                    title = tr("重复次数"),
                    trailing = { MasudStepper(value = repeatCount, onValueChange = { repeatCount = it }, range = 1..4) },
                )
            }
        }
        panel(key = "indefinite") {
            val cs = MasudTheme.colorScheme
            MasudListSection(
                header = tr("持续状态"),
            ) {
                MasudListRow(
                    title = tr("语音录制"),
                    subtitle = tr("呼吸"),
                    leading = {
                        IndefiniteSymbolLeading(
                            iconName = "mic",
                            filled = recording,
                            effect = remember { MasudSymbolEffect.Breathe(pulse = true) },
                            isActive = recording,
                            options = options,
                            tint = if (recording) cs.error else LocalContentColor.current,
                        )
                    },
                    trailing = { MasudSwitch(checked = recording, onCheckedChange = { recording = it }) },
                )
                MasudListRow(
                    title = tr("云端同步"),
                    subtitle = tr("闪烁"),
                    leading = {
                        IndefiniteSymbolLeading(
                            iconName = "cloud-upload",
                            filled = false,
                            effect = MasudSymbolEffect.Pulse,
                            isActive = syncing,
                            options = options,
                        )
                    },
                    trailing = { MasudSwitch(checked = syncing, onCheckedChange = { syncing = it }) },
                )
                MasudListRow(
                    title = tr("后台索引"),
                    subtitle = tr("旋转"),
                    leading = {
                        IndefiniteSymbolLeading(
                            iconName = "cog",
                            filled = false,
                            effect = remember { MasudSymbolEffect.Rotate() },
                            isActive = indexing,
                            options = options,
                        )
                    },
                    trailing = { MasudSwitch(checked = indexing, onCheckedChange = { indexing = it }) },
                )
                MasudListRow(
                    title = tr("会话置顶"),
                    subtitle = tr("放大"),
                    leading = {
                        IndefiniteSymbolLeading(
                            iconName = "pin",
                            filled = pinned,
                            effect = remember { MasudSymbolEffect.Scale(MasudSymbolScaleDirection.Up) },
                            isActive = pinned,
                            options = options,
                        )
                    },
                    trailing = { MasudSwitch(checked = pinned, onCheckedChange = { pinned = it }) },
                )
            }
        }
        panel(key = "replace") {
            ReplaceAndVisibilitySection()
        }
        panel(key = "variable-color") {
            VariableColorSection(options)
        }
    }
}

@Composable
private fun DiscreteEffectGrid(options: MasudSymbolEffectOptions) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (r in 0 until DiscreteSpecs.size step 2) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DiscreteEffectTile(
                    spec = DiscreteSpecs[r],
                    options = options,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                DiscreteEffectTile(
                    spec = DiscreteSpecs[r + 1],
                    options = options,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun DiscreteEffectTile(spec: DiscreteTileSpec, options: MasudSymbolEffectOptions, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val labelStyle = remember(ts.subhead) { ts.subhead.copy(textAlign = TextAlign.Center) }
    val glow = rememberMasudGlowState()
    var count by rememberSaveable { mutableIntStateOf(0) }
    val tint = when (spec.tintRole) {
        TileTintRole.Primary -> cs.primary
        TileTintRole.Secondary -> cs.secondary
        TileTintRole.Tertiary -> cs.tertiary
        TileTintRole.Neutral -> cs.onSurface
    }
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 96.dp)
            .masudPressDeform()
            .background(MasudDefaults.groupedContainer(), DiscreteTileShape)
            .masudPressGlow(glow, DiscreteTileShape)
            .clickable(interactionSource = null, indication = null) { count++ }
            .semantics { role = Role.Button }
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        MasudSymbol(
            imageVector = symbolVector(spec.iconName, filled = spec.filled),
            contentDescription = null,
            tint = tint,
            size = 30.dp,
            modifier = Modifier.masudSymbolEffect(
                effect = spec.effect,
                trigger = count.takeIf { it > 0 },
                options = options,
                transformOrigin = spec.origin,
            ),
        )
        Text(spec.label, style = labelStyle, color = cs.onSurface)
    }
}

@Composable
private fun IndefiniteSymbolLeading(
    iconName: String,
    filled: Boolean,
    effect: MasudIndefiniteSymbolEffect,
    isActive: Boolean,
    options: MasudSymbolEffectOptions,
    tint: Color = LocalContentColor.current,
) {
    MasudSymbol(
        imageVector = symbolVector(iconName, filled = filled),
        contentDescription = null,
        tint = tint,
        size = 22.dp,
        replace = MasudSymbolReplaceStyle.DownUp,
        modifier = Modifier.masudSymbolEffect(effect = effect, isActive = isActive, options = options),
    )
}

@Composable
private fun ReplaceAndVisibilitySection() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var styleIndex by rememberSaveable { mutableIntStateOf(0) }
    var iconStep by rememberSaveable { mutableIntStateOf(0) }
    var visible by rememberSaveable { mutableStateOf(true) }
    val replaceStyle = ReplaceStyles[styleIndex]

    DemoSection(
        title = tr("显隐与替换"),
        footer = tr("上方隐藏后仍占住位置；下方隐藏后文字会往左收拢。"),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudSymbol(
                imageVector = symbolVector(VolumeIcons[iconStep]),
                contentDescription = tr("音量状态"),
                tint = cs.primary,
                size = 36.dp,
                visible = visible,
                replace = replaceStyle,
            )
            MasudSymbol(
                imageVector = symbolVector(WeatherIcons[iconStep], filled = true),
                contentDescription = tr("天气状态"),
                tint = cs.tertiary,
                size = 36.dp,
                visible = visible,
                replace = replaceStyle,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(cs.surfaceContainerLow, MasudConcentric.shape())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudSymbolVisibility(visible = visible, size = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MasudLucideIcon("shield-check", style = MasudIconStyle.Filled, tint = cs.primary, size = 20.dp)
                    Spacer(Modifier.width(8.dp))
                }
            }
            Text(tr("连接受保护"), style = ts.body, color = cs.onSurface)
        }
        MasudSegmentedControl(
            selectedIndex = styleIndex,
            onSelect = { styleIndex = it },
            items = ReplaceStyleNames,
            modifier = Modifier.fillMaxWidth(),
        )
        MasudButtonGroup(Modifier.fillMaxWidth()) {
            MasudButton(
                onClick = { iconStep = (iconStep + 1) % VolumeIcons.size },
                modifier = Modifier.weight(1f),
                style = MasudButtonStyle.Tonal,
            ) { Text(tr("切换图标")) }
            MasudButton(
                onClick = { visible = !visible },
                modifier = Modifier.weight(1f),
                style = MasudButtonStyle.Tonal,
            ) { MasudBlurText(if (visible) tr("隐藏图标") else tr("显示图标")) }
        }
    }
}

@Composable
private fun VariableColorSection(options: MasudSymbolEffectOptions) {
    val cs = MasudTheme.colorScheme
    var strength by rememberSaveable { mutableFloatStateOf(0.67f) }
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    var reversing by rememberSaveable { mutableStateOf(false) }
    var hideInactive by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var triggerCount by rememberSaveable { mutableIntStateOf(0) }

    val style = remember(modeIndex, reversing, hideInactive) {
        MasudVariableColorStyle(
            cumulative = modeIndex == 1,
            reversing = reversing,
            hideInactiveLayers = hideInactive,
        )
    }

    DemoSection(title = tr("可变色")) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudVariableColorSymbol(
                layers = SignalBarLayers,
                contentDescription = tr("信号格数"),
                tint = cs.primary,
                size = 52.dp,
                value = strength,
                trigger = triggerCount.takeIf { it > 0 },
                isActive = searching,
                style = style,
                options = options,
            )
            MasudVariableColorSymbol(
                layers = SignalWaveLayers,
                contentDescription = tr("无线信号"),
                tint = cs.primary,
                size = 52.dp,
                value = strength,
                trigger = triggerCount.takeIf { it > 0 },
                isActive = searching,
                style = style,
                options = options,
            )
        }
        MasudButton(
            onClick = { triggerCount++ },
            modifier = Modifier.align(Alignment.CenterHorizontally),
            enabled = !searching,
            style = MasudButtonStyle.Tonal,
        ) { Text(tr("点亮一次")) }
    }
    DemoSettingsSection(
        title = null,
        footer = tr("按层改变透明度，常用于信号和音量。"),
    ) {
        MasudListSliderRow(
            value = strength,
            onValueChange = { strength = it },
            title = tr("强度"),
            valueText = "${(strength * 100).roundToInt()}%",
        )
        Toggles(tr("点亮方式"), VariableModeOptions, modeIndex) { modeIndex = it }
        MasudListRow(
            title = tr("往返复原"),
            trailing = { MasudSwitch(checked = reversing, onCheckedChange = { reversing = it }) },
        )
        MasudListRow(
            title = tr("隐藏未亮层"),
            trailing = { MasudSwitch(checked = hideInactive, onCheckedChange = { hideInactive = it }) },
        )
        MasudListRow(
            title = tr("持续搜索"),
            subtitle = tr("循环点亮信号格"),
            trailing = { MasudSwitch(checked = searching, onCheckedChange = { searching = it }) },
        )
    }
}

@Composable
private fun symbolVector(name: String, filled: Boolean = false): ImageVector = checkNotNull(
    rememberMasudLucideIcon(name, if (filled) MasudIconStyle.Filled else MasudIconStyle.Outline),
) { name }

private enum class TileTintRole { Primary, Secondary, Tertiary, Neutral }

@Immutable
private class DiscreteTileSpec(
    val label: String,
    val iconName: String,
    val filled: Boolean,
    val tintRole: TileTintRole,
    val effect: MasudDiscreteSymbolEffect,
    val origin: TransformOrigin = TransformOrigin.Center,
)

private val DiscreteSpecs get() = listOf(
    DiscreteTileSpec(tr("上弹"), "heart", true, TileTintRole.Primary, MasudSymbolEffect.Bounce(MasudSymbolBounceDirection.Up)),
    DiscreteTileSpec(tr("下弹"), "download", false, TileTintRole.Neutral, MasudSymbolEffect.Bounce(MasudSymbolBounceDirection.Down)),
    DiscreteTileSpec(
        label = tr("摇铃"),
        iconName = "bell",
        filled = true,
        tintRole = TileTintRole.Tertiary,
        effect = MasudSymbolEffect.Wiggle(MasudSymbolWiggleDirection.Clockwise),
        origin = TransformOrigin(0.5f, 0.1f),
    ),
    DiscreteTileSpec(tr("轻晃"), "lock", false, TileTintRole.Neutral, MasudSymbolEffect.Wiggle(MasudSymbolWiggleDirection.Left)),
    DiscreteTileSpec(tr("旋转"), "refresh-cw", false, TileTintRole.Primary, MasudSymbolEffect.Rotate(MasudSymbolRotateDirection.Clockwise)),
    DiscreteTileSpec(tr("放大"), "star", true, TileTintRole.Secondary, MasudSymbolEffect.Scale(MasudSymbolScaleDirection.Up)),
    DiscreteTileSpec(tr("脉冲"), "radio", false, TileTintRole.Neutral, MasudSymbolEffect.Pulse),
    DiscreteTileSpec(tr("呼吸"), "leaf", true, TileTintRole.Primary, MasudSymbolEffect.Breathe(pulse = true)),
)

private val SpeedOptions = listOf("0.5×" to 0, "1×" to 1, "2×" to 2)
private val SpeedValues = floatArrayOf(0.5f, 1f, 2f)

private val VolumeIcons = listOf("volume-2", "volume-1", "volume-x")
private val WeatherIcons = listOf("sun", "cloud-sun", "moon")
private val ReplaceStyleNames get() = persistentListOf(tr("缩小升起"), tr("放大升起"), tr("直接升起"), tr("笔画变形"))
private val ReplaceStyles = listOf(
    MasudSymbolReplaceStyle.DownUp,
    MasudSymbolReplaceStyle.UpUp,
    MasudSymbolReplaceStyle.OffUp,
    MasudSymbolReplaceStyle.Magic,
)

private val VariableModeOptions get() = listOf(tr("逐层") to 0, tr("累积") to 1)

private val DiscreteTileShape = MasudRoundedRectangle(22.dp)

private val VectorBrush = SolidColor(Color.Black)

private fun buildLayerVector(name: String, pathData: String, strokeWidth: Float = 0f): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    builder.addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        fill = if (strokeWidth == 0f) VectorBrush else null,
        stroke = if (strokeWidth > 0f) VectorBrush else null,
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    return builder.build()
}

private val SignalBarLayers: ImmutableList<ImageVector> by lazy {
    persistentListOf(
        buildLayerVector("signal.bar.1", "M6,19L6,14", strokeWidth = 3f),
        buildLayerVector("signal.bar.2", "M12,19L12,10", strokeWidth = 3f),
        buildLayerVector("signal.bar.3", "M18,19L18,5", strokeWidth = 3f),
    )
}

private val SignalWaveLayers: ImmutableList<ImageVector> by lazy {
    persistentListOf(
        buildLayerVector("signal.wave.0", "M12,15.9A1.6,1.6 0 1,1 12,19.1A1.6,1.6 0 1,1 12,15.9Z"),
        buildLayerVector("signal.wave.1", "M7.76,13.26A6,6 0 0,1 16.24,13.26", strokeWidth = 2.4f),
        buildLayerVector("signal.wave.2", "M4.58,10.08A10.5,10.5 0 0,1 19.42,10.08", strokeWidth = 2.4f),
    )
}
