// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import ui.masud.basic.LocalMasudSheetPresentation
import ui.masud.basic.MasudSheetPresentation
import ui.masud.demo.onboarding.OnboardingLayer
import ui.masud.effect.content.rememberMasudThemeRevealState
import ui.masud.theme.MasudDefaults

@Composable
internal fun DemoRoot(startRoute: String? = null, blurSection: Int = -1) {
    val appearance = rememberDemoAppearance()
    if (startRoute != null && appearance.onboarding) {
        appearance.onboarding = false
        appearance.hideNotice = true
    }
    val reveal = rememberMasudThemeRevealState()
    appearance.reveal = reveal
    val layout = appearance.layoutOverride ?: detectedLayout(appearance.widthOverride ?: systemSmallestWidth())
    DemoViewport(layout, appearance.widthOverride) {
        val entry = rememberSaveable {
            if (appearance.layoutChanged) catalogRoute(3) else startRoute ?: "home"
        }
        // 换主题时整屏（含引导层）一起过渡
        DemoTheme(appearance, reveal) {
            Box(Modifier.fillMaxSize().background(MasudDefaults.groupedBackground())) {
                key(DemoLanguage.locale) {
                    var dismissed by rememberSaveable { mutableStateOf(false) }
                    val showNotice = !dismissed && !appearance.hideNotice && !appearance.onboarding
                    val covered = startRoute == null && (appearance.onboarding || showNotice)
                    DemoApp(
                        controller = appearance.controller,
                        modifier = if (covered) {
                            Modifier.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()
                        } else {
                            Modifier
                        },
                        initialRoute = entry,
                        initialBlurSection = blurSection,
                        shortcutsEnabled = !covered,
                    )
                    if (startRoute == null) {
                        // 引导层的自定义选色器位于导航宿主之外。
                        val sheets = if (layout == DemoLayout.Phone) null else MasudSheetPresentation.Centered
                        CompositionLocalProvider(LocalMasudSheetPresentation provides sheets) {
                            OnboardingLayer(appearance)
                            DemoNotice(appearance, showNotice) { dismissed = true }
                        }
                    }
                }
            }
        }
    }
}
