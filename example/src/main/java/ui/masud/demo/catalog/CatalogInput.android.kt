// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape

internal fun Modifier.catalogTarget(shape: Shape? = null, onActivate: (() -> Unit)? = null): Modifier = this

internal fun Modifier.catalogSearchFocus(): Modifier = this

@Composable
internal fun Modifier.catalogShortcuts(enabled: Boolean, onSearch: () -> Unit, onBack: () -> Boolean): Modifier = this
