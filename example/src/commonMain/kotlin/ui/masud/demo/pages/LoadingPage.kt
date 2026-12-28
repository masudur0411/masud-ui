// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.masud.basic.MasudActivityIndicator
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudDownloadButton
import ui.masud.basic.MasudDownloadState
import ui.masud.basic.MasudIconButton
import ui.masud.basic.MasudProgressBar
import ui.masud.basic.MasudProgressRing
import ui.masud.basic.MasudSegmentedControl
import ui.masud.basic.MasudSkeleton
import ui.masud.basic.MasudTaskProgressCard
import ui.masud.basic.MasudWavyProgressBar
import ui.masud.basic.MasudWavyProgressRing
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.demoPhoto
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurCrossfade
import ui.masud.effect.content.MasudCounterText
import ui.masud.effect.content.MasudMorphIcon
import ui.masud.shape.MasudCapsule
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudTheme

/** 加载与进度：转圈、进度环、进度条、骨架占位等。 */
@Composable
fun LoadingPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(tr("转圈")) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MasudActivityIndicator(size = 20.dp)
                    MasudActivityIndicator(size = 36.dp)
                    Box(
                        Modifier.size(56.dp).background(cs.inverseSurface, MasudRoundedRectangle(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        MasudActivityIndicator(size = 28.dp, color = cs.inverseOnSurface)
                    }
                    MasudActivityIndicator(size = 28.dp, color = cs.primary)
                }
                Box(
                    Modifier.fillMaxWidth().height(180.dp).background(cs.scrim.copy(alpha = 0.12f), MasudRoundedRectangle(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        Modifier
                            .size(124.dp)
                            .background(cs.surfaceContainerHighest, MasudRoundedRectangle(24.dp)),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MasudActivityIndicator(size = 36.dp, color = cs.onSurface)
                        Spacer(Modifier.height(12.dp))
                        Text(tr("正在同步"), style = ts.subhead, color = cs.onSurface)
                    }
                }
            }
        }
        panel {
            DemoSection(tr("按钮里的加载")) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    DemoPhotoImage(StoreCover[0], rememberDemoPhotos(StoreCover), Modifier.size(56.dp).clip(MasudRoundedRectangle(14.dp)))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(tr("Masud 相册"), style = ts.body, color = cs.onSurface, maxLines = 1)
                        Text(tr("照片与视频"), style = ts.footnote, color = cs.onSurfaceVariant, maxLines = 1)
                    }
                    DownloadButton()
                }
                LoadingButton(Modifier.align(Alignment.CenterHorizontally))
            }
            DemoSection(tr("进度")) {
                AutoProgressDemo()
                StorageBar()
            }
        }
        panel {
            DemoSection(
                title = tr("波浪进度"),
            ) {
                WavyProgressDemo()
            }
        }
        panel { TransferCard() }
        panel {
            DemoSection(tr("骨架占位")) {
                var loading by rememberSaveable { mutableStateOf(true) }
                var round by rememberSaveable { mutableIntStateOf(0) }
                LaunchedEffect(round) {
                    loading = true
                    delay(1800)
                    loading = false
                }
                repeat(3) { i ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MasudSkeleton(loading, shape = MasudCapsule) {
                            Box(
                                Modifier.size(
                                    40.dp,
                                ).background(listOf(cs.primaryContainer, cs.secondaryContainer, cs.tertiaryContainer)[i], MasudCapsule),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            MasudSkeleton(loading) { Text(listOf(tr("小明"), tr("设计组"), tr("妈妈"))[i], style = ts.body, color = cs.onSurface) }
                            MasudSkeleton(loading) {
                                Text(listOf(tr("今晚吃什么？"), tr("评审改到明天下午"), tr("到家了吗"))[i], style = ts.footnote, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
                MasudButton({ round++ }, Modifier.align(Alignment.CenterHorizontally), style = MasudButtonStyle.Tonal) { Text(tr("重新加载")) }
            }
        }
    }
}

private enum class TransferPhase { Connecting, Sending, Cancelled, Complete }

private const val FileSizeMb = 192

/** 传输任务卡片 */
@Composable
private fun TransferCard() {
    var phase by rememberSaveable { mutableStateOf(TransferPhase.Sending) }
    var sent by rememberSaveable { mutableIntStateOf(72) }
    LaunchedEffect(phase) {
        when (phase) {
            TransferPhase.Connecting -> {
                delay(1200)
                if (phase == TransferPhase.Connecting) phase = TransferPhase.Sending
            }

            TransferPhase.Sending -> {
                while (phase == TransferPhase.Sending && sent < FileSizeMb) {
                    delay(500)
                    if (phase == TransferPhase.Sending) sent = (sent + 2).coerceAtMost(FileSizeMb)
                }
                if (sent == FileSizeMb) phase = TransferPhase.Complete
            }

            TransferPhase.Cancelled, TransferPhase.Complete -> Unit
        }
    }
    val running = phase == TransferPhase.Sending || phase == TransferPhase.Connecting
    val action = if (running) {
        tr("取消传输", "Cancel transfer", "Cancelar transferencia")
    } else {
        tr("重新发送", "Send again", "Volver a enviar")
    }
    MasudTaskProgressCard(
        title = tr(
            "城市声音档案_春季录音_傍晚的渡口与最后一班轮船_立体声原始录音.wav",
            "City sound archive_Spring_Ferry landing at dusk and the last boat_Stereo master.wav",
            "Archivo sonoro urbano_Primavera_El muelle al anochecer y el último barco_Original estéreo.wav",
        ),
        progress = if (phase == TransferPhase.Connecting) null else sent.toFloat() / FileSizeMb,
        status = when (phase) {
            TransferPhase.Connecting -> tr("正在连接", "Connecting", "Conectando")
            TransferPhase.Sending -> tr("正在发送", "Sending", "Enviando")
            TransferPhase.Cancelled -> tr("已取消", "Cancelled", "Cancelada")
            TransferPhase.Complete -> tr("已发送", "Sent", "Enviado")
        },
        rate = if (phase == TransferPhase.Sending) "4 MB/s" else null,
    ) {
        MasudIconButton(
            onClick = {
                if (running) {
                    phase = TransferPhase.Cancelled
                } else {
                    sent = 0
                    phase = TransferPhase.Connecting
                }
            },
            modifier = Modifier.semantics { contentDescription = action },
        ) {
            MasudMorphIcon((if (running) DemoIcons.CLOSE else DemoIcons.REFRESH).vector())
        }
    }
}

private enum class Download { Get, Waiting, Loading, Open }

/** App Store 的「获取」按钮：获取 → 等待 → 下载 → 打开 */
@Composable
private fun DownloadButton() {
    val cs = MasudTheme.colorScheme
    var state by rememberSaveable { mutableStateOf(Download.Get) }
    var progress by rememberSaveable { mutableFloatStateOf(0f) }
    LaunchedEffect(state) {
        when (state) {
            Download.Waiting -> {
                delay(1200)
                progress = 0f
                state = Download.Loading
            }

            Download.Loading -> {
                while (progress < 1f) {
                    delay(40)
                    progress = (progress + 0.012f).coerceAtMost(1f)
                }
                delay(250)
                state = Download.Open
            }

            else -> Unit
        }
    }
    MasudDownloadButton(
        state = when (state) {
            Download.Get -> MasudDownloadState.Idle
            Download.Waiting -> MasudDownloadState.Waiting
            Download.Loading -> MasudDownloadState.Loading(progress)
            Download.Open -> MasudDownloadState.Done
        },
        label = tr("获取"),
        doneLabel = tr("打开"),
        onClick = {
            state = when (state) {
                Download.Get -> Download.Waiting
                Download.Waiting, Download.Loading -> Download.Get
                Download.Open -> Download.Get
            }
        },
    )
}

/** 自动推进的进度演示，窗口失焦时暂停 */
@Composable
private fun AutoProgressDemo() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val active = LocalWindowInfo.current.isWindowFocused
    var p by rememberSaveable { mutableFloatStateOf(0f) }
    var bar by rememberSaveable { mutableFloatStateOf(0.35f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            delay(60)
            p = if (p >= 1f) 0f else (p + 0.012f).coerceAtMost(1f)
        }
    }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            delay(1200)
            bar = if (bar > 0.9f) 0.1f else bar + 0.2f
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MasudProgressRing(p)
        MasudProgressRing(null)
        MasudProgressRing(p, size = 56.dp, strokeWidth = 6.dp) {
            Text(
                "${(p * 100).roundToInt()}%",
                style = ts.footnote.copy(fontFeatureSettings = "tnum"),
                color = cs.onSurface,
            )
        }
        MasudProgressRing(p, size = 44.dp, strokeWidth = 4.dp, color = cs.tertiary)
    }
    MasudProgressBar(bar, height = 4.dp)
    MasudProgressBar(color = cs.tertiary)
}

/** iOS 储存空间条 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StorageBar() {
    val cs = MasudTheme.colorScheme
    val parts = remember(cs.primary, cs.tertiary, cs.secondary, cs.outline) {
        listOf(
            Triple(tr("照片"), 0.32f, cs.primary),
            Triple(tr("应用"), 0.22f, cs.tertiary),
            Triple(tr("系统"), 0.14f, cs.secondary),
            Triple(tr("其他"), 0.08f, cs.outline),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(MasudCapsule)
                .background(cs.surfaceContainerHighest),
        ) {
            parts.forEach { (_, w, c) ->
                Box(Modifier.weight(w).height(12.dp).background(c))
                Box(Modifier.width(1.5.dp).height(12.dp).background(cs.surfaceContainerLowest))
            }
            Spacer(Modifier.weight(0.24f))
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            parts.forEach { (label, _, c) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).background(c, MasudCapsule))
                    Spacer(Modifier.width(5.dp))
                    Text(label, style = MasudTheme.textStyles.footnote, color = cs.onSurfaceVariant)
                }
            }
        }
    }
}

private enum class Submit { Idle, Busy, Done }

/** 按钮里的加载：提交 → 转圈 → 已提交 → 恢复 */
@Composable
private fun LoadingButton(modifier: Modifier = Modifier) {
    var state by rememberSaveable { mutableStateOf(Submit.Idle) }
    LaunchedEffect(state) {
        when (state) {
            Submit.Busy -> {
                delay(1500)
                state = Submit.Done
            }

            Submit.Done -> {
                delay(1200)
                state = Submit.Idle
            }

            Submit.Idle -> Unit
        }
    }
    MasudButton({ if (state == Submit.Idle) state = Submit.Busy }, modifier) {
        MasudBlurCrossfade(state) { s ->
            val on = MasudTheme.colorScheme.onPrimary
            when (s) {
                Submit.Idle -> Text(tr("提交"), color = on)

                Submit.Busy -> Row(verticalAlignment = Alignment.CenterVertically) {
                    MasudActivityIndicator(size = 18.dp, color = on)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("提交中"), color = on)
                }

                Submit.Done -> Text(tr("已提交"), color = on)
            }
        }
    }
}

private val WavyPresetValues = floatArrayOf(0.25f, 0.60f, 1.00f)
private val WavyPresetLabels = persistentListOf("25%", "60%", "100%")

@Composable
private fun WavyProgressDemo() {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    var active by rememberSaveable { mutableStateOf(true) }
    var presetIndex by rememberSaveable { mutableIntStateOf(1) }
    val progress = WavyPresetValues[presetIndex.coerceIn(0, WavyPresetValues.lastIndex)]
    val percent = (progress * 100f).roundToInt().toLong()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MasudWavyProgressRing(
                progress = progress,
                active = active,
                size = 64.dp,
                strokeWidth = 4.5.dp,
            ) {
                MasudCounterText(
                    value = percent,
                    style = ts.footnote,
                    color = cs.onSurface,
                    format = { "$it%" },
                )
            }
            MasudWavyProgressRing(
                progress = null,
                active = active,
                size = 52.dp,
                color = cs.tertiary,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MasudWavyProgressBar(
                progress = progress,
                active = active,
            )
            MasudWavyProgressBar(
                progress = null,
                active = active,
                color = cs.tertiary,
            )
        }

        MasudSegmentedControl(
            selectedIndex = presetIndex,
            onSelect = { presetIndex = it },
            items = WavyPresetLabels,
            modifier = Modifier.fillMaxWidth(),
        )

        MasudButtonGroup(Modifier.fillMaxWidth()) {
            MasudButton(
                onClick = { active = true },
                modifier = Modifier.weight(1f),
                style = if (active) MasudButtonStyle.Filled else MasudButtonStyle.Tonal,
            ) {
                Text(tr("运行"))
            }
            MasudButton(
                onClick = { active = false },
                modifier = Modifier.weight(1f),
                style = if (!active) MasudButtonStyle.Filled else MasudButtonStyle.Tonal,
            ) {
                Text(tr("暂停"))
            }
        }
    }
}

private val StoreCover = listOf(demoPhoto("macarons"))
