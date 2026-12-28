// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.detector.api.Issue
import org.junit.Test

class MasudContentDetectorTest {
    private fun check(source: String, issue: Issue): TestLintResult = lint()
        .files(*MasudStubs.all, *MasudStubs.animations, kotlin(source).indented())
        .issues(issue)
        .allowMissingSdk()
        .run()

    @Test
    fun instantIcon_flagsDirectAndSingleStatementBranches() {
        check(
            """
            package app
            import androidx.compose.material3.Icon
            import androidx.compose.runtime.Composable
            import ui.masud.icons.MasudLucideIcon

            @Composable
            fun Play(playing: Boolean, play: String, pause: String) {
                if (playing) Icon(pause) else Icon(play)
                if (playing) {
                    MasudLucideIcon("pause")
                } else {
                    MasudLucideIcon("play")
                }
            }
            """,
            MasudContentDetector.INSTANT_ICON,
        ).expectWarningCount(2).expectContains("MasudInstantIcon")
    }

    @Test
    fun instantIcon_skipsMixedContentSameGlyphAndTransitions() {
        check(
            """
            package app
            import androidx.compose.animation.Crossfade
            import androidx.compose.material3.Icon
            import androidx.compose.runtime.Composable
            import ui.masud.basic.Text
            import ui.masud.effect.content.MasudMorphIcon

            @Composable
            fun Play(playing: Boolean) {
                MasudMorphIcon(if (playing) "pause" else "play")
                if (playing) Icon("pause") else Text("Play")
                if (playing) { Icon("pause"); Text("Stop") } else Icon("play")
                if (playing) Icon("play", "Start") else Icon("play", "Resume")
                Crossfade(playing) { if (it) Icon("pause") else Icon("play") }
            }
            """,
            MasudContentDetector.INSTANT_ICON,
        ).expectClean()
    }

    @Test
    fun instantIcon_ignoresOtherIconFunctions() {
        check(
            """
            package app

            fun Icon(id: Int) {}
            fun draw(on: Boolean) {
                if (on) Icon(1) else Icon(2)
            }
            """,
            MasudContentDetector.INSTANT_ICON,
        ).expectClean()
    }

    @Test
    fun instantCounter_flagsIntegerReferencesInText() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.Text

            @Composable
            fun Count(count: Int, total: Long) {
                Text(count.toString())
                androidx.compose.material3.Text(text = total.toString())
            }
            """,
            MasudContentDetector.INSTANT_COUNTER,
        ).expectWarningCount(2).expectContains("MasudInstantCounter")
    }

    @Test
    fun instantCounter_skipsLiteralsFormattingAndOtherTypes() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.Text
            import ui.masud.effect.content.MasudCounterText

            const val LIMIT = 5

            @Composable
            fun Count(count: Int, enabled: Boolean, name: String) {
                MasudCounterText(count.toLong())
                Text(42.toString())
                Text(LIMIT.toString())
                Text(name.toString())
                Text(enabled.toString())
                Text("Total " + count.toString())
                Text(count.toString(16))
            }
            """,
            MasudContentDetector.INSTANT_COUNTER,
        ).expectClean()
    }

    @Test
    fun instantCounter_skipsExistingTransitionAndUnrelatedText() {
        check(
            """
            package app
            import androidx.compose.animation.Crossfade
            import androidx.compose.runtime.Composable

            fun Text(text: String) {}
            @Composable
            fun Count(count: Int) {
                Text(count.toString())
                Crossfade(count) { androidx.compose.material3.Text(count.toString()) }
            }
            """,
            MasudContentDetector.INSTANT_COUNTER,
        ).expectClean()
    }

    @Test
    fun doubleSizeAnimation_flagsTextModifierAndOnlyChild() {
        check(
            """
            package app
            import androidx.compose.animation.animateContentSize
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.Column
            import androidx.compose.foundation.layout.padding
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.effect.content.MasudBlurText
            import ui.masud.effect.content.MasudCounterText

            @Composable
            fun Count(count: Long) {
                Box(Modifier.animateContentSize().padding(4)) { MasudCounterText(count) }
                Column(modifier = Modifier.animateContentSize()) { MasudBlurText("Hello") }
                MasudCounterText(count, modifier = Modifier.padding(8).animateContentSize())
            }
            """,
            MasudContentDetector.DOUBLE_SIZE_ANIMATION,
        ).expectWarningCount(3).expectContains("MasudDoubleSizeAnimation")
    }

    @Test
    fun doubleSizeAnimation_skipsSiblingsAndNestedLayouts() {
        check(
            """
            package app
            import androidx.compose.animation.animateContentSize
            import androidx.compose.foundation.layout.Box
            import androidx.compose.foundation.layout.Column
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.basic.Text
            import ui.masud.effect.content.MasudBlurText
            import ui.masud.effect.content.MasudCounterText

            @Composable
            fun Count(count: Long) {
                Box { MasudCounterText(count) }
                Column(Modifier.animateContentSize()) {
                    Text("Unread")
                    MasudCounterText(count)
                }
                Box(Modifier.animateContentSize()) { Box { MasudBlurText("Hello") } }
                Text("Total", modifier = Modifier.animateContentSize())
            }
            """,
            MasudContentDetector.DOUBLE_SIZE_ANIMATION,
        ).expectClean()
    }

    @Test
    fun doubleSizeAnimation_ignoresUnrelatedModifier() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.effect.content.MasudBlurText

            fun Modifier.animateContentSize(): Modifier = this

            @Composable
            fun Name() {
                MasudBlurText("Name", modifier = Modifier.animateContentSize())
            }
            """,
            MasudContentDetector.DOUBLE_SIZE_ANIMATION,
        ).expectClean()
    }

    @Test
    fun contentChecks_handleValueClassMangledBytecodeNames() {
        val mangledStubs = arrayOf(
            kotlin(
                """
                package ui.masud.icons
                import androidx.compose.runtime.Composable

                @JvmName("MasudLucideIcon-abc1234")
                @Composable
                fun MasudLucideIcon(name: String, tint: Long) {}
                """,
            ).indented(),
            kotlin(
                """
                package ui.masud.basic
                import androidx.compose.runtime.Composable

                @JvmName("Text-EHcNGM8")
                @Composable
                fun Text(text: String, color: Long) {}
                """,
            ).indented(),
            kotlin(
                """
                package ui.masud.effect.content
                import androidx.compose.runtime.Composable
                import androidx.compose.ui.Modifier

                @JvmName("MasudCounterText-FU0evQE")
                @Composable
                fun MasudCounterText(value: Long, color: Long, modifier: Modifier = Modifier) {}
                """,
            ).indented(),
        )
        lint()
            .files(
                *MasudStubs.all,
                *MasudStubs.animations,
                *mangledStubs,
                kotlin(
                    """
                    package app
                    import androidx.compose.animation.animateContentSize
                    import androidx.compose.runtime.Composable
                    import androidx.compose.ui.Modifier
                    import ui.masud.basic.Text
                    import ui.masud.effect.content.MasudCounterText
                    import ui.masud.icons.MasudLucideIcon

                    @Composable
                    fun Status(playing: Boolean, count: Int) {
                        if (playing) MasudLucideIcon("pause", 0L) else MasudLucideIcon("play", 0L)
                        Text(count.toString(), 0L)
                        MasudCounterText(count.toLong(), 0L, modifier = Modifier.animateContentSize())
                    }
                    """,
                ).indented(),
            )
            .issues(
                MasudContentDetector.INSTANT_ICON,
                MasudContentDetector.INSTANT_COUNTER,
                MasudContentDetector.DOUBLE_SIZE_ANIMATION,
            )
            .allowMissingSdk()
            .run()
            .expectWarningCount(3)
            .expectContains("MasudInstantIcon")
            .expectContains("MasudInstantCounter")
            .expectContains("MasudDoubleSizeAnimation")
    }
}
