// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.DemoPanelsPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.tr
import ui.masud.effect.mask.MasudFadeEdges
import ui.masud.effect.mask.masudFadeMask
import ui.masud.effect.mask.masudProgressiveBlur
import ui.masud.effect.mask.masudScrollFadeMask
import ui.masud.effect.overscroll.MasudScrollDefaults
import ui.masud.effect.overscroll.masudContainedScroll
import ui.masud.effect.overscroll.rememberMasudOverscrollEffect
import ui.masud.list.MasudListDefaults
import ui.masud.shape.MasudCapsule
import ui.masud.theme.MasudTheme

/** 渐变遮罩：内容在容器边缘渐隐成透明。渐进模糊库里的栏已不用，只在这一页展示。 */
@Composable
fun MaskPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val extent = 24f
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    DemoPanelsPage(entry, modifier) {
        panel {
            DemoSection(
                tr("滚动区域"),
                padding = 0.dp,
            ) {
                val scroll = rememberScrollState()
                val overscroll = rememberMasudOverscrollEffect()
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .masudScrollFadeMask(scroll, extent.dp)
                        .masudContainedScroll(overscroll)
                        .verticalScroll(scroll, overscrollEffect = overscroll, flingBehavior = MasudScrollDefaults.flingBehavior())
                        .padding(horizontal = MasudListDefaults.TextRowPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Stops.forEach { Text(it, style = ts.body, color = cs.onSurface) }
                }
            }
        }
        panel {
            DemoSection(
                tr("横向滚动"),
                padding = 0.dp,
            ) {
                val list = rememberLazyListState()
                LazyRow(
                    state = list,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .masudScrollFadeMask(list, extent.dp, vertical = false),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    flingBehavior = MasudScrollDefaults.flingBehavior(),
                ) {
                    items(Tags.size) { i ->
                        Text(
                            Tags[i],
                            style = ts.body,
                            color = cs.onSecondaryContainer,
                            modifier = Modifier
                                .clip(MasudCapsule)
                                .background(cs.secondaryContainer)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
        panel {
            DemoSection(
                tr("任意容器"),
                padding = 0.dp,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .masudFadeMask(MasudFadeEdges(bottom = 72.dp))
                        .padding(horizontal = MasudListDefaults.TextRowPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(TrailTitle, style = ts.navTitle, color = cs.onSurface)
                    Text(TrailText, style = ts.body, color = cs.onSurface)
                }
            }
        }
        panel {
            DemoSection(
                tr("渐进模糊"),
                padding = 0.dp,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .masudFadeMask(MasudFadeEdges(bottom = extent.dp))
                        .masudProgressiveBlur(MasudFadeEdges(top = 56.dp, bottom = 72.dp), blur = 4.dp)
                        .padding(horizontal = MasudListDefaults.TextRowPadding, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(TrailTitle, style = ts.navTitle, color = cs.onSurface)
                    Text(TrailText + TrailMore, style = ts.body, color = cs.onSurface)
                }
            }
        }
    }
}

private val Tags get() = listOf(
    tr("全部"),
    tr("收藏"), tr("最近"), tr("照片"), tr("视频"), tr("文档"), tr("音乐"), tr("下载"), tr("共享"), tr("归档"), tr("回收站"),
)

private val Stops get() = listOf(
    tr("湘湖", "Xianghu", "Xianghu"),
    tr("滨康路", "Binkang Road", "Binkang"),
    tr("西兴", "Xixing", "Xixing"),
    tr("滨和路", "Binhe Road", "Binhe"),
    tr("江陵路", "Jiangling Road", "Jiangling"),
    tr("近江", "Jinjiang", "Jinjiang"),
    tr("婺江路", "Wujiang Road", "Wujiang"),
    tr("城站", "City Station", "Estación central"),
    tr("定安路", "Ding'an Road", "Ding'an"),
    tr("龙翔桥", "Longxiangqiao", "Longxiangqiao"),
    tr("凤起路", "Fengqi Road", "Fengqi"),
)

private val TrailTitle get() = tr("九溪到龙井", "Jiuxi to Longjing", "De Jiuxi a Longjing")

private val TrailText get() = tr(
    "从九溪公交站进山，前两公里贴着溪走，石板常年是湿的，穿防滑的鞋。过了第三座桥开始上坡，坡不陡但很长，右手边是茶园，四月能看到采茶的人。",
    "Enter from the Jiuxi bus stop. The first two kilometres follow the stream and the slabs stay wet all year, so wear shoes with grip. After the third bridge the path climbs gently past tea fields.",
    "Entra por la parada de Jiuxi. Los dos primeros kilómetros siguen el arroyo y las losas están siempre mojadas; lleva calzado con agarre. Tras el tercer puente el camino sube entre campos de té.",
)

private val TrailMore get() = tr(
    "翻过垭口就到龙井村，村口的小店下午五点关门。原路返回大约四十分钟，天黑后没有路灯。",
    " Over the pass you reach Longjing village. The shop at the entrance closes at five. The way back takes about forty minutes and has no street lights.",
    " Tras el collado se llega a la aldea de Longjing. La tienda de la entrada cierra a las cinco. La vuelta son unos cuarenta minutos y no hay farolas.",
)
