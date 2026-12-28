// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import ui.masud.basic.MasudBrowserState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucide

internal fun elapsedMillis() = SystemClock.elapsedRealtime()

@Composable
internal fun rememberDemoActions(): DemoActions {
    val context = LocalContext.current
    return remember(context) { DemoActions(context) }
}

internal class DemoActions(private val context: Context) {
    val version by lazy {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }

    @Composable
    fun avatar() = painterResource(R.drawable.avatar_masud)

    fun catalog() = MasudLucide.catalog(context)

    fun vector(name: String, style: MasudIconStyle, weight: FontWeight = FontWeight.Normal) =
        MasudLucide.vector(context, name, style, weight)

    fun copy(text: String): Boolean = try {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("Masud", text))
        clipboard != null
    } catch (_: SecurityException) {
        false
    }

    fun share(url: String, title: String): Boolean {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
            putExtra(Intent.EXTRA_SUBJECT, title)
        }
        return runCatching { context.startActivity(Intent.createChooser(send, null)) }.isSuccess
    }

    fun openArticle(browser: MasudBrowserState, url: String, title: String, html: String): Boolean {
        browser.openHtml(html = html, baseUrl = url, title = title)
        return true
    }
}

internal const val SupportsWebPreview = true
