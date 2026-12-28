// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.detector.api.Issue
import org.junit.Test

class MasudSurfaceDetectorTest {
    private fun check(source: String, issue: Issue): TestLintResult = lint()
        .files(*MasudStubs.all, *MasudStubs.surfaces, kotlin(source).indented())
        .issues(issue)
        .allowMissingSdk()
        .run()

    @Test
    fun circularCorner_flagsShapeFactoryConstructorAndDrawing() {
        check(
            """
            package app
            import androidx.compose.foundation.shape.RoundedCornerShape
            import androidx.compose.ui.graphics.drawscope.DrawScope

            fun DrawScope.panel() {
                val pill = RoundedCornerShape(50)
                val card = RoundedCornerShape(12f)
                drawRoundRect(16f)
            }
            """,
            MasudSurfaceDetector.CIRCULAR_CORNER,
        ).expectWarningCount(3).expectContains("MasudCircularCorner")
    }

    @Test
    fun circularCorner_ignoresCirclesContinuousCornersAndUnrelatedFunctions() {
        check(
            """
            package app
            import androidx.compose.foundation.shape.CircleShape
            import ui.masud.shape.MasudRoundedRectangle

            fun drawRoundRect() {}
            fun RoundedCornerShape() {}
            fun panel() {
                val avatar = CircleShape
                val card = MasudRoundedRectangle(12f)
                drawRoundRect()
                RoundedCornerShape()
            }
            """,
            MasudSurfaceDetector.CIRCULAR_CORNER,
        ).expectClean()
    }

    @Test
    fun circularCorner_skipsSharedSamplesAndIconDrawing() {
        check(
            """
            package app
            import androidx.compose.foundation.shape.RoundedCornerShape
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.graphics.drawscope.DrawScope
            import ui.masud.theme.MasudIcon

            private val sample = RoundedCornerShape(36f)

            @Composable
            fun DrawScope.folder() {
                MasudIcon("folder") { drawRoundRect(2f) }
            }
            """,
            MasudSurfaceDetector.CIRCULAR_CORNER,
        ).expectClean()
    }

    @Test
    fun circularCorner_allowsShadowImplementation() {
        check(
            """
            package ui.masud.effect.shadow
            import androidx.compose.foundation.shape.RoundedCornerShape
            import androidx.compose.ui.graphics.drawscope.DrawScope

            fun DrawScope.shadow() {
                val mask = RoundedCornerShape(12f)
                drawRoundRect(12f)
            }
            """,
            MasudSurfaceDetector.CIRCULAR_CORNER,
        ).expectClean()
    }

    @Test
    fun defaultClickable_checksEachChainSeparately() {
        check(
            """
            package app
            import androidx.compose.foundation.clickable
            import androidx.compose.ui.Modifier
            import ui.masud.effect.glow.masudPressGlow

            fun controls(state: Any, shape: Any) {
                Modifier.masudPressGlow(state, shape)
                Modifier.clickable { Modifier.masudPressGlow(state, shape) }
                Modifier.clickable(onClick = {})
            }
            """,
            MasudSurfaceDetector.DEFAULT_CLICKABLE,
        ).expectWarningCount(2).expectContains("MasudDefaultClickable")
    }

    @Test
    fun defaultClickable_acceptsExplicitIndicationAndPressFeedbackOnEitherSide() {
        check(
            """
            package app
            import androidx.compose.foundation.clickable
            import androidx.compose.foundation.indication
            import androidx.compose.foundation.layout.padding
            import androidx.compose.ui.Modifier
            import ui.masud.effect.glow.masudPressGlow
            import ui.masud.effect.glow.masudPressIndication

            fun controls(state: Any, shape: Any) {
                Modifier.clickable(interactionSource = null, indication = null) {}
                Modifier.clickable(state, masudPressIndication()) {}
                Modifier.clickable(state, null) {}
                Modifier.masudPressGlow(state, shape).padding(8).clickable {}
                Modifier.clickable {}.masudPressGlow(state, shape)
                Modifier.indication(state, masudPressIndication()).clickable {}
            }
            """,
            MasudSurfaceDetector.DEFAULT_CLICKABLE,
        ).expectClean()
    }

    @Test
    fun defaultClickable_skipsDisabledAndUnrelatedClicks() {
        check(
            """
            package app
            import androidx.compose.foundation.clickable
            import androidx.compose.ui.Modifier

            class Link { fun clickable(block: () -> Unit) {} }
            fun controls() {
                Link().clickable {}
                Modifier.clickable(enabled = false) {}
            }
            """,
            MasudSurfaceDetector.DEFAULT_CLICKABLE,
        ).expectClean()
    }

    @Test
    fun surfaceChecks_handleValueClassMangledBytecodeNames() {
        val mangledStubs = arrayOf(
            kotlin(
                """
                package androidx.compose.foundation
                import androidx.compose.ui.Modifier

                @JvmName("clickable-O2vRcR0")
                fun Modifier.clickable(role: Int, enabled: Boolean = true, onClick: () -> Unit): Modifier = this
                """,
            ).indented(),
            kotlin(
                """
                package androidx.compose.foundation.shape

                @JvmName("RoundedCornerShape-0680j_4")
                fun RoundedCornerShape(size: Float): Any = Any()
                """,
            ).indented(),
            kotlin(
                """
                package ui.masud.effect.glow
                import androidx.compose.ui.Modifier

                @JvmName("masudPressGlow-FafqE4s")
                fun Modifier.masudPressGlow(state: Any): Modifier = this
                """,
            ).indented(),
        )
        lint()
            .files(
                *MasudStubs.all,
                *mangledStubs,
                kotlin(
                    """
                    package app
                    import androidx.compose.foundation.clickable
                    import androidx.compose.foundation.shape.RoundedCornerShape
                    import androidx.compose.ui.Modifier
                    import ui.masud.effect.glow.masudPressGlow

                    fun screen(state: Any) {
                        val card = RoundedCornerShape(16f)
                        Modifier.clickable(0) {}
                        Modifier.masudPressGlow(state).clickable(0) {}
                    }
                    """,
                ).indented(),
            )
            .issues(MasudSurfaceDetector.CIRCULAR_CORNER, MasudSurfaceDetector.DEFAULT_CLICKABLE)
            .allowMissingSdk()
            .run()
            .expectWarningCount(2)
            .expectContains("MasudCircularCorner")
            .expectContains("MasudDefaultClickable")
    }

    @Test
    fun listRowPress_flagsIndicatedClickableSelectableAndToggleableModifiers() {
        check(
            """
            package app
            import androidx.compose.foundation.clickable
            import androidx.compose.foundation.selection.selectable
            import androidx.compose.foundation.selection.toggleable
            import androidx.compose.foundation.selection.triStateToggleable
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.effect.glow.masudPressIndication
            import ui.masud.list.MasudListButton
            import ui.masud.list.MasudListRow
            import ui.masud.list.MasudListSection

            @Composable
            fun settings(state: Any) {
                val indirect = Modifier.selectable(selected = true, indication = masudPressIndication()) {}
                MasudListSection {
                    MasudListRow(title = "320 kbps", modifier = indirect)
                    MasudListRow(
                        title = "Select all",
                        modifier = Modifier.triStateToggleable(state = state, indication = masudPressIndication()) {},
                    )
                    MasudListRow(
                        title = "Offline",
                        modifier = Modifier.toggleable(value = true, indication = masudPressIndication()) {},
                    )
                    MasudListButton(
                        text = "Reset",
                        onClick = {},
                        modifier = Modifier.clickable(interactionSource = null, indication = masudPressIndication()) {},
                    )
                }
            }
            """,
            MasudSurfaceDetector.LIST_ROW_PRESS,
        ).expectWarningCount(4).expectContains("MasudListRowPress")
    }

    @Test
    fun listRowPress_allowsBuiltInRowCallbacksAndNullIndication() {
        check(
            """
            package app
            import androidx.compose.foundation.clickable
            import androidx.compose.foundation.layout.padding
            import androidx.compose.foundation.selection.selectable
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.list.MasudListRow
            import ui.masud.list.MasudListSection

            @Composable
            fun settings() {
                MasudListSection {
                    MasudListRow(title = "320 kbps", onClick = {}, selected = true)
                    MasudListRow(title = "Offline", onClick = {}, toggleableState = Any())
                    MasudListRow(title = "Inset", modifier = Modifier.padding(4))
                    MasudListRow(title = "NoIndication", modifier = Modifier.selectable(selected = false, indication = null) {})
                    MasudListRow(title = "Disabled", modifier = Modifier.clickable(enabled = false) {})
                }
            }
            """,
            MasudSurfaceDetector.LIST_ROW_PRESS,
        ).expectClean()
    }
}
