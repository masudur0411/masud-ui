// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudStat
import ui.masud.basic.MasudStatRow
import ui.masud.basic.Text
import ui.masud.demo.tr
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

private class LinkSample(val latency: String?, val rate: String?, val rateUnit: String, val loss: String?)

private val LinkSamples = listOf(
    LinkSample("24", "8.6", "Mbps", "0.3"),
    LinkSample("108", "12.4", "Mbps", "1.2"),
    LinkSample("9", "960", "Kbps", "0.0"),
    LinkSample(null, null, "Mbps", null),
)

/** 读数：单个主要读数、一行连接状态、一行可点击的计数。[onOpen] 收到被点的名称 */
@Composable
internal fun StatDemo(modifier: Modifier = Modifier, onOpen: (String) -> Unit = {}) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val sample = LinkSamples[index % LinkSamples.size]
    val following = tr("关注", "Following", "Siguiendo")
    val followers = tr("粉丝", "Followers", "Seguidores")
    val likes = tr("获赞", "Likes", "Me gusta")

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(MasudDefaults.SectionSpacing)) {
        MasudStat(
            value = sample.latency,
            label = tr("延迟", "Latency", "Latencia"),
            unit = "ms",
            valueStyle = MasudTheme.textStyles.displayMedium,
        )
        MasudStatRow {
            MasudStat(value = sample.rate, label = tr("码率", "Bitrate", "Tasa de bits"), unit = sample.rateUnit)
            MasudStat(value = sample.loss, label = tr("丢包", "Packet loss", "Pérdida"), unit = "%")
        }
        MasudButton(onClick = { index++ }, style = MasudButtonStyle.Tonal) {
            Text(tr("重新测量", "Measure again", "Medir de nuevo"))
        }
        MasudStatRow {
            MasudStat(value = "128", label = following, onClick = { onOpen(following) })
            MasudStat(
                value = tr("1.2", "12", "12"),
                label = followers,
                unit = tr("万", "K", "mil"),
                onClick = { onOpen(followers) },
            )
            MasudStat(value = "3,406", label = likes, onClick = { onOpen(likes) })
        }
    }
}
