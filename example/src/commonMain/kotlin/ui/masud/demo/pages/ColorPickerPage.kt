// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt
import ui.masud.basic.MasudSheetDetent
import ui.masud.basic.Text
import ui.masud.basic.masudSheetBackdrop
import ui.masud.basic.rememberSaveableMasudSheetState
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.tr
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.picker.MasudColorWell
import ui.masud.shape.MasudCapsule
import ui.masud.shape.MasudConcentric
import ui.masud.theme.MasudTheme

/** 颜色选择：色块 + 选色面板 */
@Composable
fun ColorPickerPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    var accentArgb by rememberSaveable { mutableIntStateOf(0xFF0A84FF.toInt()) }
    var paperArgb by rememberSaveable { mutableIntStateOf(0xFFFFF4D6.toInt()) }
    val accent = Color(accentArgb)
    val paper = Color(paperArgb)
    val inkColor = if (paper.luminance() > 0.45f) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val accentOnPaper = accent.compositeOver(paper)
    val badgeInk = if (accentOnPaper.luminance() > 0.45f) Color(0xFF1C1C1E) else Color.White
    val textContrast = wcagContrast(inkColor, paper)
    val accentContrast = wcagContrast(accentOnPaper, paper)
    val previewFooter = String.format(
        Locale.US,
        tr("正文对比度 %.1f:1，强调色对比度 %.1f:1。"),
        textContrast,
        accentContrast,
    )

    val accentSheet = rememberSaveableMasudSheetState(initial = MasudSheetDetent.Large)
    val paperSheet = rememberSaveableMasudSheetState(initial = MasudSheetDetent.Large)
    DemoPanelsPage(entry, modifier.masudSheetBackdrop(accentSheet).masudSheetBackdrop(paperSheet)) {
        panel {
            MasudListSection(header = tr("颜色")) {
                MasudListRow(
                    title = tr("强调色"),
                    subtitle = accent.opacitySubtitle(),
                    value = accent.hexRgb(),
                    trailing = {
                        MasudColorWell(
                            accentSheet,
                            accent,
                            { accentArgb = it.toArgb() },
                            title = tr("强调色"),
                            presets = listOf(Color(0xFF0A84FF), Color(0xFF248A3D), Color(0xFFAF52DE)),
                        )
                    },
                )
                MasudListRow(
                    title = tr("纸张"),
                    value = paper.hexRgb(),
                    trailing = {
                        MasudColorWell(
                            paperSheet,
                            paper,
                            { paperArgb = it.toArgb() },
                            title = tr("纸张"),
                            supportsAlpha = false,
                            presets = listOf(Color.White, Color(0xFFFFF4D6), Color(0xFF1C1C1E)),
                        )
                    },
                )
            }
        }
        panel {
            DemoSection(tr("预览")) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(paper, MasudConcentric.shape(fallback = 16.dp))
                        .padding(16.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                tr("今天的便签"),
                                style = MasudTheme.textStyles.body.copy(fontWeight = FontWeight.SemiBold),
                                color = inkColor,
                            )
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .background(accent, MasudCapsule)
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    String.format(Locale.US, tr("对比度 %.1f:1"), textContrast),
                                    style = MasudTheme.textStyles.footnote.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = badgeInk,
                                )
                            }
                        }
                        Text(
                            tr("下午路过花店买一束洋甘菊，顺便取干洗的外套。"),
                            style = MasudTheme.textStyles.subhead,
                            color = inkColor.copy(alpha = 0.78f),
                        )
                        Box(
                            Modifier
                                .height(6.dp)
                                .fillMaxWidth(0.6f)
                                .background(accent, MasudCapsule),
                        )
                    }
                }
            }
        }
    }
}

private fun Color.hexRgb(): String = String.format(Locale.US, "#%06X", toArgb() and 0xFFFFFF)

private fun Color.opacitySubtitle(): String? {
    val pct = (alpha * 100f).roundToInt()
    return if (pct < 100) tr("不透明度 $pct%", "Opacity $pct%", "Opacidad: $pct %") else null
}

private fun wcagContrast(fg: Color, bg: Color): Float {
    val l1 = maxOf(fg.luminance(), bg.luminance())
    val l2 = minOf(fg.luminance(), bg.luminance())
    return (l1 + 0.05f) / (l2 + 0.05f)
}
