// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import ui.masud.basic.MasudBarButton
import ui.masud.basic.MasudBarGroup
import ui.masud.basic.MasudBarGroupDropdownItem
import ui.masud.basic.MasudBarGroupItem
import ui.masud.basic.MasudBarIconButton
import ui.masud.basic.MasudBottomToolbar
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudFloatingToolbar
import ui.masud.basic.MasudItem
import ui.masud.basic.MasudKeyboardToolbar
import ui.masud.basic.MasudSearchToolbar
import ui.masud.basic.MasudSelectionToolbar
import ui.masud.basic.MasudTextField
import ui.masud.basic.MasudToolbarScaffold
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoPhotoImage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.demoPhoto
import ui.masud.demo.common.rememberDemoPhotos
import ui.masud.demo.tr
import ui.masud.theme.MasudTheme

/** 底部工具栏与键盘工具栏 */
@Composable
fun ToolbarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    var name by rememberSaveable { mutableStateOf("") }
    var mail by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var picked by rememberSaveable { mutableIntStateOf(0) }
    var menu by rememberSaveable { mutableStateOf(false) }
    val first = remember { FocusRequester() }
    val second = remember { FocusRequester() }
    val focus = LocalFocusManager.current
    val moreItems = remember { persistentListOf(MasudItem(tr("复制")), MasudItem(tr("重命名")), MasudItem(tr("删除"))) }
    MasudToolbarScaffold(
        modifier = modifier.fillMaxSize(),
        toolbar = {
            MasudKeyboardToolbar(
                onDone = { focus.clearFocus() },
                modifier = Modifier.align(Alignment.BottomCenter),
                onPrevious = { first.requestFocus() },
                onNext = { second.requestFocus() },
            )
        },
    ) {
        DemoPanelsPage(entry) {
            panel {
                DemoSection(
                    tr("底部工具栏"),
                    padding = 0.dp,
                ) {
                    ToolbarStage("kingfisher") { edge ->
                        MasudBottomToolbar(Modifier.align(Alignment.BottomCenter), edgeColor = edge, windowInsets = WindowInsets(0)) {
                            MasudBarGroup {
                                MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("后退") }) {
                                    Glyph(DemoIcons.BACK, cs.onSurface, size = 20)
                                }
                                MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("前进") }) {
                                    Glyph(DemoIcons.CHEVRON_RIGHT, cs.onSurface, size = 20)
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            MasudBarGroup {
                                MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("分享") }) {
                                    Glyph(DemoIcons.SHARE, cs.onSurface)
                                }
                                MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("新建") }) {
                                    Glyph(DemoIcons.PLUS, cs.onSurface)
                                }
                            }
                        }
                    }
                }
            }
            panel {
                DemoSection(
                    tr("浮动工具栏"),
                    padding = 0.dp,
                ) {
                    ToolbarStage("macarons") { _ ->
                        MasudFloatingToolbar(Modifier.align(Alignment.BottomCenter), windowInsets = WindowInsets(0)) {
                            MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("分享") }) {
                                Glyph(DemoIcons.SHARE, cs.onSurface)
                            }
                            MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("置顶") }) {
                                Glyph(DemoIcons.PIN, cs.onSurface)
                            }
                            MasudBarGroupItem({}, Modifier.semantics { contentDescription = tr("新建") }) {
                                Glyph(DemoIcons.PLUS, cs.onSurface)
                            }
                            MasudBarGroupDropdownItem(
                                expanded = menu,
                                onExpandedChange = { menu = it },
                                items = moreItems,
                                onItemClick = {},
                                modifier = Modifier.semantics { contentDescription = tr("更多") },
                            ) { Glyph(DemoIcons.CHEVRON_RIGHT, cs.onSurface, size = 20) }
                        }
                    }
                }
            }
            panel {
                DemoSection(
                    tr("编辑工具栏"),
                    padding = 0.dp,
                ) {
                    ToolbarStage("ladybug") { edge ->
                        MasudSelectionToolbar(
                            title = if (picked ==
                                0
                            ) {
                                tr("选择项目", "Select", "Selección")
                            } else {
                                tr("已选择 $picked 项", "$picked selected", "Selección: $picked")
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                            edgeColor = edge,
                            windowInsets = WindowInsets(0),
                            leading = {
                                MasudBarButton(
                                    if (picked == 0) tr("全选", "All", "Todo") else tr("取消", "Cancel", "Salir"),
                                    onClick = { picked = if (picked == 0) 3 else 0 },
                                    modifier = Modifier.semantics {
                                        contentDescription =
                                            if (picked == 0) tr("全选") else tr("取消选择", "Cancel selection", "Cancelar selección")
                                    },
                                )
                            },
                            trailing = {
                                MasudBarButton(
                                    tr("删除", "Delete", "Borrar"),
                                    onClick = { picked = 0 },
                                    modifier = Modifier.semantics {
                                        contentDescription = tr("删除所选项目", "Delete selected items", "Eliminar elementos seleccionados")
                                    },
                                    enabled = picked > 0,
                                    colors = MasudButtonDefaults.barColors().copy(content = cs.error),
                                )
                            },
                        )
                    }
                }
            }
            panel {
                DemoSection(
                    tr("底部搜索工具栏"),
                    padding = 0.dp,
                ) {
                    ToolbarStage("blueberries") { edge ->
                        MasudSearchToolbar(
                            query = query,
                            onQueryChange = { query = it },
                            modifier = Modifier.align(Alignment.BottomCenter),
                            edgeColor = edge,
                            windowInsets = WindowInsets(0),
                            trailing = {
                                MasudBarIconButton({}, Modifier.semantics { contentDescription = tr("新建") }) {
                                    Glyph(DemoIcons.PLUS, cs.onSurface)
                                }
                            },
                        )
                    }
                }
            }
            panel {
                DemoSection(
                    tr("键盘工具栏"),
                    footer = keyboardToolbarFooter(),
                ) {
                    MasudTextField(name, { name = it }, Modifier.fillMaxWidth().focusRequester(first), placeholder = tr("姓名"))
                    MasudTextField(mail, { mail = it }, Modifier.fillMaxWidth().focusRequester(second), placeholder = tr("邮箱"))
                }
            }
        }
    }
}

/** 一张照片 + 浮在底部的工具栏：照片录成玻璃的背景来源，工具栏按液态玻璃画 */
@Composable
private fun ToolbarStage(photo: String, toolbar: @Composable BoxScope.(edge: Color) -> Unit) {
    val edge = MasudTheme.colorScheme.surfaceContainer
    val photos = remember(photo) { listOf(demoPhoto(photo)) }
    val loaded = rememberDemoPhotos(photos)
    MasudToolbarScaffold(
        toolbar = { toolbar(edge) },
        modifier = Modifier.fillMaxWidth().height(280.dp),
        background = edge,
    ) {
        DemoPhotoImage(photos[0], loaded, Modifier.fillMaxSize())
    }
}
