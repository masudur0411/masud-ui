// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.ProjectDescription
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.detector.api.Severity
import org.junit.Test

class MasudMotionDetectorTest {
    private val page = """
        package ui.masud.demo
        import androidx.compose.animation.core.spring
        import androidx.compose.animation.core.tween
        import androidx.compose.runtime.Composable

        @Composable
        fun Page() {
            val enter = spring<Float>()
            val exit = tween<Float>(200)
        }
    """

    private fun check(source: String, type: ProjectDescription.Type = ProjectDescription.Type.APP): TestLintResult = lint()
        .projects(ProjectDescription(*MasudStubs.all, *MasudStubs.animations, kotlin(source).indented()).type(type))
        .issues(MasudMotionDetector.INLINE_MOTION)
        .allowMissingSdk()
        .run()

    @Test
    fun inlineMotion_informsApplicationComposable() {
        check(page).expectCount(2, Severity.INFORMATIONAL).expectContains("MasudInlineMotion")
    }

    @Test
    fun inlineMotion_ignoresLibraryEvenWithSameSource() {
        check(page, ProjectDescription.Type.LIBRARY).expectClean()
    }

    @Test
    fun inlineMotion_skipsNonFloatSpecsAndLinearClocks() {
        check(
            """
            package app
            import androidx.compose.animation.core.LinearEasing
            import androidx.compose.animation.core.spring
            import androidx.compose.animation.core.tween
            import androidx.compose.runtime.Composable

            @Composable
            fun Timeline() {
                val position = spring<Int>()
                val clock = tween<Float>(1200, easing = LinearEasing)
            }
            """,
        ).expectClean()
    }

    @Test
    fun inlineMotion_skipsTokensHelpersAndUnrelatedFunctions() {
        check(
            """
            package app
            import androidx.compose.animation.core.tween
            import androidx.compose.runtime.Composable
            import ui.masud.anim.MasudMotionTokens

            fun spring() {}
            fun customTiming() = tween<Float>(200)

            @Composable
            fun Page() {
                val enter = MasudMotionTokens.Control
                spring()
            }
            """,
        ).expectClean()
    }
}
