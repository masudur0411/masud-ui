// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.material3

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ui.masud.anim.masudReduceMotion
import ui.masud.basic.MasudButton
import ui.masud.basic.MasudSlider
import ui.masud.basic.MasudSwitch
import ui.masud.list.MasudListRow
import ui.masud.theme.LocalContentColor as MasudContentColor
import ui.masud.theme.LocalTextStyle as MasudTextStyle
import ui.masud.theme.MasudShadows
import ui.masud.theme.MasudTheme

// 宿主继续绘制文字，只替换这一行的开关。
@Composable
private fun SyncSetting(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row {
        Text("同步")
        MasudMaterialTheme {
            MasudSwitch(checked, onCheckedChange, Modifier.testTag("sync"))
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MaterialHostTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun standaloneConversionKeepsLocalOverridesAndAllowsExplicitBrightness() {
        val scheme = lightColorScheme(
            surface = Color.Black,
            onSurface = Color.White,
            secondary = Color.Magenta,
            scrim = Color(0x88001122),
        )
        val colors = scheme.toMasudColorScheme()
        assertTrue(colors.isDark)
        assertEquals(scheme.secondary, colors.secondary)
        assertEquals(scheme.scrim, colors.shadow)
        assertEquals(colors.copy(isDark = false), scheme.toMasudColorScheme(dark = false))
    }

    @Test
    fun scopedThemeTracksHostWithoutReplacingItsLocals() {
        val dark = mutableStateOf(false)
        val style = TextStyle(fontSize = 19.sp)
        rule.setContent {
            val colors = if (dark.value) darkColorScheme(primary = Color.Yellow) else lightColorScheme(primary = Color.Blue)
            MaterialTheme(colorScheme = colors) {
                assertEquals(colors.toMasudColorScheme(), materialMasudColorScheme())
                assertEquals(colors.toMasudColorScheme(dark = false), materialMasudColorScheme(dark = false))
                // 宿主的自定义工厂在配色变化时仍是同一实例。
                val platform = LocalOverscrollFactory.current
                val overscroll = remember { object : OverscrollFactory by requireNotNull(platform) {} }
                CompositionLocalProvider(
                    LocalContentColor provides Color.Magenta,
                    LocalTextStyle provides style,
                    LocalOverscrollFactory provides overscroll,
                ) {
                    val outside = MasudTheme.colorScheme
                    val indication = LocalIndication.current
                    MasudMaterialTheme {
                        assertEquals(dark.value, MasudTheme.colorScheme.isDark)
                        assertEquals(colors.primary, MasudTheme.colorScheme.primary)
                        assertSame(MaterialTheme.shapes.medium, MasudTheme.shapes.medium)
                        assertEquals(MaterialTheme.typography.labelLarge, MasudTheme.textStyles.labelLarge)
                        assertNull(MasudTheme.materials.controlGlass)
                        assertNull(MasudTheme.materials.scrollEdge)
                        assertSame(MasudShadows.None, MasudTheme.shadows)
                        assertTrue(masudReduceMotion())
                        assertSame(indication, LocalIndication.current)
                        assertSame(overscroll, LocalOverscrollFactory.current)
                        assertEquals(Color.Magenta, MasudContentColor.current)
                        assertEquals(style, MasudTextStyle.current)
                        MasudButton(onClick = {}) {
                            assertEquals(LocalContentColor.current, MasudContentColor.current)
                            assertEquals(LocalTextStyle.current, MasudTextStyle.current)
                            Text("保存")
                        }
                    }
                    assertSame(outside, MasudTheme.colorScheme)
                    assertEquals(Color.Magenta, LocalContentColor.current)
                    assertSame(indication, LocalIndication.current)
                }
            }
        }
        rule.runOnIdle { dark.value = true }
        rule.waitForIdle()
    }

    @Test
    fun mixedControlsHaveOneActionEach() {
        val checked = mutableStateOf(false)
        var clicks = 0
        var finished = 0
        var volume = 0f
        rule.setContent {
            MaterialTheme {
                Column {
                    SyncSetting(checked.value) { checked.value = it }
                    MasudMaterialTheme {
                        MasudListRow("账户", onClick = { clicks++ })
                        MasudButton(onClick = { clicks++ }, enabled = false) { Text("保存") }
                        MasudSlider(
                            value = volume,
                            onValueChange = { volume = it },
                            modifier = Modifier.testTag("volume"),
                            valueRange = 0f..10f,
                            steps = 3,
                            onValueChangeFinished = { finished++ },
                        )
                    }
                }
            }
        }
        rule.onNodeWithTag("sync").performClick().assertIsOn()
        rule.onNodeWithText("账户").performClick()
        rule.onNodeWithText("保存").assertIsNotEnabled()
        rule.onNodeWithTag("volume").performSemanticsAction(SemanticsActions.SetProgress) { it(4.7f) }
        rule.runOnIdle {
            assertEquals(1, clicks)
            assertEquals(5f, volume, 0.001f)
            assertEquals(1, finished)
        }
    }
}
