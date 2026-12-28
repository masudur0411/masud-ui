// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.lint

import com.android.tools.lint.client.api.JavaEvaluator
import com.intellij.psi.PsiClassOwner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.UParenthesizedExpression
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.skipParenthesizedExprDown

internal const val MASUD_PACKAGE = "ui.masud"
internal const val LINT_DOC_URL = "https://github.com/masudur0411/masud-compose/blob/main/docs/guide/lint.md"

internal val CARD_FUNCTIONS = setOf("MasudListCard", "MasudListSection", "masudListSection")
internal val LIST_ROW_FUNCTIONS = setOf(
    "MasudListRow",
    "MasudListButton",
    "MasudListDisclosure",
    "MasudSelectableRow",
    "MasudListPickerRow",
    "MasudSwipeRow",
    "MasudListSliderRow",
)
internal val ICON_FUNCTIONS = setOf("MasudLucideIcon", "MasudIonicon", "MasudIcon")

/** True when [method] is declared in `ui.masud` or one of its subpackages. */
internal fun JavaEvaluator.isMasudMethod(method: PsiMethod?): Boolean {
    if (method == null) return false
    val pkg = packageName(method) ?: return false
    return pkg == MASUD_PACKAGE || pkg.startsWith("$MASUD_PACKAGE.")
}

internal fun JavaEvaluator.packageName(method: PsiMethod): String? =
    getPackage(method)?.qualifiedName ?: (method.containingFile as? PsiClassOwner)?.packageName

/** The entire modifier chain, stopping before the containing call or lambda. */
internal fun UCallExpression.modifierChain(): UExpression {
    var expression: UExpression = this
    while (true) {
        expression = when (val parent = expression.uastParent) {
            is UQualifiedReferenceExpression -> parent
            is UParenthesizedExpression -> parent
            else -> return expression.skipParenthesizedExprDown()
        }
    }
}

/** Kotlin declaration name of [this], stripping the `-<hash>` suffix added for value-class parameters in bytecode. */
internal fun PsiMethod.kotlinName(): String = name.substringBefore('-')

/** Declared name of the function [this] calls; survives import aliases and value-class bytecode mangling. */
internal fun UCallExpression.calleeName(): String? = resolve()?.kotlinName() ?: methodName?.substringBefore('-')

/** Name of the Masud function [call] resolves to, or null when it is not a Masud call. */
internal fun JavaEvaluator.masudCallName(call: UCallExpression): String? {
    val method = call.resolve() ?: return null
    return if (isMasudMethod(method)) method.kotlinName() else null
}
