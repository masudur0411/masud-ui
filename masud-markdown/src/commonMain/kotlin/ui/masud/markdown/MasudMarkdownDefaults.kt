// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.markdown

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ui.masud.theme.MasudTheme

/**
 * Markdown 的显示样式，用 [MasudMarkdownDefaults.style] 创建。
 *
 * @property text 正文，也决定列表的缩进。引用里的正文改用 [secondaryColor]。
 * @property heading1 一级标题。
 * @property heading2 二级标题。
 * @property heading3 三级标题。
 * @property heading4 四到六级标题。
 * @property code 代码块的文字。行内代码只使用它的字体，字号跟随所在的文字。
 * @property secondaryColor 引用文字、列表符号和编号的颜色。
 * @property linkColor 链接的颜色。
 * @property codeContainer 代码块和行内代码的底色。
 * @property dividerColor 分隔线、表格横线和引用竖线的颜色。
 * @property codeShape 代码块的形状。
 * @property blockSpacing 段落之间的距离。标题前后和列表各项的距离按比例推算。
 */
@Immutable
public data class MasudMarkdownStyle(
    val text: TextStyle,
    val heading1: TextStyle,
    val heading2: TextStyle,
    val heading3: TextStyle,
    val heading4: TextStyle,
    val code: TextStyle,
    val secondaryColor: Color,
    val linkColor: Color,
    val codeContainer: Color,
    val dividerColor: Color,
    val codeShape: Shape,
    val blockSpacing: Dp,
)

/** [MasudMarkdown] 的默认样式。 */
public object MasudMarkdownDefaults {
    /** 段落之间的默认距离。 */
    public val BlockSpacing: Dp = 12.dp

    /** 创建 Markdown 的样式，没有传入的部分取自当前主题。各项的含义见 [MasudMarkdownStyle]。 */
    @Composable
    public fun style(
        text: TextStyle = textStyle(),
        heading1: TextStyle = headingStyle(1),
        heading2: TextStyle = headingStyle(2),
        heading3: TextStyle = headingStyle(3),
        heading4: TextStyle = headingStyle(4),
        code: TextStyle = codeStyle(),
        secondaryColor: Color = MasudTheme.colorScheme.onSurfaceVariant,
        linkColor: Color = MasudTheme.colorScheme.primary,
        codeContainer: Color = MasudTheme.colorScheme.run { onSurface.copy(alpha = if (isDark) 0.12f else 0.06f) },
        dividerColor: Color = MasudTheme.colorScheme.outlineVariant,
        codeShape: Shape = MasudTheme.shapes.medium,
        blockSpacing: Dp = BlockSpacing,
    ): MasudMarkdownStyle {
        val style = MasudMarkdownStyle(
            text = text,
            heading1 = heading1,
            heading2 = heading2,
            heading3 = heading3,
            heading4 = heading4,
            code = code,
            secondaryColor = secondaryColor,
            linkColor = linkColor,
            codeContainer = codeContainer,
            dividerColor = dividerColor,
            codeShape = codeShape,
            blockSpacing = blockSpacing,
        )
        return remember(style) { style }
    }

    @Composable
    private fun textStyle(): TextStyle {
        val body = MasudTheme.textStyles.body
        val color = MasudTheme.colorScheme.onSurface
        // 列表行的行高偏紧，成段阅读时放宽到字号的 1.5 倍
        return remember(body, color) {
            body.copy(color = color, lineHeight = if (body.fontSize.isSp) body.fontSize * 1.5f else body.lineHeight)
        }
    }

    @Composable
    private fun headingStyle(level: Int): TextStyle {
        val styles = MasudTheme.textStyles
        val color = MasudTheme.colorScheme.onSurface
        return remember(styles, color, level) {
            when (level) {
                1 -> styles.titleLarge.copy(color = color, fontWeight = FontWeight.Bold)
                2 -> styles.titleLarge.copy(color = color, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 26.sp)
                3 -> styles.navTitle.copy(color = color)
                else -> styles.subhead.copy(color = color, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    @Composable
    private fun codeStyle(): TextStyle {
        val footnote = MasudTheme.textStyles.footnote
        val color = MasudTheme.colorScheme.onSurface
        return remember(footnote, color) { footnote.copy(color = color, fontFamily = FontFamily.Monospace, lineHeight = 20.sp) }
    }
}
