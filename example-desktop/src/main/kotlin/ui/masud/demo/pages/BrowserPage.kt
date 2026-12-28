// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import ui.masud.basic.MasudToastHost
import ui.masud.basic.rememberMasudToastState
import ui.masud.demo.browserUnavailable
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.demoItem
import ui.masud.demo.tr
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection

@Composable
fun BrowserPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val handler = LocalUriHandler.current
    val toast = rememberMasudToastState()
    DemoPage(entry, modifier, overlay = { MasudToastHost(toast) }) {
        demoItem("online") {
            MasudListSection(
                header = tr("在线网页"),
                footer = tr(
                    "桌面版没有内置 WebView，链接在默认浏览器中打开。",
                    "Desktop has no embedded WebView. Links open in your default browser.",
                    "La versión de escritorio no incluye WebView. Los enlaces se abren en el navegador predeterminado.",
                ),
            ) {
                listOf(
                    tr("Masud 开源仓库") to "github.com/masudur0411/masud-compose",
                    tr("Android 开发者文档") to "developer.android.com/jetpack/compose",
                    tr("MDN Web 文档") to "developer.mozilla.org",
                ).forEach { (title, address) ->
                    val openLink = {
                        val url = "https://$address"
                        runCatching { handler.openUri(url) }.onFailure { toast.show(browserUnavailable()) }
                        Unit
                    }
                    MasudListRow(
                        title,
                        modifier = Modifier.catalogTarget(onActivate = openLink),
                        subtitle = address,
                        chevron = true,
                        onClick = openLink,
                    )
                }
            }
        }
    }
}
