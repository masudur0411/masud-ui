// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.m3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.layout
import androidx.compose.ui.state.ToggleableState
import ui.masud.basic.MasudCheckboxColors
import ui.masud.basic.MasudCheckboxDefaults
import ui.masud.basic.MasudControlStyle
import ui.masud.basic.MasudSliderColors
import ui.masud.basic.MasudSliderDefaults
import ui.masud.basic.MasudSwitchColors
import ui.masud.basic.MasudSwitchDefaults
import ui.masud.theme.LocalMasudControlPalette
import ui.masud.utils.MasudHapticProfile

/**
 * 把页面里的 Masud 开关、滑块和勾选框一次换成 Material 3 的样子：开关用 [M3Switch]，滑块用 [M3Slider]，
 * 勾选框用 [M3Checkbox] 和 [M3TriStateCheckbox]。只换这几种控件，按钮、输入框、列表和配色保持不变。
 *
 * ```kotlin
 * val look = MasudLooks.Masud.customize { controls = M3ControlStyle }
 * MasudTheme(look = look) { App() }
 * ```
 *
 * 只换一部分界面时，用 [ui.masud.basic.LocalMasudControlStyle] 包住那一部分。
 *
 * 替换后的滑块不显示数值气泡，高度与 Masud 滑块相同。从中间开始填充和吸附点照常有效。
 * 调用处传入的轨道和拇指颜色会保留，软弹程度等只属于 Masud 外观的参数不起作用。
 */
public object M3ControlStyle : MasudControlStyle {
    @Composable
    override fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
        colors: MasudSwitchColors?,
        hapticProfile: MasudHapticProfile,
    ) {
        val own = M3SwitchDefaults.colors()
        val theme = LocalMasudControlPalette.current
        // 配色自带开关颜色时跟着用，例如 iOS 的绿色
        val defaults = remember(own, theme) {
            val track = theme?.switchTrack ?: Color.Unspecified
            if (theme != null && track.isSpecified) own.copy(checkedTrack = track, checkedThumb = theme.thumb) else own
        }
        val base = MasudSwitchDefaults.colors()
        val palette = remember(defaults, colors, base) {
            if (colors == null) {
                defaults
            } else {
                defaults.copy(
                    checkedThumb = colors.thumb.unless(base.thumb, defaults.checkedThumb),
                    checkedTrack = colors.checkedTrack.unless(base.checkedTrack, defaults.checkedTrack),
                    uncheckedTrack = colors.uncheckedTrack.unless(base.uncheckedTrack, defaults.uncheckedTrack),
                )
            }
        }
        M3Switch(checked, onCheckedChange, modifier.trackHeight(), enabled, palette, hapticProfile)
    }

    @Composable
    override fun Checkbox(
        state: ToggleableState,
        onClick: (() -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
        colors: MasudCheckboxColors?,
    ) {
        val defaults = M3CheckboxDefaults.colors()
        val base = MasudCheckboxDefaults.colors()
        val palette = remember(defaults, colors, base) {
            if (colors == null) {
                defaults
            } else {
                defaults.copy(
                    checkedBox = colors.checked.unless(base.checked, defaults.checkedBox),
                    checkedBorder = colors.checked.unless(base.checked, defaults.checkedBorder),
                    checkedCheck = colors.checkmark.unless(base.checkmark, defaults.checkedCheck),
                    uncheckedBorder = colors.ring.unless(base.ring, defaults.uncheckedBorder),
                )
            }
        }
        M3TriStateCheckbox(state, onClick, modifier, enabled, palette)
    }

    @Composable
    override fun Slider(
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        origin: Float?,
        detents: List<Float>,
        onValueChangeFinished: (() -> Unit)?,
        colors: MasudSliderColors?,
        hapticProfile: MasudHapticProfile,
    ) {
        val defaults = M3SliderDefaults.colors()
        val base = MasudSliderDefaults.colors()
        val palette = remember(defaults, colors, base) {
            if (colors == null) {
                defaults
            } else {
                val active = colors.activeTrack.unless(base.activeTrack, defaults.activeTrack)
                val inactive = colors.inactiveTrack.unless(base.inactiveTrack, defaults.inactiveTrack)
                defaults.copy(
                    activeTrack = active,
                    inactiveTrack = inactive,
                    // 没有单独指定手柄颜色时，手柄跟着轨道走
                    handle = colors.thumb.unless(base.thumb, active),
                    activeStopIndicator = inactive,
                    inactiveStopIndicator = active,
                )
            }
        }
        M3SliderImpl(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            colors = palette,
            hapticProfile = hapticProfile,
            origin = origin,
            detents = detents,
            showValueIndicator = false,
        )
    }
}

/** 只按轨道高度占位，触控范围仍是完整的 44dp，这样不会撑高列表行。 */
private fun Modifier.trackHeight(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val height = minOf(placeable.height, M3SwitchDefaults.TrackHeight.roundToPx()).coerceAtLeast(constraints.minHeight)
    layout(placeable.width, height) { placeable.place(0, (height - placeable.height) / 2) }
}

/** 调用方改过这个颜色就用它，没改过就用 M3 自己的。 */
private fun Color.unless(default: Color, fallback: Color): Color = if (this == default) fallback else this
