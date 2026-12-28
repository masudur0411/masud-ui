// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.markdown

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalUriHandler
import kotlin.concurrent.Volatile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 按当前主题显示一段 Markdown，适合更新日志、协议和 README。
 * 内容有好几屏时，把 [masudMarkdown] 放进 `LazyColumn`，只排版看得见的部分。
 *
 * 短文立即显示。超过约两千字时在后台解析，完成前是空白的；换成新的长文时，解析完成前继续显示上一篇。
 * 需要一出现就有内容，先用 [parseMasudMarkdown] 解析好再传入。
 *
 * 本身不滚动，也没有边距和底色。要让文字可以选取，外面包一层 `SelectionContainer`。
 *
 * ```kotlin
 * MasudMarkdown("## 更新内容\n\n- 修复**同步失败**\n- 查看[完整说明](https://example.com)")
 * ```
 *
 * @param text Markdown 原文。图片只显示替代文字，HTML 标签会被忽略。
 * @param onLinkClick 点击链接时调用，参数是地址。返回 `true` 表示已经处理，返回 `false` 则交给系统打开，
 *   系统只会打开 http、https 和 mailto。传 `null` 时，其他协议和相对地址的链接显示为普通文字。
 * @param style 字体、颜色和间距。
 */
@Composable
public fun MasudMarkdown(
    text: String,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Boolean)? = null,
    style: MasudMarkdownStyle = MasudMarkdownDefaults.style(),
) {
    val document = rememberParsedMarkdown(text)
    Box(modifier.fillMaxWidth()) {
        if (document != null) MasudMarkdown(document, onLinkClick = onLinkClick, style = style)
    }
}

/**
 * 显示已经解析好的 Markdown，第一帧就有完整内容。
 *
 * @param document 由 [parseMasudMarkdown] 生成。
 * @param onLinkClick 点击链接时调用，规则与接收文字的版本相同。
 * @param style 字体、颜色和间距。
 */
@Composable
public fun MasudMarkdown(
    document: MasudMarkdownDocument,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Boolean)? = null,
    style: MasudMarkdownStyle = MasudMarkdownDefaults.style(),
) {
    val onOpen = rememberLinkOpener(onLinkClick)
    Column(modifier.fillMaxWidth()) {
        document.rows.forEach { row ->
            MarkdownRowLayout(row, style, allowAnyLink = onLinkClick != null, onOpen = onOpen)
        }
    }
}

/**
 * 把一篇 Markdown 逐段放进 `LazyColumn`，适合协议、README 这类长文。前后可以有其他列表项。
 *
 * ```kotlin
 * LazyColumn(contentPadding = PaddingValues(16.dp)) {
 *     masudMarkdown(document)
 * }
 * ```
 *
 * @param document 由 [parseMasudMarkdown] 生成，建议在后台线程解析。
 * @param modifier 用于每一段，例如左右边距。
 * @param onLinkClick 点击链接时调用，规则与 [MasudMarkdown] 相同。
 * @param style 字体、颜色和间距。传 `null` 使用 [MasudMarkdownDefaults.style]。
 */
public fun LazyListScope.masudMarkdown(
    document: MasudMarkdownDocument,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Boolean)? = null,
    style: MasudMarkdownStyle? = null,
) {
    items(count = document.rows.size, contentType = { document.rows[it].content::class }) { index ->
        MarkdownRowLayout(
            row = document.rows[index],
            style = style ?: MasudMarkdownDefaults.style(),
            allowAnyLink = onLinkClick != null,
            onOpen = rememberLinkOpener(onLinkClick),
            modifier = modifier,
        )
    }
}

@Composable
private fun rememberLinkOpener(onLinkClick: ((String) -> Boolean)?): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    return remember(uriHandler, onLinkClick) {
        { url ->
            if (onLinkClick?.invoke(url) != true && isOpenableMarkdownLink(url)) {
                // 设备上没有能打开它的应用时会抛出异常，这时什么也不做
                runCatching { uriHandler.openUri(url) }
            }
        }
    }
}

/** 短文当场解析。长文在后台解析，完成前返回上一篇，没有上一篇时返回 `null`。 */
@Composable
private fun rememberParsedMarkdown(text: String): MasudMarkdownDocument? {
    // 预览工具不等后台任务
    val immediate = text.length <= ImmediateLength || LocalInspectionMode.current
    val ready = remember(text, immediate) { if (immediate) parseMasudMarkdown(text) else MarkdownCache.find(text) }
    val latest = remember { mutableStateOf(ready) }
    LaunchedEffect(text, ready) {
        latest.value = ready ?: withContext(Dispatchers.Default) { parseMasudMarkdown(text) }.also { MarkdownCache.store(text, it) }
    }
    return ready ?: latest.value
}

private const val ImmediateLength = 2000

/** 记住最近几篇长文。滚出列表再回来、旋转屏幕后立即有内容，高度不会先塌下去 */
private object MarkdownCache {
    private const val Capacity = 6

    // 整表替换，多个线程同时写最多少记一篇
    @Volatile private var entries: List<Pair<String, MasudMarkdownDocument>> = emptyList()

    fun find(text: String): MasudMarkdownDocument? = entries.firstOrNull { it.first == text }?.second

    fun store(text: String, document: MasudMarkdownDocument) {
        entries = (listOf(text to document) + entries.filter { it.first != text }).take(Capacity)
    }
}
