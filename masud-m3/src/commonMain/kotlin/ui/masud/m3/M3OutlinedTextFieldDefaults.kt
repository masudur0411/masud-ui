// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.m3

import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import ui.masud.theme.MasudTheme

/** [M3OutlinedTextField] 的默认形状与配色。尺寸令牌与 [M3TextFieldDefaults] 共用。 */
public object M3OutlinedTextFieldDefaults {
    /** 默认描边容器形状：四个 G2 连续圆角。 */
    public val Shape: Shape = M3OutlinedG2Shape

    /** 创建 outlined 输入框配色，未传入的颜色取自当前主题的 M3 同名角色。 */
    @Composable
    public fun colors(
        focusedText: Color = MasudTheme.colorScheme.onSurface,
        unfocusedText: Color = MasudTheme.colorScheme.onSurface,
        disabledText: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorText: Color = MasudTheme.colorScheme.onSurface,
        focusedContainer: Color = Color.Transparent,
        unfocusedContainer: Color = Color.Transparent,
        disabledContainer: Color = Color.Transparent,
        errorContainer: Color = Color.Transparent,
        cursor: Color = MasudTheme.colorScheme.primary,
        errorCursor: Color = MasudTheme.colorScheme.error,
        textSelectionColors: TextSelectionColors = TextSelectionColors(
            handleColor = MasudTheme.colorScheme.primary,
            backgroundColor = MasudTheme.colorScheme.primary.copy(alpha = 0.4f).compositeOver(MasudTheme.colorScheme.surface),
        ),
        focusedIndicator: Color = MasudTheme.colorScheme.primary,
        unfocusedIndicator: Color = MasudTheme.colorScheme.outline,
        disabledIndicator: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.12f).compositeOver(MasudTheme.colorScheme.surface),
        errorIndicator: Color = MasudTheme.colorScheme.error,
        focusedLabel: Color = MasudTheme.colorScheme.primary,
        unfocusedLabel: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledLabel: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorLabel: Color = MasudTheme.colorScheme.error,
        focusedLeadingIcon: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedLeadingIcon: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledLeadingIcon: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorLeadingIcon: Color = MasudTheme.colorScheme.onSurfaceVariant,
        focusedTrailingIcon: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedTrailingIcon: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledTrailingIcon: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorTrailingIcon: Color = MasudTheme.colorScheme.error,
        focusedPlaceholder: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedPlaceholder: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledPlaceholder: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorPlaceholder: Color = MasudTheme.colorScheme.onSurfaceVariant,
        focusedSupporting: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedSupporting: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledSupporting: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorSupporting: Color = MasudTheme.colorScheme.error,
        focusedPrefix: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedPrefix: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledPrefix: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorPrefix: Color = MasudTheme.colorScheme.onSurfaceVariant,
        focusedSuffix: Color = MasudTheme.colorScheme.onSurfaceVariant,
        unfocusedSuffix: Color = MasudTheme.colorScheme.onSurfaceVariant,
        disabledSuffix: Color = MasudTheme.colorScheme.onSurface.copy(alpha = 0.38f).compositeOver(MasudTheme.colorScheme.surface),
        errorSuffix: Color = MasudTheme.colorScheme.onSurfaceVariant,
    ): M3TextFieldColors = M3TextFieldColors(
        focusedText = focusedText,
        unfocusedText = unfocusedText,
        disabledText = disabledText,
        errorText = errorText,
        focusedContainer = focusedContainer,
        unfocusedContainer = unfocusedContainer,
        disabledContainer = disabledContainer,
        errorContainer = errorContainer,
        cursor = cursor,
        errorCursor = errorCursor,
        textSelectionColors = textSelectionColors,
        focusedIndicator = focusedIndicator,
        unfocusedIndicator = unfocusedIndicator,
        disabledIndicator = disabledIndicator,
        errorIndicator = errorIndicator,
        focusedLabel = focusedLabel,
        unfocusedLabel = unfocusedLabel,
        disabledLabel = disabledLabel,
        errorLabel = errorLabel,
        focusedLeadingIcon = focusedLeadingIcon,
        unfocusedLeadingIcon = unfocusedLeadingIcon,
        disabledLeadingIcon = disabledLeadingIcon,
        errorLeadingIcon = errorLeadingIcon,
        focusedTrailingIcon = focusedTrailingIcon,
        unfocusedTrailingIcon = unfocusedTrailingIcon,
        disabledTrailingIcon = disabledTrailingIcon,
        errorTrailingIcon = errorTrailingIcon,
        focusedPlaceholder = focusedPlaceholder,
        unfocusedPlaceholder = unfocusedPlaceholder,
        disabledPlaceholder = disabledPlaceholder,
        errorPlaceholder = errorPlaceholder,
        focusedSupporting = focusedSupporting,
        unfocusedSupporting = unfocusedSupporting,
        disabledSupporting = disabledSupporting,
        errorSupporting = errorSupporting,
        focusedPrefix = focusedPrefix,
        unfocusedPrefix = unfocusedPrefix,
        disabledPrefix = disabledPrefix,
        errorPrefix = errorPrefix,
        focusedSuffix = focusedSuffix,
        unfocusedSuffix = unfocusedSuffix,
        disabledSuffix = disabledSuffix,
        errorSuffix = errorSuffix,
    )
}
