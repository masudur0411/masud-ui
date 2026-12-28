// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.checks.infrastructure.LintDetectorTest.kotlin
import com.android.tools.lint.checks.infrastructure.TestFile

/** Minimal Compose and Masud signatures (mirroring masud-compose / masud-icons) for the lint tests. */
internal object MasudStubs {
    private val compose: TestFile = kotlin(
        """
        package androidx.compose.runtime

        annotation class Composable
        """,
    ).indented()

    private val ui: TestFile = kotlin(
        """
        package androidx.compose.ui

        interface Modifier {
            companion object : Modifier
        }
        """,
    ).indented()

    private val graphics: TestFile = kotlin(
        """
        package androidx.compose.ui.graphics

        class Color(val value: Long)

        abstract class Brush {
            companion object {
                fun linearGradient(colors: List<Color>): Brush = TODO()
                fun verticalGradient(colors: List<Color>): Brush = TODO()
                fun horizontalGradient(colors: List<Color>): Brush = TODO()
                fun radialGradient(colors: List<Color>): Brush = TODO()
                fun sweepGradient(colors: List<Color>): Brush = TODO()
            }
        }
        """,
    ).indented()

    private val foundation: TestFile = kotlin(
        """
        package androidx.compose.foundation

        import androidx.compose.ui.Modifier
        import androidx.compose.ui.graphics.Brush
        import androidx.compose.ui.graphics.Color

        fun Modifier.background(color: Color): Modifier = this
        fun Modifier.background(brush: Brush, alpha: Float = 1f): Modifier = this
        fun Modifier.clickable(enabled: Boolean = true, onClick: () -> Unit): Modifier = this
        fun Modifier.clickable(interactionSource: Any?, indication: Any?, onClick: () -> Unit): Modifier = this
        fun Modifier.indication(interactionSource: Any, indication: Any): Modifier = this
        """,
    ).indented()

    private val layout: TestFile = kotlin(
        """
        package androidx.compose.foundation.layout

        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier

        interface RowScope
        fun Modifier.fillMaxWidth(fraction: Float = 1f): Modifier = this
        fun Modifier.padding(all: Int): Modifier = this

        @Composable
        fun Column(modifier: Modifier = Modifier, content: @Composable () -> Unit) {}

        @Composable
        fun Box(modifier: Modifier = Modifier, content: @Composable () -> Unit) {}
        """,
    ).indented()

    private val lazy: TestFile = kotlin(
        """
        package androidx.compose.foundation.lazy

        import androidx.compose.runtime.Composable

        interface LazyListScope {
            fun item(key: Any? = null, content: @Composable () -> Unit)
        }

        @Composable
        fun LazyColumn(content: LazyListScope.() -> Unit) {}
        """,
    ).indented()

    private val material: TestFile = kotlin(
        """
        package androidx.compose.material3

        import androidx.compose.runtime.Composable

        @Composable
        fun Text(text: String) {}

        @Composable
        fun Icon(imageVector: String, contentDescription: String? = null) {}
        """,
    ).indented()

    private val masudBasic: TestFile = kotlin(
        """
        package ui.masud.basic

        import androidx.compose.foundation.layout.RowScope
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier

        @Composable
        fun MasudButton(
            onClick: () -> Unit,
            modifier: Modifier = Modifier,
            enabled: Boolean = true,
            content: @Composable RowScope.() -> Unit,
        ) {}

        @Composable
        fun MasudIconButton(
            onClick: () -> Unit,
            modifier: Modifier = Modifier,
            enabled: Boolean = true,
            content: @Composable () -> Unit,
        ) {}

        @Composable
        fun MasudHeroIconButton(
            onClick: () -> Unit,
            modifier: Modifier = Modifier,
            enabled: Boolean = true,
            content: @Composable () -> Unit,
        ) {}

        @Composable
        fun Text(text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) {}
        """,
    ).indented()

    private val masudList: TestFile = kotlin(
        """
        package ui.masud.list

        import androidx.compose.foundation.lazy.LazyListScope
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier

        @Composable
        fun MasudListSection(
            modifier: Modifier = Modifier,
            header: String? = null,
            footer: String? = null,
            content: @Composable () -> Unit,
        ) {}

        @Composable
        fun MasudListCard(
            modifier: Modifier = Modifier,
            showDividers: Boolean = true,
            content: @Composable () -> Unit,
        ) {}

        @Composable
        fun MasudListRow(
            title: String,
            modifier: Modifier = Modifier,
            onClick: (() -> Unit)? = null,
            subtitle: String? = null,
            value: String? = null,
            selected: Boolean? = null,
            toggleableState: Any? = null,
            role: Any? = null,
        ) {}

        @Composable
        fun MasudListButton(
            text: String,
            onClick: () -> Unit,
            modifier: Modifier = Modifier,
        ) {}

        @Composable
        fun MasudSwipeRow(
            actions: List<Any>,
            modifier: Modifier = Modifier,
            content: @Composable () -> Unit,
        ) {}

        interface MasudListSectionScope {
            fun row(key: Any, content: @Composable () -> Unit)
        }

        fun LazyListScope.masudListSection(
            key: Any,
            header: String? = null,
            footer: String? = null,
            content: MasudListSectionScope.() -> Unit,
        ) {}
        """,
    ).indented()

    private val masudTheme: TestFile = kotlin(
        """
        package ui.masud.theme

        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier

        @Composable
        fun MasudIcon(
            key: String,
            modifier: Modifier = Modifier,
            contentDescription: String? = null,
            fallback: @Composable (Modifier) -> Unit,
        ) {}
        """,
    ).indented()

    private val masudIcons: TestFile = kotlin(
        """
        package ui.masud.icons

        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier

        @Composable
        fun MasudLucideIcon(name: String, modifier: Modifier = Modifier, contentDescription: String? = null) {}

        @Composable
        fun MasudIonicon(name: String, modifier: Modifier = Modifier, contentDescription: String? = null) {}
        """,
    ).indented()

    val surfaces = arrayOf(
        kotlin(
            """
            package androidx.compose.foundation.shape

            class RoundedCornerShape(val radius: Float)
            fun RoundedCornerShape(percent: Int): RoundedCornerShape = TODO()
            val CircleShape: RoundedCornerShape = TODO()
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui.graphics.drawscope

            interface DrawScope {
                fun drawRoundRect(radius: Float)
            }
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.shape

            fun MasudRoundedRectangle(radius: Float) = Any()
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.effect.glow

            import androidx.compose.ui.Modifier

            fun Modifier.masudPressGlow(state: Any, shape: Any): Modifier = this
            fun masudPressIndication(): Any = Any()
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.foundation.selection

            import androidx.compose.ui.Modifier

            fun Modifier.selectable(
                selected: Boolean,
                interactionSource: Any? = null,
                indication: Any? = Any(),
                enabled: Boolean = true,
                role: Any? = null,
                onClick: () -> Unit,
            ): Modifier = this

            fun Modifier.toggleable(
                value: Boolean,
                interactionSource: Any? = null,
                indication: Any? = Any(),
                enabled: Boolean = true,
                role: Any? = null,
                onValueChange: (Boolean) -> Unit,
            ): Modifier = this

            fun Modifier.triStateToggleable(
                state: Any,
                interactionSource: Any? = null,
                indication: Any? = Any(),
                enabled: Boolean = true,
                role: Any? = null,
                onClick: () -> Unit,
            ): Modifier = this
            """,
        ).indented(),
    )

    val animations = arrayOf(
        kotlin(
            """
            package androidx.compose.animation

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier

            fun Modifier.animateContentSize(): Modifier = this
            @Composable
            fun <T> Crossfade(targetState: T, content: @Composable (T) -> Unit) {}
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.effect.content

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier

            @Composable
            fun MasudCounterText(value: Long, modifier: Modifier = Modifier) {}
            @Composable
            fun MasudBlurText(text: String, modifier: Modifier = Modifier) {}
            @Composable
            fun MasudMorphIcon(icon: String) {}
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.animation.core

            class Spec<T>
            val LinearEasing = Any()
            fun <T> spring(): Spec<T> = Spec()
            fun <T> tween(durationMillis: Int, easing: Any = Any()): Spec<T> = Spec()
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.anim

            object MasudMotionTokens { val Control = Any() }
            """,
        ).indented(),
    )

    val shadows = arrayOf(
        kotlin(
            """
            package androidx.compose.ui.draw

            import androidx.compose.ui.Modifier

            fun Modifier.shadow(elevation: Float, shape: Any = Any(), clip: Boolean = false): Modifier = this
            fun Modifier.dropShadow(shape: Any, shadow: Any): Modifier = this
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.ui.graphics

            import androidx.compose.ui.Modifier

            interface GraphicsLayerScope {
                var shadowElevation: Float
            }

            fun Modifier.graphicsLayer(shadowElevation: Float = 0f): Modifier = this
            fun Modifier.graphicsLayer(block: GraphicsLayerScope.() -> Unit): Modifier = this
            """,
        ).indented(),
        kotlin(
            """
            package androidx.compose.foundation

            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color

            fun Modifier.border(width: Float, color: Color, shape: Any = Any()): Modifier = this
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.shape

            import androidx.compose.ui.Modifier
            import androidx.compose.ui.graphics.Color

            fun Modifier.masudBorder(width: Float, color: Color, shape: Any): Modifier = this
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.effect.metaball

            import androidx.compose.ui.graphics.drawscope.DrawScope

            data class MasudMetaballShadow(
                val ambientOffset: Float,
                val ambientSigma: Float,
                val ambientAlpha: Float,
                val keyOffset: Float,
                val keySigma: Float,
                val keyAlpha: Float,
                val ambientInset: Float = 0f,
            ) {
                companion object {
                    val None: MasudMetaballShadow = TODO()
                    fun elevated(density: Any, elevation: Float, dark: Boolean, visibility: Float = 1f): MasudMetaballShadow = None
                }
            }

            fun DrawScope.drawMasudMetaball(
                renderer: Any,
                frame: Any,
                colors: Any,
                shadow: MasudMetaballShadow = MasudMetaballShadow.None,
            ) {}
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.effect.shadow

            import androidx.compose.ui.graphics.Color
            import androidx.compose.ui.graphics.drawscope.DrawScope
            import ui.masud.effect.metaball.MasudMetaballShadow

            fun DrawScope.drawMasudShadow(rect: Any, cornerRadius: Float, shadow: MasudMetaballShadow, color: Color) {}
            fun DrawScope.drawRoundRectShadow(rect: Any, cornerRadius: Float, sigma: Float, dy: Float, color: Color) {}
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.theme

            import ui.masud.effect.metaball.MasudMetaballShadow

            data class MasudShadowLevel(
                val ambientOffset: Float,
                val ambientBlur: Float,
                val ambientInset: Float,
                val ambientAlpha: Float,
                val ambientAlphaDark: Float,
                val keyOffset: Float,
                val keyBlur: Float,
                val keyAlpha: Float,
                val keyAlphaDark: Float,
            ) {
                fun resolve(density: Any, dark: Boolean, visibility: Float = 1f): MasudMetaballShadow = MasudMetaballShadow.None
            }

            class MasudShadows(
                val contact: MasudShadowLevel,
                val raised: MasudShadowLevel,
                val floating: MasudShadowLevel,
            )

            object MasudTheme {
                val shadows: MasudShadows = TODO()
            }
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.basic

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier

            @Composable
            fun MasudSegmentedControl(selectedIndex: Int, onSelect: (Int) -> Unit, items: List<String>, modifier: Modifier = Modifier) {}

            @Composable
            fun MasudCardStack(
                items: List<String>,
                expanded: Boolean,
                onExpandedChange: (Boolean) -> Unit,
                modifier: Modifier = Modifier,
            ) {}

            @Composable
            fun MasudTabBar(selectedIndex: Int, onSelect: (Int) -> Unit, items: List<Any>, modifier: Modifier = Modifier) {}
            """,
        ).indented(),
        kotlin(
            """
            package ui.masud.navigation

            import androidx.compose.runtime.Composable
            import androidx.compose.ui.Modifier

            @Composable
            fun MasudNavigationRail(selectedIndex: Int, onSelect: (Int) -> Unit, items: List<Any>, modifier: Modifier = Modifier) {}
            """,
        ).indented(),
    )

    val all: Array<TestFile> = arrayOf(
        compose,
        ui,
        graphics,
        foundation,
        layout,
        lazy,
        material,
        masudBasic,
        masudList,
        masudTheme,
        masudIcons,
    )
}
