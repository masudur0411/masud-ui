// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages.blurfx

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.MasudFocusLens
import ui.masud.basic.Text
import ui.masud.basic.rememberMasudFocusLensState
import ui.masud.demo.R
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.DemoSettingsSection
import ui.masud.demo.tr
import ui.masud.effect.content.MasudBlurRevealText
import ui.masud.effect.content.MasudBlurRevealUnit
import ui.masud.effect.content.MasudProgressiveImage
import ui.masud.effect.content.createMasudBlurThumbnail
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudTheme

@Composable
internal fun BlurRevealTextSection() {
    var unit by rememberSaveable { mutableStateOf(MasudBlurRevealUnit.Character) }
    var visible by rememberSaveable { mutableStateOf(true) }
    var replaySeed by rememberSaveable { mutableIntStateOf(0) }
    var quoteIndex by rememberSaveable { mutableIntStateOf(0) }
    val quotes = remember {
        listOf(
            tr("早晨雨停之后，院子里的空气很干净。"),
            tr("下午三点开评审会，记得带上样品。"),
        )
    }

    DemoSettingsSection(title = tr("文字渐显")) {
        Toggles(
            label = tr("粒度"),
            options = listOf(
                tr("按字") to MasudBlurRevealUnit.Character,
                tr("按词") to MasudBlurRevealUnit.Word,
                tr("按行") to MasudBlurRevealUnit.Line,
            ),
            value = unit,
            onChange = {
                unit = it
                replaySeed++
            },
        )
    }
    DemoSection(
        title = null,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            MasudBlurRevealText(
                text = quotes[quoteIndex],
                visible = visible,
                trigger = replaySeed,
                unit = unit,
                style = MasudTheme.textStyles.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MasudTheme.colorScheme.onSurface,
            )
        }
        MasudButtonGroup(Modifier.fillMaxWidth()) {
            MasudButton(
                onClick = { visible = !visible },
                modifier = Modifier.weight(1f),
                style = MasudButtonStyle.Tonal,
            ) {
                Text(if (visible) tr("隐藏") else tr("显示"))
            }
            MasudButton(
                onClick = {
                    visible = true
                    replaySeed++
                },
                modifier = Modifier.weight(1f),
                style = MasudButtonStyle.Tonal,
            ) {
                Text(tr("重播"))
            }
            MasudButton(
                onClick = {
                    visible = true
                    quoteIndex = (quoteIndex + 1) % quotes.size
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(tr("换句"))
            }
        }
    }
}

@Composable
internal fun ProgressiveImageSection(photos: Map<Int, ImageBitmap>) {
    var photoIdx by rememberSaveable { mutableIntStateOf(0) }
    var loading by rememberSaveable { mutableStateOf(false) }
    val resId = BlurPhotoIds[photoIdx % BlurPhotoIds.size]
    val fullBmp = photos[resId]
    val tinyThumb = remember(fullBmp) { fullBmp?.createMasudBlurThumbnail(maxDimension = 28) }

    LaunchedEffect(loading, photoIdx) {
        if (loading) {
            delay(650L)
            loading = false
        }
    }

    DemoSection(
        title = tr("图片渐显"),
    ) {
        MasudProgressiveImage(
            image = if (loading) null else fullBmp,
            thumbnail = tinyThumb,
            skipIfCached = false,
            shape = MasudRoundedRectangle(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp),
        )
        MasudButtonGroup(Modifier.fillMaxWidth()) {
            MasudButton(
                onClick = { loading = true },
                modifier = Modifier.weight(1f),
                style = MasudButtonStyle.Tonal,
            ) {
                Text(tr("重新加载"))
            }
            MasudButton(
                onClick = {
                    photoIdx = (photoIdx + 1) % BlurPhotoIds.size
                    loading = true
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(tr("下一张"))
            }
        }
    }
}

@Composable
internal fun FocusLensSection(photos: Map<Int, ImageBitmap>) {
    val lensState = rememberMasudFocusLensState(pinned = false)
    val ts = MasudTheme.textStyles
    val bmp = photos[R.drawable.photo_blueberries]

    DemoSettingsSection(title = tr("放大镜")) {
        Toggles(
            label = tr("模式"),
            options = listOf(tr("按住弹出") to false, tr("常驻拖动") to true),
            value = lensState.pinned,
            onChange = { lensState.pinned = it },
        )
    }
    DemoSection(
        title = null,
        footer = tr("在画面上按住拖动查看放大细节。"),
        padding = 0.dp,
    ) {
        MasudFocusLens(
            state = lensState,
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(MasudRoundedRectangle(28.dp)),
        ) {
            Box(Modifier.fillMaxSize()) {
                if (bmp != null) {
                    Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.36f))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = tr("蓝莓"),
                        style = ts.subhead.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("市集上的纸盒装蓝莓"), style = ts.footnote, color = Color.White.copy(alpha = 0.85f))
                        Spacer(Modifier.weight(1f))
                        Text(tr("按住查看细节"), style = ts.footnote, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}
