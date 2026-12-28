// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.about

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.basic.MasudBarIconButton
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.rememberDemoNavigation
import ui.masud.demo.tr
import ui.masud.theme.MasudTheme

/** 首页右上角的团子按钮，打开关于页。 */
@Composable
internal fun AboutButton() {
    val nav = rememberDemoNavigation()
    MasudBarIconButton(
        onClick = { nav.open("about") },
        modifier = Modifier.catalogTarget().semantics { contentDescription = tr("关于") },
        navId = "about",
        contentKey = "about",
    ) {
        DangoMark(Modifier.size(24.dp), tint = MasudTheme.colorScheme.primary)
    }
}
