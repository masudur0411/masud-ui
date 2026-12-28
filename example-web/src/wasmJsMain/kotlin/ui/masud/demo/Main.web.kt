// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.w3c.dom.url.URLSearchParams
import ui.masud.icons.MasudLucide
import ui.masud.platform.MasudViewport
import ui.masud.platform.loadWebResource
import ui.masud.platform.preloadWebResources

/** 绘制时立即要用、来不及等下载的文件。照片在打开页面时才下载。 */
private val startupResources = listOf(
    "masud-icons/lucide.txt",
    "masud-icons/lucide-index.txt",
    "masud-icons/lucide-aliases.txt",
    "masud-icons/lucide-zh.txt",
    "files/font/noto_sans.ttf",
    "files/font/noto_serif.ttf",
    "files/font/noto_mono.otf",
    "files/drawable-nodpi/avatar_masud.webp",
    "font/nothing_inter.ttf",
    "font/doto.ttf",
)

/**
 * 网页入口。地址里可以指定从哪一页打开、用什么语言，例如 `?page=slider&lang=en`。
 */
fun main() {
    val query = URLSearchParams(window.location.search.toJsString())
    val language = query.get("lang")
    DemoLanguage.initialize(DemoLocale.entries.firstOrNull { it.tag.substringBefore('-') == language?.substringBefore('-') }?.tag)
    MainScope().launch {
        preloadWebResources(startupResources)
        MasudLucide.preload()
        MasudViewport("masud") {
            var warm by remember { mutableStateOf(false) }
            if (warm) {
                LoadCommonHanzi()
                // 地址里的页面不存在时打开首页
                DemoRoot(query.get("page")?.takeIf { it.startsWith("home") || routeTitle(it) != it })
                RemoveLoadingScreen()
            } else {
                WarmUp { warm = true }
            }
        }
    }
}

/** 界面画出来之后再撤掉加载画面。 */
@Composable
private fun RemoveLoadingScreen() {
    LaunchedEffect(Unit) {
        repeat(3) { withFrameNanos { } }
        document.getElementById("loading")?.remove()
    }
}

/** 自带字体只收了示例文案用到的字。界面显示后再下载其余常用字，访客自己输入的内容才不会显示成空白。 */
@Composable
private fun LoadCommonHanzi() {
    val resolver = LocalFontFamilyResolver.current
    LaunchedEffect(resolver) {
        val bytes = loadWebResource("font/noto_sans_common.ttf")
        resolver.preload(FontFamily(Font(identity = "noto_sans_common", getData = { bytes })))
    }
}
