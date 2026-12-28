// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.platform.Win32NativeClipboard
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.runBlocking
import org.jetbrains.skia.Image
import platform.windows.SW_SHOWNORMAL
import platform.windows.ShellExecuteW
import ui.masud.basic.MasudBrowserState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucide
import ui.masud.nativecompat.environmentVariable
import ui.masud.nativecompat.monotonicNanos
import ui.masud.nativecompat.use
import ui.masud.nativewin.writeNativeFile

internal fun elapsedMillis() = monotonicNanos() / 1_000_000L

@Composable
internal fun rememberDemoActions() = DemoActions

internal object DemoActions {
    val version = DemoVersionName

    @Composable
    fun avatar() = remember {
        val bytes = runBlocking { demoPhotoBytes(R.drawable.avatar_masud) }
        Image.makeFromEncoded(bytes).use { BitmapPainter(it.toComposeImageBitmap()) }
    }

    fun catalog() = MasudLucide.catalog()

    fun vector(name: String, style: MasudIconStyle, weight: FontWeight = FontWeight.Normal) = MasudLucide.vector(name, style, weight)

    fun copy(text: String): Boolean = runCatching { Win32NativeClipboard.setText(text) }.isSuccess

    fun share(url: String, title: String): Boolean = false

    fun openArticle(browser: MasudBrowserState, url: String, title: String, html: String): Boolean {
        // 链接指向演示用的虚构文章，只打开随应用提供的本地正文。
        val path = "${environmentVariable("TEMP") ?: return false}\\masud-article.html"
        if (!writeNativeFile(path, html.encodeToByteArray())) return false
        return ShellExecuteW(null, "open", path, null, null, SW_SHOWNORMAL) != null
    }
}

internal const val SupportsWebPreview = false
