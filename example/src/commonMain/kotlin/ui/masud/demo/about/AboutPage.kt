// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.about

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ui.masud.basic.MasudAvatarButton
import ui.masud.basic.MasudBrowserSheet
import ui.masud.basic.MasudToastHost
import ui.masud.basic.ProvideMasudBrowserUriHandler
import ui.masud.basic.Text
import ui.masud.basic.masudSheetBackdrop
import ui.masud.basic.rememberMasudBrowserState
import ui.masud.basic.rememberMasudToastState
import ui.masud.demo.DemoLanguage
import ui.masud.demo.DemoLocale
import ui.masud.demo.DemoNavigationButtons
import ui.masud.demo.catalog.catalogTarget
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.IconColors
import ui.masud.demo.common.Tag
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.tile
import ui.masud.demo.copyFeedback
import ui.masud.demo.rememberDemoActions
import ui.masud.demo.tr
import ui.masud.list.MasudListDefaults
import ui.masud.list.MasudListDisclosure
import ui.masud.list.MasudListLeadingStyle
import ui.masud.list.MasudListRow
import ui.masud.list.MasudListSection
import ui.masud.navigation.MasudLazyCompactTitleScaffold
import ui.masud.shape.MasudCapsule
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme
import ui.masud.theme.emphasized
import ui.masud.utils.rememberMasudHaptics

private const val GitHub = "https://github.com/masudur0411"
private const val Telegram = "https://t.me/masudcompose"
private const val Bilibili = "https://space.bilibili.com/626797481"
private const val Afdian = "https://afdian.com/a/masud"

/** 文档站只有中文和英文 */
private fun docsUrl() = if (DemoLanguage.locale == DemoLocale.Chinese) "https://mosky.cc/masud/" else "https://mosky.cc/en/masud/"

/** 长按团子多久进入彩蛋 */
private const val ChargeMillis = 800

/** 关于页：作者、交流群、鸣谢；长按团子进入彩蛋 [RibbonEggOverlay]。 */
@Composable
internal fun AboutPage(modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    val ts = MasudTheme.textStyles
    val actions = rememberDemoActions()
    val browser = rememberMasudBrowserState()
    val credits = remember { CreditsState() }
    val toast = rememberMasudToastState()
    val haptics = rememberMasudHaptics()
    val scope = rememberCoroutineScope()
    val version = actions.version

    val poke = remember { Animatable(0f) }
    val charge = remember { Animatable(0f) }
    var taps by remember { mutableIntStateOf(0) }
    var egg by remember { mutableStateOf<RibbonEggState?>(null) }
    // 不写进 State：侧推转场和滚动期间每帧坐标在变，只在长按触发彩蛋时换算一次
    val coords = remember { arrayOfNulls<LayoutCoordinates>(2) }

    fun startEgg() {
        val box = coords[0] ?: return
        val mark = coords[1] ?: return
        if (!box.isAttached || !mark.isAttached) return
        val center = box.localPositionOf(mark, Offset(mark.size.width / 2f, mark.size.height / 2f))
        egg = RibbonEggState(center)
    }

    ProvideMasudBrowserUriHandler(browser) {
        val uriHandler = LocalUriHandler.current
        val open: (String) -> Unit = { url ->
            runCatching { uriHandler.openUri(url) }.onFailure {
                // 没有能打开链接的应用：复制下来，让用户自己粘贴
                toast.show(actions.copyFeedback(url, tr("已复制链接")), subtitle = url)
            }
        }
        Box(modifier.fillMaxSize()) {
            Box(
                Modifier
                    .masudSheetBackdrop(browser.sheetState)
                    .fillMaxSize()
                    .background(MasudDefaults.groupedBackground())
                    .onPlaced { coords[0] = it },
            ) {
                var more by rememberSaveable { mutableStateOf(false) }
                MasudLazyCompactTitleScaffold(
                    title = tr("关于"),
                    modifier = Modifier.ribbonEggEffect(egg),
                    navigationIcon = { DemoNavigationButtons() },
                ) {
                    demoItem {
                        Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .size(136.dp)
                                    .onPlaced { coords[1] = it }
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown()
                                            val job = scope.launch {
                                                coroutineScope {
                                                    val ticker = launch {
                                                        var step = 0
                                                        snapshotFlow { (charge.value * 8).toInt() }.collect {
                                                            if (it > step) {
                                                                step = it
                                                                haptics.tick()
                                                            }
                                                        }
                                                    }
                                                    charge.animateTo(1f, tween(ChargeMillis, easing = LinearEasing))
                                                    ticker.cancel()
                                                }
                                                haptics.confirm()
                                                startEgg()
                                                scope.launch { charge.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 240f)) }
                                            }
                                            val up = waitForUpOrCancellation()
                                            if (job.isActive) {
                                                job.cancel()
                                                val tap = up != null && charge.value < 0.3f
                                                scope.launch { charge.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 420f)) }
                                                if (tap) {
                                                    haptics.tick()
                                                    scope.launch {
                                                        poke.animateTo(1f, tween(70))
                                                        poke.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = 480f))
                                                    }
                                                    if (++taps == 5) toast.show(tr("试试长按团子"), subtitle = tr("按住别松手"))
                                                }
                                            }
                                        }
                                    },
                            ) {
                                DangoMark(
                                    Modifier.fillMaxSize(),
                                    poke = { poke.value },
                                    swell = { charge.value },
                                    tremble = { charge.value.let { c -> 2.5f * c * sin(c * 70f) } },
                                )
                            }
                            Text("Masud", style = ts.largeTitle, modifier = Modifier.padding(top = 4.dp))
                            Text(tr("麻薯"), style = ts.titleMedium.emphasized(), color = Dango.Top)
                            Text(
                                tr("Jetpack Compose 组件库"),
                                style = ts.subhead.copy(textAlign = TextAlign.Center),
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Tag("v$version", cs.surfaceContainerHigh, cs.onSurfaceVariant, Modifier.padding(top = 12.dp))
                        }
                    }
                    demoItem {
                        MasudListSection(
                            header = tr("开发者"),
                            footer = tr("Masud 由我一个人在业余时间开发维护，免费开源。"),
                        ) {
                            MasudListRow(
                                tr("稽品飞车"),
                                subtitle = tr("Masud 作者（masudur0411）"),
                                leadingStyle = MasudListLeadingStyle.Tile,
                                leading = {
                                    MasudAvatarButton(onClick = { open(GitHub) }, size = 48.dp) {
                                        Image(
                                            actions.avatar(),
                                            contentDescription = tr("稽品飞车的头像"),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.matchParentSize(),
                                        )
                                    }
                                },
                            )
                            LinkRow("GitHub", "masudur0411", DemoIcons.GITHUB, IconColors(Color(0xFF24292F), Color.White)) {
                                open(GitHub)
                            }
                            LinkRow(tr("哔哩哔哩"), "UID 626797481", DemoIcons.BILIBILI, IconColors(Color(0xFFFB7299), Color.White)) {
                                open(Bilibili)
                            }
                            LinkRow(tr("爱发电"), "masud", DemoIcons.HEART, IconColors(Color(0xFF946CE6), Color.White)) {
                                open(Afdian)
                            }
                        }
                    }
                    demoItem {
                        MasudListSection(header = tr("文档与社区")) {
                            LinkRow(tr("文档站"), "mosky.cc", DemoIcons.NOTE, Tone.Primary.tile()) { open(docsUrl()) }
                            LinkRow("Telegram", "Masud Community", DemoIcons.SEND, IconColors(Color(0xFF2AABEE), Color.White)) {
                                open(Telegram)
                            }
                        }
                    }
                    // 群号由爱发电在赞助后私信发出，这里只写步骤
                    demoItem {
                        MasudListSection(header = tr("加入交流群"), footer = tr("交流群只对赞助者开放，申请入群时会核对订单号。")) {
                            StepRow(1, tr("在爱发电赞助任意一档"), onClick = { open(Afdian) })
                            StepRow(2, tr("赞助成功后，私信里会收到群号"))
                            StepRow(3, tr("申请入群时填写爱发电订单号"), subtitle = tr("在爱发电「我的订单」里可以看到"))
                        }
                    }
                    demoItem {
                        DemoSection(tr("鸣谢"), container = false, cards = true) {
                            CreditsPlayground(credits, onOpen = open)
                        }
                    }
                    demoItem {
                        MasudListSection {
                            MasudListDisclosure(
                                tr("其他开源项目"),
                                expanded = more,
                                onExpandedChange = { more = it },
                                leadingStyle = MasudListLeadingStyle.Tile,
                                leading = {
                                    AppIcon(
                                        DemoIcons.GIFT,
                                        Tone.Neutral.tile(),
                                        MasudListDefaults.LeadingSize,
                                        corner = MasudListDefaults.LeadingCorner,
                                    )
                                },
                            ) {
                                val openKolor = { open("https://github.com/jordond/MaterialKolor") }
                                val openLucide = { open("https://github.com/lucide-icons/lucide") }
                                val openMiuix = { open("https://github.com/compose-miuix-ui/miuix") }
                                MasudListRow(
                                    "MaterialKolor",
                                    modifier = Modifier.catalogTarget(onActivate = openKolor),
                                    subtitle = tr("Material 3 动态取色"),
                                    chevron = true,
                                    onClick = openKolor,
                                )
                                MasudListRow(
                                    "Lucide",
                                    modifier = Modifier.catalogTarget(onActivate = openLucide),
                                    subtitle = tr("内置矢量图标"),
                                    chevron = true,
                                    onClick = openLucide,
                                )
                                MasudListRow(
                                    "miuix",
                                    modifier = Modifier.catalogTarget(onActivate = openMiuix),
                                    subtitle = tr("工程规范参考"),
                                    chevron = true,
                                    onClick = openMiuix,
                                )
                            }
                        }
                    }
                    demoItem {
                        Text(
                            tr("由稽品飞车开发，按 Apache-2.0 许可开源"),
                            style = ts.footnote.copy(textAlign = TextAlign.Center),
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                egg?.let { state -> RibbonEggOverlay(state, onClose = { egg = null }) }
            }
            MasudToastHost(toast)
            MasudBrowserSheet(browser)
        }
    }
}

@Composable
private fun LinkRow(
    title: String,
    value: String?,
    icon: ui.masud.demo.common.DemoIcon,
    colors: IconColors,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    MasudListRow(
        title,
        modifier = Modifier.catalogTarget(onActivate = onClick),
        onClick = onClick,
        value = value,
        subtitle = subtitle,
        chevron = true,
        leadingStyle = MasudListLeadingStyle.Tile,
        leading = { AppIcon(icon, colors, MasudListDefaults.LeadingSize, corner = MasudListDefaults.LeadingCorner) },
    )
}

@Composable
private fun StepRow(n: Int, title: String, subtitle: String? = null, onClick: (() -> Unit)? = null) {
    val cs = MasudTheme.colorScheme
    MasudListRow(
        title,
        modifier = if (onClick != null) Modifier.catalogTarget(onActivate = onClick) else Modifier,
        subtitle = subtitle,
        onClick = onClick,
        chevron = onClick != null,
        leadingStyle = MasudListLeadingStyle.Tile,
        leading = {
            Box(
                Modifier.size(MasudListDefaults.LeadingSize).background(cs.secondaryContainer, MasudCapsule),
                contentAlignment = Alignment.Center,
            ) { Text("$n", style = MasudTheme.textStyles.titleSmall.emphasized(), color = cs.onSecondaryContainer) }
        },
    )
}
