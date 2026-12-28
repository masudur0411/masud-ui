// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Issue
import org.junit.Test

class MasudShadowDetectorTest {
    private fun check(vararg files: TestFile, issues: Array<Issue>): TestLintResult = lint()
        .files(*MasudStubs.all, *MasudStubs.surfaces, *MasudStubs.shadows, *files)
        .issues(*issues)
        .testModes(TestMode.DEFAULT)
        .allowMissingSdk()
        .run()

    @Test
    fun unauthorizedShadow_flagsNonAllowlistedLibraryAndAppComponents() {
        check(
            kotlin(
                "src/ui/masud/navigation/MasudNavigationRail.kt",
                """
                package ui.masud.navigation

                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope
                import ui.masud.effect.shadow.drawMasudShadow
                import ui.masud.theme.MasudTheme

                fun DrawScope.drawRailIndicator(rect: Any) {
                    val s = MasudTheme.shadows.contact.resolve(this, false)
                    drawMasudShadow(rect, 12f, s, Color(0xFF000000))
                }
                """,
            ).indented(),
            kotlin(
                "src/ui/masud/basic/MasudSegmentedControl.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope
                import ui.masud.effect.shadow.drawMasudShadow
                import ui.masud.theme.MasudTheme

                fun DrawScope.drawSegmentThumb(rect: Any) {
                    val s = MasudTheme.shadows.contact.resolve(this, false)
                    drawMasudShadow(rect, 12f, s, Color(0xFF000000))
                }
                """,
            ).indented(),
            kotlin(
                "src/app/FeatureScreen.kt",
                """
                package app

                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.draw.shadow
                import ui.masud.list.MasudListCard

                @Composable
                fun FeatureScreen() {
                    MasudListCard(modifier = Modifier.shadow(6f)) {}
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.UNAUTHORIZED_SHADOW),
        ).expectWarningCount(3).expectContains("MasudUnauthorizedShadow")
    }

    @Test
    fun unauthorizedShadow_allowsWhitelistedFloatingAndThumbFiles() {
        check(
            kotlin(
                "src/ui/masud/basic/MasudTabBar.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope
                import ui.masud.effect.shadow.drawMasudShadow
                import ui.masud.theme.MasudTheme

                fun DrawScope.drawOuterPlate(rect: Any) {
                    drawMasudShadow(rect, 32f, MasudTheme.shadows.raised.resolve(this, false), Color(0xFF000000))
                }
                """,
            ).indented(),
            kotlin(
                "src/ui/masud/basic/parts/MasudThumb.kt",
                """
                package ui.masud.basic.parts

                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope
                import ui.masud.effect.shadow.drawMasudShadow
                import ui.masud.theme.MasudTheme

                fun DrawScope.drawKnob(rect: Any) {
                    drawMasudShadow(rect, 12f, MasudTheme.shadows.contact.resolve(this, false), Color(0xFF000000))
                }
                """,
            ).indented(),
            kotlin(
                "src/ui/masud/basic/ButtonGroupState.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.graphics.drawscope.DrawScope
                import ui.masud.effect.metaball.MasudMetaballShadow
                import ui.masud.effect.metaball.drawMasudMetaball

                fun DrawScope.drawMorphingGroup(r: Any, f: Any, c: Any) {
                    drawMasudMetaball(r, f, c)
                    drawMasudMetaball(r, f, c, shadow = MasudMetaballShadow.None)
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.UNAUTHORIZED_SHADOW, MasudShadowDetector.HARDCODED_SHADOW),
        ).expectClean()
    }

    @Test
    fun hardcodedShadow_flagsInlineConstructorsRoundRectShadowAndShadowElevation() {
        check(
            kotlin(
                "src/ui/masud/basic/MasudReactionBar.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope
                import androidx.compose.ui.graphics.graphicsLayer
                import ui.masud.effect.metaball.MasudMetaballShadow
                import ui.masud.effect.shadow.drawMasudShadow
                import ui.masud.effect.shadow.drawRoundRectShadow
                import ui.masud.theme.MasudShadowLevel

                fun DrawScope.customShadow(rect: Any) {
                    val s = MasudMetaballShadow(4f, 11f, 0.24f, 1.5f, 3.5f, 0.14f, 1f)
                    val level = MasudShadowLevel(4f, 12f, 2f, 0.08f, 0.16f, 1f, 3f, 0.02f, 0.04f)
                    drawMasudShadow(rect, 20f, s, Color(0xFF000000))
                    drawRoundRectShadow(rect, 14f, 2f, 0f, Color(0x1A000000))
                    val m1 = Modifier.graphicsLayer { shadowElevation = 24f }
                    val m2 = Modifier.graphicsLayer(shadowElevation = 12f)
                    val clean = Modifier.graphicsLayer { shadowElevation = 0f }
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.HARDCODED_SHADOW),
        ).expectWarningCount(5).expectContains("MasudHardcodedShadow")
    }

    @Test
    fun hardcodedShadow_allowsThemeTokenDefinitionsAndShadowInternals() {
        check(
            kotlin(
                "src/ui/masud/theme/MasudShadows.kt",
                """
                package ui.masud.theme

                import ui.masud.effect.metaball.MasudMetaballShadow

                val DefaultContact = MasudShadowLevel(2f, 6f, 1f, 0.05f, 0.08f, 1f, 2.5f, 0.03f, 0.045f)
                fun toMetaball(): MasudMetaballShadow = MasudMetaballShadow(2f, 6f, 0.05f, 1f, 2.5f, 0.03f, 1f)
                """,
            ).indented(),
            kotlin(
                "src/ui/masud/effect/shadow/MasudShadow.kt",
                """
                package ui.masud.effect.shadow

                import androidx.compose.ui.graphics.Color
                import androidx.compose.ui.graphics.drawscope.DrawScope

                fun DrawScope.internalPass(rect: Any) {
                    drawRoundRectShadow(rect, 12f, 4f, 2f, Color(0xFF000000))
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.HARDCODED_SHADOW, MasudShadowDetector.UNAUTHORIZED_SHADOW),
        ).expectClean()
    }

    @Test
    fun unauthorizedBorder_flagsLibraryComponentsAndAppCardBarModifiers() {
        check(
            kotlin(
                "src/ui/masud/basic/MasudComposerBarDefaults.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import ui.masud.shape.masudBorder

                fun solidPlatter(shape: Any): Modifier = Modifier.masudBorder(0.5f, Color(0x33000000), shape)
                """,
            ).indented(),
            kotlin(
                "src/app/SettingsScreen.kt",
                """
                package app

                import androidx.compose.foundation.border
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import ui.masud.basic.MasudSegmentedControl
                import ui.masud.list.MasudListCard
                import ui.masud.navigation.MasudNavigationRail
                import ui.masud.shape.masudBorder

                @Composable
                fun SettingsScreen(shape: Any) {
                    val hairline = Modifier.masudBorder(0.5f, Color(0x22000000), shape)
                    MasudListCard(modifier = hairline) {}
                    MasudSegmentedControl(0, {}, listOf("A", "B"), modifier = Modifier.border(1f, Color(0x22000000)))
                    MasudNavigationRail(0, {}, emptyList(), modifier = Modifier.masudBorder(1f, Color(0x22000000), shape))
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.UNAUTHORIZED_BORDER),
        ).expectWarningCount(4).expectContains("MasudUnauthorizedBorder")
    }

    @Test
    fun unauthorizedBorder_allowsOutlinedButtonsColorSwatchesAndCustomAppShapes() {
        check(
            kotlin(
                "src/ui/masud/basic/MasudBarButtons.kt",
                """
                package ui.masud.basic

                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import ui.masud.shape.masudBorder

                fun outlinedButton(shape: Any): Modifier = Modifier.masudBorder(1f, Color(0x44000000), shape)
                """,
            ).indented(),
            kotlin(
                "src/app/ShapePreview.kt",
                """
                package app

                import androidx.compose.foundation.layout.Box
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier
                import androidx.compose.ui.graphics.Color
                import ui.masud.shape.masudBorder

                @Composable
                fun ShapePreview(shape: Any) {
                    Box(Modifier.masudBorder(1.5f, Color(0xFF2B8A6E), shape)) {}
                }
                """,
            ).indented(),
            issues = arrayOf(MasudShadowDetector.UNAUTHORIZED_BORDER),
        ).expectClean()
    }
}
