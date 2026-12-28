// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.demoPhoto
import ui.masud.demo.common.demoPreviewHeight
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.tr
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudBackButton
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.navigation.MasudNavDisplay
import ui.masud.shape.MasudRoundedRectangle

/** 内层的页面用类型表示，参数就是属性 */
private sealed interface AlbumScreen {
    data object Albums : AlbumScreen

    data class Album(val index: Int) : AlbumScreen

    data class Photo(val id: String) : AlbumScreen
}

internal const val NestedStackRoute = "push-nested"

internal val NestedStackTitle: String get() = tr("相册", "Albums", "Álbumes")

/** 侧推页打开的一页，里面自带一组页面：返回先退里面的，退到相册列表再返回才离开 */
@Composable
internal fun NestedStackPage(modifier: Modifier = Modifier) {
    val stack = rememberSaveable(
        saver = listSaver(
            save = { list -> list.map(::encode) },
            restore = { saved -> saved.map(::decode).toMutableStateList() },
        ),
    ) { mutableStateListOf<AlbumScreen>(AlbumScreen.Albums) }

    MasudNavDisplay(stack, onBack = { stack.removeAt(stack.lastIndex) }, modifier = modifier) { screen ->
        when (screen) {
            AlbumScreen.Albums -> ScreenFrame(NestedStackTitle) {
                demoItem {
                    MasudListSection(
                        footer = tr(
                            "往右滑，先退回相册列表，再滑一次离开相册。",
                            "Swipe right to return to the album list. Swipe again to leave Albums.",
                            "Desliza a la derecha para volver a la lista. Desliza otra vez para salir de Álbumes.",
                        ),
                    ) {
                        AlbumPhotos.indices.forEach { index ->
                            PushRow(albumTitle(index), DemoIcons.IMAGE, Tone.Primary, value = "${AlbumPhotos[index].size}") {
                                stack += AlbumScreen.Album(index)
                            }
                        }
                    }
                }
            }

            is AlbumScreen.Album -> ScreenFrame(albumTitle(screen.index)) {
                demoItem {
                    MasudListSection {
                        AlbumPhotos[screen.index].forEach { id ->
                            PushRow(demoPhoto(id).title, DemoIcons.IMAGE, Tone.Neutral) { stack += AlbumScreen.Photo(id) }
                        }
                    }
                }
            }

            is AlbumScreen.Photo -> PhotoScreen(screen.id)
        }
    }
}

@Composable
private fun PhotoScreen(id: String) {
    val photo = demoPhoto(id)
    val photos = rememberDemoPhotos(remember(photo) { listOf(photo) })
    ScreenFrame(photo.title) {
        demoItem {
            DemoPhotoImage(photo, photos, Modifier.fillMaxWidth().demoPreviewHeight(1.2f, 420.dp).clip(PhotoShape))
        }
    }
}

@Composable
private fun ScreenFrame(title: String, content: LazyListScope.() -> Unit) {
    MasudLazyCompactTitleScaffold(title = title, navigationIcon = { MasudBackButton() }, content = content)
}

private val PhotoShape = MasudRoundedRectangle(MasudListDefaults.SectionCorner)

private val AlbumPhotos = listOf(
    listOf("kingfisher", "lorikeet", "jellyfish", "ladybug", "bumblebee"),
    listOf("blood_oranges", "blueberries", "strawberries", "lemons", "macarons"),
)

private fun albumTitle(index: Int): String = if (index == 0) tr("动物", "Animals", "Animales") else tr("食物", "Food", "Comida")

private fun encode(screen: AlbumScreen): String = when (screen) {
    AlbumScreen.Albums -> ""
    is AlbumScreen.Album -> "album/${screen.index}"
    is AlbumScreen.Photo -> "photo/${screen.id}"
}

private fun decode(saved: String): AlbumScreen = when {
    saved.startsWith("album/") -> AlbumScreen.Album(saved.removePrefix("album/").toInt())
    saved.startsWith("photo/") -> AlbumScreen.Photo(saved.removePrefix("photo/"))
    else -> AlbumScreen.Albums
}
