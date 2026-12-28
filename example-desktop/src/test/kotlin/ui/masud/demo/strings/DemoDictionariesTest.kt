// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.demo.strings

import org.junit.Assert.assertEquals
import org.junit.Test
import ui.masud.demo.catalog.catalog

class DemoDictionariesTest {
    @Test
    fun bothLanguagesCoverTheSameKeys() {
        assertEquals(englishStrings.keys, spanishStrings.keys)
    }

    @Test
    fun everyCatalogTitleIsTranslated() {
        val chinese = Regex("[\\u4e00-\\u9fff]")
        val missing = catalog.map { it.originalTitle }.filter { chinese.containsMatchIn(it) && it !in englishStrings }
        assertEquals(emptyList<String>(), missing)
    }
}
