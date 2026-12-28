// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
import ui.masud.basic.MasudAvatar
import ui.masud.basic.MasudAvatarGroup
import ui.masud.basic.MasudBadgedBox
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudButtonDefaults
import ui.masud.basic.MasudButtonGroup
import ui.masud.basic.MasudButtonStyle
import ui.masud.basic.Text
import ui.masud.demo.catalog.CatalogEntry
import ui.masud.demo.common.AppIcon
import ui.masud.demo.common.CatalogIconShape
import ui.masud.demo.common.DemoIcon
import ui.masud.demo.common.DemoIcons
import ui.masud.demo.common.DemoPage
import ui.masud.demo.common.DemoSection
import ui.masud.demo.common.Glyph
import ui.masud.demo.common.Tone
import ui.masud.demo.common.demoItem
import ui.masud.demo.common.tile
import ui.masud.demo.tr
import ui.masud.theme.MasudDefaults
import ui.masud.theme.MasudTheme

/** 头像、互相压住一截的头像组，以及挂在图标右上角的数字或红点 */
@Composable
fun AvatarPage(entry: CatalogEntry, modifier: Modifier = Modifier) {
    val cs = MasudTheme.colorScheme
    var people by rememberSaveable { mutableIntStateOf(6) }
    val visiblePeople = remember(people) { People.take(people).toImmutableList() }
    DemoPage(entry, modifier) {
        demoItem {
            DemoSection(tr("头像"), container = false) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    MasudAvatar(tr("王"))
                    MasudAvatar("LM", size = 48.dp)
                    MasudAvatar(size = 40.dp) {
                        Box(Modifier.fillMaxSize().background(cs.primaryContainer)) {
                            Glyph(DemoIcons.USER, cs.onPrimaryContainer, Modifier.align(Alignment.Center))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    MasudAvatarGroup(visiblePeople, borderColor = MasudDefaults.groupedBackground())
                }
                MasudButtonGroup {
                    MasudButton({ people = (people + 1).coerceAtMost(People.size) }, style = MasudButtonStyle.Glass) { Text(tr("加一人")) }
                    MasudButton({ people = (people - 1).coerceAtLeast(1) }, style = MasudButtonStyle.Glass) { Text(tr("减一人")) }
                }
            }
        }
        demoItem {
            var count by rememberSaveable { mutableIntStateOf(3) }
            var dot by rememberSaveable { mutableStateOf(true) }
            DemoSection(tr("徽标"), container = false) {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BadgedAppIcon(tr("通知"), DemoIcons.BELL, Tone.Tertiary, if (count > 0) count.toString() else null)
                    BadgedAppIcon(tr("收藏"), DemoIcons.HEART, Tone.Primary, if (dot) "" else null)
                    BadgedAppIcon(tr("通讯录"), DemoIcons.USER, Tone.Secondary, if (count > 0) (count * 37).toString() else null)
                }
                MasudButtonGroup {
                    MasudButton({ count++ }, style = MasudButtonStyle.Glass) { Text("+1") }
                    MasudButton({ count = (count - 1).coerceAtLeast(0) }, style = MasudButtonStyle.Glass) { Text("−1") }
                    MasudButton({
                        dot = !dot
                    }, style = MasudButtonStyle.Glass, behavior = MasudButtonDefaults.behavior(fuseGroup = "dot")) { Text(tr("红点")) }
                    MasudButton({ count = 0 }, style = MasudButtonStyle.Text) { Text(tr("清除")) }
                }
            }
        }
    }
}

/** 带角标的主屏幕 App 图标 */
@Composable
private fun BadgedAppIcon(name: String, icon: DemoIcon, tone: Tone, badge: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MasudBadgedBox(badge) { AppIcon(icon, tone.tile(), 56.dp, shape = CatalogIconShape) }
        Text(name, style = MasudTheme.textStyles.footnote, color = MasudTheme.colorScheme.onSurfaceVariant)
    }
}

private val People get() = listOf(tr("王"), tr("李"), tr("张"), tr("刘"), tr("陈"), tr("杨"), tr("赵"), tr("黄"), tr("周", "Z", "Z"), tr("吴"))
