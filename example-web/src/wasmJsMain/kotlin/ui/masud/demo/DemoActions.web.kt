// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.skia.Image
import ui.masud.basic.MasudBrowserState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucide
import ui.masud.nativecompat.monotonicNanos
import ui.masud.nativecompat.use
import ui.masud.platform.readBundledResource

internal fun elapsedMillis() = monotonicNanos() / 1_000_000L

@Composable
internal fun rememberDemoActions() = DemoActions

internal object DemoActions {
    val version = "$DemoVersionName Alpha"

    @Composable
    fun avatar() = remember {
        Image.makeFromEncoded(readBundledResource("files/drawable-nodpi/avatar_masud.webp"))
            .use { BitmapPainter(it.toComposeImageBitmap()) }
    }

    fun catalog() = MasudLucide.catalog()

    fun vector(name: String, style: MasudIconStyle, weight: FontWeight = FontWeight.Normal) = MasudLucide.vector(name, style, weight)

    fun copy(text: String): Boolean = copyText(text)

    fun share(url: String, title: String): Boolean = shareLink(url, title)

    /** 链接指向演示用的虚构文章，在新标签页打开随示例提供的正文。 */
    @Suppress("UNUSED_PARAMETER")
    fun openArticle(browser: MasudBrowserState, url: String, title: String, html: String): Boolean = openHtml(html)
}

private fun copyText(text: String): Boolean =
    js("navigator.clipboard ? (navigator.clipboard.writeText(text).catch(() => {}), true) : false")

private fun shareLink(url: String, title: String): Boolean =
    js("navigator.share ? (navigator.share({ url: url, title: title }).catch(() => {}), true) : false")

private fun openHtml(html: String): Boolean =
    js("window.open(URL.createObjectURL(new Blob([html], { type: 'text/html;charset=utf-8' })), '_blank') !== null")

internal const val SupportsWebPreview = false
