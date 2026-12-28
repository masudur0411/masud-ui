// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

/** Registers the Masud design-guideline checks. Shipped inside the masud-compose AAR as lint.jar. */
class MasudIssueRegistry : IssueRegistry() {
    override val issues: List<Issue> = listOf(
        MasudLayoutDetector.NESTED_CARD,
        MasudLayoutDetector.MULTIPLE_HERO_BUTTONS,
        MasudLayoutDetector.TOO_MANY_CARDS,
        MasudTextDetector.DOT_JOINED_TEXT,
        MasudTextDetector.EMOJI_TEXT,
        MasudGradientDetector.GRADIENT_BACKGROUND,
        MasudButtonDetector.FULL_WIDTH_BUTTON,
        MasudButtonDetector.ICON_TEXT_BUTTON,
        MasudSurfaceDetector.CIRCULAR_CORNER,
        MasudSurfaceDetector.DEFAULT_CLICKABLE,
        MasudSurfaceDetector.LIST_ROW_PRESS,
        MasudContentDetector.INSTANT_ICON,
        MasudContentDetector.INSTANT_COUNTER,
        MasudContentDetector.DOUBLE_SIZE_ANIMATION,
        MasudMotionDetector.INLINE_MOTION,
        MasudShadowDetector.UNAUTHORIZED_SHADOW,
        MasudShadowDetector.HARDCODED_SHADOW,
        MasudShadowDetector.UNAUTHORIZED_BORDER,
    )

    override val api: Int = CURRENT_API

    // Lint 8.0 (AGP 8.0) and newer
    override val minApi: Int = 14

    override val vendor: Vendor = Vendor(
        vendorName = "Masud Compose",
        identifier = "com.github.masudur0411:masud-compose",
        feedbackUrl = "https://github.com/masudur0411/masud-compose/issues",
    )
}
