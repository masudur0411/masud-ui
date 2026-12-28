// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestLintResult
import com.android.tools.lint.checks.infrastructure.TestLintTask.lint
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.Severity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasudDetectorTest {
    private fun check(source: String, vararg issues: Issue): TestLintResult = lint()
        .files(*MasudStubs.all, kotlin(source).indented())
        .issues(*issues)
        .allowMissingSdk()
        .run()

    private fun TestLintResult.expectOnly(id: String, count: Int, severity: Severity): TestLintResult = expectCount(count, severity)
        .expectContains(id)

    // 1. MasudNestedCard

    @Test
    fun nestedCard_flagsCardInsideCard() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard
            import ui.masud.list.MasudListSection
            import ui.masud.list.MasudListRow

            @Composable
            fun Screen() {
                MasudListSection(header = "Account") {
                    MasudListCard {
                        MasudListRow(title = "Name")
                    }
                }
            }
            """,
            MasudLayoutDetector.NESTED_CARD,
        ).expectOnly("MasudNestedCard", 1, Severity.WARNING)
    }

    @Test
    fun nestedCard_flagsCardInsideLazySection() {
        check(
            """
            package app
            import androidx.compose.foundation.lazy.LazyColumn
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard
            import ui.masud.list.masudListSection

            @Composable
            fun Screen() {
                LazyColumn {
                    masudListSection(key = "a") {
                        row("x") { MasudListCard { } }
                    }
                }
            }
            """,
            MasudLayoutDetector.NESTED_CARD,
        ).expectOnly("MasudNestedCard", 1, Severity.WARNING)
    }

    @Test
    fun nestedCard_siblingCardsAreClean() {
        check(
            """
            package app
            import androidx.compose.foundation.layout.Column
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard
            import ui.masud.list.MasudListSection

            @Composable
            fun Screen() {
                Column {
                    MasudListSection(header = "Account") { }
                    MasudListCard { }
                }
            }
            """,
            MasudLayoutDetector.NESTED_CARD,
        ).expectClean()
    }

    @Test
    fun nestedCard_suppressed() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard

            @Suppress("MasudNestedCard")
            @Composable
            fun Screen() {
                MasudListCard { MasudListCard { } }
            }
            """,
            MasudLayoutDetector.NESTED_CARD,
        ).expectClean()
    }

    // 2. MasudMultipleHeroButtons

    @Test
    fun multipleHero_flagsSecondHero() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.MasudHeroIconButton

            @Composable
            fun Player() {
                MasudHeroIconButton(onClick = {}) { }
                MasudHeroIconButton(onClick = {}) { }
            }
            """,
            MasudLayoutDetector.MULTIPLE_HERO_BUTTONS,
        ).expectOnly("MasudMultipleHeroButtons", 1, Severity.WARNING)
    }

    @Test
    fun multipleHero_singleHeroIsClean() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.MasudHeroIconButton
            import ui.masud.basic.MasudIconButton

            @Composable
            fun Player() {
                MasudIconButton(onClick = {}) { }
                MasudHeroIconButton(onClick = {}) { }
                MasudIconButton(onClick = {}) { }
            }
            """,
            MasudLayoutDetector.MULTIPLE_HERO_BUTTONS,
        ).expectClean()
    }

    // 3. MasudTooManyCards

    @Test
    fun tooManyCards_flagsFiveCards() {
        check(
            """
            package app
            import androidx.compose.foundation.layout.Column
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard
            import ui.masud.list.MasudListSection

            @Composable
            fun Dashboard() {
                Column {
                    MasudListSection(header = "A") { }
                    MasudListSection(header = "B") { }
                    MasudListCard { }
                    MasudListCard { }
                    MasudListCard { }
                }
            }
            """,
            MasudLayoutDetector.TOO_MANY_CARDS,
        ).expectOnly("MasudTooManyCards", 1, Severity.INFORMATIONAL)
    }

    @Test
    fun tooManyCards_fourCardsAreClean() {
        check(
            """
            package app
            import androidx.compose.foundation.layout.Column
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListCard

            @Composable
            fun Dashboard() {
                Column {
                    MasudListCard { }
                    MasudListCard { }
                    MasudListCard { }
                    MasudListCard { }
                }
            }
            """,
            MasudLayoutDetector.TOO_MANY_CARDS,
        ).expectClean()
    }

    // 4. MasudDotJoinedText

    @Test
    fun dotJoined_flagsMiddleDotInMasudAndTextCalls() {
        check(
            """
            package app
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListRow

            @Composable
            fun Row(count: Int) {
                MasudListRow(title = "${'$'}count items · updated today")
                Text("Wi-Fi • Connected • 5G")
            }
            """,
            MasudTextDetector.DOT_JOINED_TEXT,
        ).expectOnly("MasudDotJoinedText", 2, Severity.WARNING)
    }

    @Test
    fun dotJoined_cleanWhenSplitOrNotMasud() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.list.MasudListRow

            fun log(message: String) {}

            @Composable
            fun Row(count: Int) {
                MasudListRow(title = "Downloads", value = "${'$'}count")
                log("a · b")
            }
            """,
            MasudTextDetector.DOT_JOINED_TEXT,
        ).expectClean()
    }

    // 5. MasudEmojiText

    @Test
    fun emoji_flagsEmojiInMasudText() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.Text
            import ui.masud.list.MasudListRow

            @Composable
            fun Header() {
                Text("Welcome back 👋")
                MasudListRow(title = "Done ✅")
            }
            """,
            MasudTextDetector.EMOJI_TEXT,
        ).expectOnly("MasudEmojiText", 2, Severity.WARNING)
    }

    @Test
    fun emoji_plainTextIsClean() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.Text

            @Composable
            fun Header() {
                Text("欢迎回来")
                Text("Storage: 12 GB of 64 GB")
            }
            """,
            MasudTextDetector.EMOJI_TEXT,
        ).expectClean()
    }

    // 6. MasudGradientBackground

    @Test
    fun gradient_flagsDirectAndLocalBrush() {
        check(
            """
            package app
            import androidx.compose.foundation.background
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Brush
            import androidx.compose.ui.graphics.Color
            import ui.masud.basic.Text

            fun direct(): Modifier = Modifier.background(Brush.verticalGradient(listOf(Color(0), Color(1))))

            fun viaLocal(): Modifier {
                val brush = Brush.linearGradient(listOf(Color(0), Color(1)))
                return Modifier.background(brush)
            }
            """,
            MasudGradientDetector.GRADIENT_BACKGROUND,
        ).expectOnly("MasudGradientBackground", 2, Severity.WARNING)
    }

    @Test
    fun gradient_cleanForSolidColorOrNonMasudFile() {
        check(
            """
            package app
            import androidx.compose.foundation.background
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color
            import ui.masud.basic.Text

            fun solid(): Modifier = Modifier.background(Color(0))
            """,
            MasudGradientDetector.GRADIENT_BACKGROUND,
        ).expectClean()
        check(
            """
            package app
            import androidx.compose.foundation.background
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Brush
            import androidx.compose.ui.graphics.Color

            fun noMasud(): Modifier = Modifier.background(Brush.verticalGradient(listOf(Color(0))))
            """,
            MasudGradientDetector.GRADIENT_BACKGROUND,
        ).expectClean()
    }

    // 7. MasudFullWidthButton

    @Test
    fun fullWidth_flagsFillMaxWidthModifier() {
        check(
            """
            package app
            import androidx.compose.foundation.layout.fillMaxWidth
            import androidx.compose.foundation.layout.padding
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.basic.MasudButton
            import ui.masud.basic.Text

            @Composable
            fun Save() {
                MasudButton(onClick = {}, modifier = Modifier.padding(16).fillMaxWidth()) { Text("Save track") }
            }
            """,
            MasudButtonDetector.FULL_WIDTH_BUTTON,
        ).expectOnly("MasudFullWidthButton", 1, Severity.INFORMATIONAL)
    }

    @Test
    fun fullWidth_naturalWidthIsClean() {
        check(
            """
            package app
            import androidx.compose.foundation.layout.fillMaxWidth
            import androidx.compose.foundation.layout.padding
            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier
            import ui.masud.basic.MasudButton
            import ui.masud.basic.MasudIconButton
            import ui.masud.basic.Text

            @Composable
            fun Save() {
                MasudButton(onClick = {}, modifier = Modifier.padding(16)) { Text("Save track") }
                MasudIconButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { }
            }
            """,
            MasudButtonDetector.FULL_WIDTH_BUTTON,
        ).expectClean()
    }

    // 8. MasudIconTextButton

    @Test
    fun iconText_flagsIconPlusText() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.MasudButton
            import ui.masud.basic.Text
            import ui.masud.icons.MasudLucideIcon

            @Composable
            fun Share() {
                MasudButton(onClick = {}) {
                    MasudLucideIcon("share")
                    Text("Share")
                }
            }
            """,
            MasudButtonDetector.ICON_TEXT_BUTTON,
        ).expectOnly("MasudIconTextButton", 1, Severity.INFORMATIONAL)
    }

    @Test
    fun iconText_textOnlyAndIconButtonAreClean() {
        check(
            """
            package app
            import androidx.compose.runtime.Composable
            import ui.masud.basic.MasudButton
            import ui.masud.basic.MasudIconButton
            import ui.masud.basic.Text
            import ui.masud.icons.MasudLucideIcon

            @Composable
            fun Share() {
                MasudButton(onClick = {}) { Text("Export logs") }
                MasudIconButton(onClick = {}) { MasudLucideIcon("share", contentDescription = "Share") }
            }
            """,
            MasudButtonDetector.ICON_TEXT_BUTTON,
        ).expectClean()
    }

    @Test
    fun emojiDetection_codePoints() {
        assertTrue(MasudTextDetector.containsEmoji("🚀 Launch"))
        assertTrue(MasudTextDetector.containsEmoji("❤️"))
        assertFalse(MasudTextDetector.containsEmoji("中文 abc 123 → ©"))
        assertTrue(MasudTextDetector.isDotJoined("a · b"))
        assertFalse(MasudTextDetector.isDotJoined("a-b"))
    }
}
