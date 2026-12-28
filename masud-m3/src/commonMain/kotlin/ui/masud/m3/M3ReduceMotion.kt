// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

@file:Suppress("ktlint:compose:compositionlocal-allowlist") // 桥接模块要能单独设置这些控件的动画。

package ui.masud.m3

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf

/**
 * Material 3 样式的控件是否减弱动画。默认为 `null`，与其他 Masud 组件相同。
 *
 * 页面里的 Masud 组件和这些控件需要不同的动画设置时才用，例如 `masud-material3` 的 `MasudMaterialTheme`
 * 会关掉 Masud 组件的动画，但让这些控件继续跟随系统设置。
 */
public val LocalM3ReduceMotion: ProvidableCompositionLocal<Boolean?> = compositionLocalOf { null }
