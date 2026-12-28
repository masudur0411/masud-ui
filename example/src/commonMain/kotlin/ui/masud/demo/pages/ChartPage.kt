// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import ui.masud.anim.MasudMotionTokens
import ui.masud.basic.MasudChip
import ui.masud.basic.MasudChipGroup
import ui.masud.basic.MasudGauge
import ui.masud.basic.MasudLinearGauge
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudSlider
import ui.masud.basic.Text
import ui.masud.chart.MasudBarArrangement
import ui.masud.chart.MasudBarChart
import ui.masud.chart.MasudChartDefaults
import ui.masud.chart.MasudChartPoint
import ui.masud.chart.MasudChartSeries
import ui.masud.chart.MasudLineChart
import ui.masud.chart.MasudSectorChart
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurText
import ui.masud.effect.content.MasudBlurVisibility
import ui.masud.effect.content.MasudCounterText
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized

/** 图表 */
@Composable
fun ChartPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    DemoPanelsPage(entry, modifier) {
        panel("steps") { StepsBarSection() }
        panel("temperature") { TemperatureLineSection() }
        panel("screen-time") { ScreenTimeBarSection() }
        panel("storage") { StorageSectorSection() }
        panel("gauge") { GaugeSection() }
        panel("stat") {
            DemoSection(tr("读数", "Readouts", "Lecturas"), container = false) { StatDemo() }
        }
    }
}

/** 圆形仪表和线性仪表 */
@Composable
private fun GaugeSection() {
    val cs = MasudTheme.colorScheme
    var battery by rememberSaveable { mutableFloatStateOf(72f) }
    DemoSection(tr("仪表")) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudGauge(battery, label = tr("电量 %"), minLabel = "0", maxLabel = "100")
            MasudGauge(battery * 0.4f + 10f, range = 0f..60f, size = 96.dp, strokeWidth = 8.dp, label = "km/h", color = cs.tertiary)
        }
        MasudLinearGauge(
            battery * 1.28f,
            range = 0f..128f,
            label = tr("存储空间"),
            valueSuffix = " GB",
            minLabel = "0",
            maxLabel = "128 GB",
        )
        MasudSlider(
            battery,
            { battery = it },
            Modifier.fillMaxWidth().semantics { contentDescription = tr("仪表数值") },
            valueRange = 0f..100f,
        )
    }
}

@Composable
private fun StepsBarSection() {
    val cs = MasudTheme.colorScheme
    var rangeIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedBar by remember { mutableStateOf<Int?>(null) }
    val points = if (rangeIndex == 0) WeeklySteps else MonthlySteps
    val avgSteps = if (rangeIndex == 0) WeeklyAverageSteps else MonthlyAverageSteps
    val summaryAlpha = animateFloatAsState(
        targetValue = if (selectedBar == null) 1f else 0f,
        animationSpec = if (selectedBar == null) MasudMotionTokens.Fade else MasudMotionTokens.FadeOut,
        label = "stepsSummaryAlpha",
    )

    DemoSection(
        title = tr("步数"),
        footer = tr("按住柱子左右滑动查看单日步数。"),
    ) {
        MasudSegmentedControl(
            selectedIndex = rangeIndex,
            onSelect = { rangeIndex = it },
            items = StepRanges,
            modifier = Modifier.fillMaxWidth(),
        )
        Column(
            modifier = Modifier.graphicsLayer { alpha = summaryAlpha.value },
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(tr("日均"), style = MasudTheme.textStyles.footnote, color = cs.onSurfaceVariant)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MasudCounterText(
                    value = avgSteps,
                    style = MasudTheme.textStyles.headlineMedium.emphasized(),
                    color = cs.onSurface,
                    format = { NumberFormat.getIntegerInstance().format(it) },
                )
                Text(
                    text = tr("步"),
                    style = MasudTheme.textStyles.subhead,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            MasudBlurText(
                text = if (rangeIndex == 0) tr("周一至周日") else tr("近 30 天"),
                style = MasudTheme.textStyles.footnote,
                color = cs.onSurfaceVariant,
            )
        }
        MasudBarChart(
            points = points,
            modifier = Modifier.fillMaxWidth(),
            valueFormatter = StepFormatter,
            axisValueFormatter = MasudChartDefaults.ValueFormatter,
            behavior = MasudChartDefaults.behavior(annotationAboveChart = true),
            onSelectionChange = { selectedBar = it },
        )
    }
}

@Composable
private fun TemperatureLineSection() {
    val cs = MasudTheme.colorScheme
    val palette = MasudChartDefaults.palette()
    var smooth by rememberSaveable { mutableStateOf(true) }
    var showArea by rememberSaveable { mutableStateOf(true) }
    var compareLow by rememberSaveable { mutableStateOf(false) }
    var showPoints by rememberSaveable { mutableStateOf(false) }

    val series = if (compareLow) DualTempSeries else SingleTempSeries

    DemoSection(
        title = tr("气温"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(tr("未来 7 天"), style = MasudTheme.textStyles.subhead.emphasized(), color = cs.onSurface)
                Text(tr("最高 26°，最低 12°"), style = MasudTheme.textStyles.footnote, color = cs.onSurfaceVariant)
            }
            MasudBlurVisibility(visible = compareLow) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    SeriesLegendDot(label = tr("最高温"), color = palette[0])
                    SeriesLegendDot(label = tr("最低温"), color = palette[1])
                }
            }
        }
        MasudLineChart(
            series = series,
            modifier = Modifier.fillMaxWidth(),
            smooth = smooth,
            showArea = showArea,
            showPoints = showPoints,
            valueFormatter = TempFormatter,
        )
        MasudChipGroup(
            wrap = true,
            contentPadding = PaddingValues(0.dp),
        ) {
            MasudChip(label = tr("平滑"), selected = smooth, onClick = { smooth = !smooth }, showCheck = true)
            MasudChip(label = tr("阴影"), selected = showArea, onClick = { showArea = !showArea }, showCheck = true)
            MasudChip(label = tr("最低温"), selected = compareLow, onClick = { compareLow = !compareLow }, showCheck = true)
            MasudChip(label = tr("圆点"), selected = showPoints, onClick = { showPoints = !showPoints }, showCheck = true)
        }
    }
}

@Composable
private fun ScreenTimeBarSection() {
    val palette = MasudChartDefaults.palette()
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    val arrangement = if (modeIndex == 0) MasudBarArrangement.Stacked else MasudBarArrangement.Grouped

    DemoSection(
        title = tr("屏幕使用时间"),
    ) {
        MasudSegmentedControl(
            selectedIndex = modeIndex,
            onSelect = { modeIndex = it },
            items = BarModes,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            SeriesLegendDot(label = tr("效率"), color = palette[0])
            SeriesLegendDot(label = tr("社交"), color = palette[1])
            SeriesLegendDot(label = tr("媒体"), color = palette[2])
        }
        MasudBarChart(
            series = ScreenTimeSeries,
            modifier = Modifier.fillMaxWidth(),
            arrangement = arrangement,
            valueFormatter = HourFormatter,
        )
    }
}

@Composable
private fun StorageSectorSection() {
    val cs = MasudTheme.colorScheme
    val palette = MasudChartDefaults.palette()
    var selectedSector by remember { mutableStateOf<Int?>(null) }

    DemoSection(
        title = tr("存储空间"),
    ) {
        MasudSectorChart(
            points = StoragePoints,
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
            valueFormatter = GbFormatter,
            onSelectionChange = { selectedSector = it },
        ) { selected ->
            val item = selected?.let { StoragePoints.getOrNull(it) }
            val label = item?.label ?: tr("已用空间")
            val gb = (item?.value ?: StorageTotalGb).roundToLong()
            val detail = if (item != null) {
                val pct = (item.value / StorageTotalGb * 100f).roundToInt()
                tr("占已用 $pct%", "$pct% of used", "$pct% del espacio usado")
            } else {
                tr("共 256 GB")
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                MasudBlurText(
                    text = label,
                    style = MasudTheme.textStyles.footnote,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    minFontScale = 0.85f,
                    contentAlignment = Alignment.Center,
                )
                MasudCounterText(
                    value = gb,
                    style = MasudTheme.textStyles.titleLarge.emphasized(),
                    color = cs.onSurface,
                    format = { "$it GB" },
                )
                MasudBlurText(
                    text = detail,
                    style = MasudTheme.textStyles.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    minFontScale = 0.85f,
                    contentAlignment = Alignment.Center,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    for (col in 0 until 2) {
                        val idx = row * 2 + col
                        val pt = StoragePoints[idx]
                        val dimmed = selectedSector != null && selectedSector != idx
                        val itemAlpha = animateFloatAsState(
                            targetValue = if (dimmed) 0.38f else 1f,
                            animationSpec = if (dimmed) MasudMotionTokens.Fade else MasudMotionTokens.FadeOut,
                            label = "storageLegendAlpha",
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer { alpha = itemAlpha.value },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(9.dp).background(palette[idx % palette.size], CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = pt.label,
                                style = MasudTheme.textStyles.subhead,
                                color = cs.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                            )
                            Text(
                                text = "${pt.value.roundToInt()} GB",
                                style = MasudTheme.textStyles.footnote,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeriesLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MasudTheme.textStyles.footnote, color = MasudTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

private val StepRanges get() = persistentListOf(tr("本周"), tr("本月"))
private val BarModes get() = persistentListOf(tr("堆叠"), tr("并排"))

private val StepFormatter: (Float) -> String = { MasudChartDefaults.formatValue(it).let { v -> tr("$v 步", "$v steps", "$v pasos") } }
private val TempFormatter: (Float) -> String = { "${it.roundToInt()}°" }
private val HourFormatter: (Float) -> String = { MasudChartDefaults.formatValue(it).let { v -> tr("$v 小时", "$v hr", "$v h") } }
private val GbFormatter: (Float) -> String = { "${it.roundToInt()} GB" }

private val WeeklySteps: ImmutableList<MasudChartPoint> get() = persistentListOf(
    MasudChartPoint(tr("周一"), 7420f),
    MasudChartPoint(tr("周二"), 9180f),
    MasudChartPoint(tr("周三"), 6850f),
    MasudChartPoint(tr("周四"), 11280f),
    MasudChartPoint(tr("周五"), 8340f),
    MasudChartPoint(tr("周六"), 13160f),
    MasudChartPoint(tr("周日"), 9650f),
)

private val MonthlySteps: ImmutableList<MasudChartPoint> get() = persistentListOf(
    MasudChartPoint(tr("1日"), 6820f),
    MasudChartPoint(tr("2日"), 8410f),
    MasudChartPoint(tr("3日"), 7930f),
    MasudChartPoint(tr("4日"), 10520f),
    MasudChartPoint(tr("5日"), 9140f),
    MasudChartPoint(tr("6日"), 12480f),
    MasudChartPoint(tr("7日"), 8760f),
    MasudChartPoint(tr("8日"), 6390f),
    MasudChartPoint(tr("9日"), 7580f),
    MasudChartPoint(tr("10日"), 9420f),
    MasudChartPoint(tr("11日"), 8150f),
    MasudChartPoint(tr("12日"), 11060f),
    MasudChartPoint(tr("13日"), 13240f),
    MasudChartPoint(tr("14日"), 9870f),
    MasudChartPoint(tr("15日"), 7120f),
    MasudChartPoint(tr("16日"), 8640f),
    MasudChartPoint(tr("17日"), 6950f),
    MasudChartPoint(tr("18日"), 9530f),
    MasudChartPoint(tr("19日"), 10280f),
    MasudChartPoint(tr("20日"), 12890f),
    MasudChartPoint(tr("21日"), 10140f),
    MasudChartPoint(tr("22日"), 7460f),
    MasudChartPoint(tr("23日"), 8290f),
    MasudChartPoint(tr("24日"), 8910f),
    MasudChartPoint(tr("25日"), 7680f),
    MasudChartPoint(tr("26日"), 11420f),
    MasudChartPoint(tr("27日"), 13650f),
    MasudChartPoint(tr("28日"), 9320f),
    MasudChartPoint(tr("29日"), 8040f),
    MasudChartPoint(tr("30日"), 9510f),
)

private val WeeklyAverageSteps: Long = WeeklySteps.map { it.value.toDouble() }.average().roundToLong()
private val MonthlyAverageSteps: Long = MonthlySteps.map { it.value.toDouble() }.average().roundToLong()

private val HighTempPoints: ImmutableList<MasudChartPoint> get() = persistentListOf(
    MasudChartPoint(tr("周一"), 21f),
    MasudChartPoint(tr("周二"), 23f),
    MasudChartPoint(tr("周三"), 19f),
    MasudChartPoint(tr("周四"), 22f),
    MasudChartPoint(tr("周五"), 26f),
    MasudChartPoint(tr("周六"), 25f),
    MasudChartPoint(tr("周日"), 22f),
)

private val LowTempPoints: ImmutableList<MasudChartPoint> get() = persistentListOf(
    MasudChartPoint(tr("周一"), 13f),
    MasudChartPoint(tr("周二"), 15f),
    MasudChartPoint(tr("周三"), 12f),
    MasudChartPoint(tr("周四"), 14f),
    MasudChartPoint(tr("周五"), 17f),
    MasudChartPoint(tr("周六"), 16f),
    MasudChartPoint(tr("周日"), 14f),
)

private val SingleTempSeries: ImmutableList<MasudChartSeries> get() = persistentListOf(
    MasudChartSeries(tr("最高温"), HighTempPoints),
)

private val DualTempSeries: ImmutableList<MasudChartSeries> get() = persistentListOf(
    MasudChartSeries(tr("最高温"), HighTempPoints),
    MasudChartSeries(tr("最低温"), LowTempPoints),
)

private val ScreenTimeSeries: ImmutableList<MasudChartSeries> get() = persistentListOf(
    MasudChartSeries(
        name = tr("效率"),
        points = persistentListOf(
            MasudChartPoint(tr("周一"), 2.4f),
            MasudChartPoint(tr("周二"), 2.8f),
            MasudChartPoint(tr("周三"), 3.1f),
            MasudChartPoint(tr("周四"), 2.6f),
            MasudChartPoint(tr("周五"), 2.2f),
            MasudChartPoint(tr("周六"), 1.1f),
            MasudChartPoint(tr("周日"), 1.3f),
        ),
    ),
    MasudChartSeries(
        name = tr("社交"),
        points = persistentListOf(
            MasudChartPoint(tr("周一"), 1.2f),
            MasudChartPoint(tr("周二"), 1.0f),
            MasudChartPoint(tr("周三"), 1.4f),
            MasudChartPoint(tr("周四"), 1.1f),
            MasudChartPoint(tr("周五"), 1.8f),
            MasudChartPoint(tr("周六"), 2.3f),
            MasudChartPoint(tr("周日"), 2.0f),
        ),
    ),
    MasudChartSeries(
        name = tr("媒体"),
        points = persistentListOf(
            MasudChartPoint(tr("周一"), 0.9f),
            MasudChartPoint(tr("周二"), 0.7f),
            MasudChartPoint(tr("周三"), 1.1f),
            MasudChartPoint(tr("周四"), 0.8f),
            MasudChartPoint(tr("周五"), 1.5f),
            MasudChartPoint(tr("周六"), 2.6f),
            MasudChartPoint(tr("周日"), 2.2f),
        ),
    ),
)

private val StoragePoints: ImmutableList<MasudChartPoint> get() = persistentListOf(
    MasudChartPoint(tr("应用"), 68f),
    MasudChartPoint(tr("照片"), 46f),
    MasudChartPoint(tr("媒体"), 29f),
    MasudChartPoint(tr("系统数据"), 19f),
)

private val StorageTotalGb: Float = StoragePoints.sumOf { it.value.toDouble() }.toFloat()
