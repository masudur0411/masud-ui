// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ui.masud.demo.DemoNavigationButtons
import ui.masud.demo.R
import ui.masud.demo.common.demoItem
import ui.masud.demo.pages.vibrancy.rememberPreloadedPhotos
import ui.masud.demo.tr
import ui.masud.effect.glass.MasudGlassGroup
import ui.masud.effect.glass.masudBackdropSource
import ui.masud.effect.glass.masudGlassItem
import ui.masud.effect.glass.rememberMasudBackdrop
import ui.masud.effect.glass.rememberMasudGlassGroupState
import ui.masud.icons.MasudIconStyle
import ui.masud.icons.MasudLucideIcon
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.shape.MasudRoundedRectangle
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudGlassDefaults

internal const val GlassPresetRoute = "glass-preset"

/** 一种玻璃：名字、材质、预览背景 */
private class GlassSample(val name: String, val glass: MasudGlass, @param:DrawableRes val image: Int)

private val Samples get() = listOf(
    GlassSample(tr("标准"), MasudGlassDefaults.Regular, R.drawable.photo_blood_oranges),
    GlassSample(tr("毛玻璃"), MasudGlass(style = ui.masud.theme.MasudGlassStyle.Frosted), R.drawable.photo_blood_oranges),
    GlassSample(tr("厚实"), MasudGlassDefaults.Thick, R.drawable.photo_jellyfish),
)

private val SampleImages = listOf(R.drawable.photo_blood_oranges, R.drawable.photo_jellyfish)
private val GlassPreviewShape = MasudRoundedRectangle(MasudListDefaults.SectionCorner)

/** 玻璃样式：标准和厚实各放在一张图上，轻点会按压；深浅跟着主题 */
@Composable
internal fun GlassPresetPage(modifier: Modifier = Modifier) {
    // 在 Dispatchers.IO 降采样解码并缓存，避免主线程 painterResource 卡帧
    val photos = rememberPreloadedPhotos(SampleImages)
    MasudLazyCompactTitleScaffold(
        title = tr("玻璃样式"),
        modifier = modifier,
        navigationIcon = { DemoNavigationButtons() },
    ) {
        for (s in Samples) {
            demoItem(s.name) {
                MasudListSection(header = s.name) { GlassPreview(s.glass, photos[s.image]) }
            }
        }
    }
}

@Composable
private fun GlassPreview(glass: MasudGlass, bitmap: ImageBitmap?) {
    val backdrop = rememberMasudBackdrop(Color.Black)
    val group = rememberMasudGlassGroupState()
    val left = remember(group) { group.item() }
    val right = remember(group) { group.item(cornerRadius = 22.dp) }
    val density = LocalDensity.current.density
    Box(
        Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(GlassPreviewShape)
            .onSizeChanged { s ->
                val w = s.width.toFloat()
                val h = s.height.toFloat()
                val size = 72f * density
                val g = 20f * density
                group.place(left, Offset(w / 2f - size / 2f - g / 2f, h / 2f), Size(size, size))
                group.place(right, Offset(w / 2f + size * 0.7f + g / 2f, h / 2f), Size(size * 1.4f, size))
            },
    ) {
        Box(Modifier.fillMaxSize().masudBackdropSource(backdrop)) {
            if (bitmap != null) {
                Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        MasudGlassGroup(group, Modifier.fillMaxSize(), material = glass, backdrop = backdrop) {
            for (index in 0..1) {
                val item = if (index == 0) left else right
                val icon = if (index == 0) "play" else "eighth-notes"
                val label = if (index == 0) tr("播放") else tr("音乐")
                Box(
                    Modifier
                        .masudGlassItem(group, item)
                        .semantics { contentDescription = label }
                        .pointerInput(item) {
                            detectTapGestures(onPress = { at ->
                                val o = item.center - Offset(item.size.width / 2f, item.size.height / 2f)
                                group.press(item, o + at)
                                tryAwaitRelease()
                                group.release(item)
                            })
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    MasudLucideIcon(icon, style = MasudIconStyle.Filled, tint = Color.White, size = 28.dp)
                }
            }
        }
    }
}
