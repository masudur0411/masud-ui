// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.ios

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ui.masud.theme.MasudGlass
import ui.masud.theme.MasudGlassDefaults

/** iosMaterials 默认是液态玻璃：栏、面板用标准样式，菜单、警告框用厚实样式；两个开关互不影响 */
class IosMaterialsTest {
    @Test
    fun defaultsToMasudGlass() {
        val m = iosMaterials()
        assertEquals(MasudGlassDefaults.Regular, m.bar)
        assertEquals(MasudGlassDefaults.Thick, m.alertGlass)
        assertEquals(MasudGlassDefaults.Thick, m.menuGlass)
        assertEquals(MasudGlassDefaults.Regular, m.sheetGlass)
        assertNotNull(m.scrollEdge)
    }

    @Test
    fun glassAndBlurAreIndependent() {
        val noGlass = iosMaterials(glass = false)
        assertNull(noGlass.bar)
        assertNull(noGlass.menuGlass)
        assertNotNull(noGlass.scrollEdge)
        val noBlur = iosMaterials(blur = false)
        assertNotNull(noBlur.bar)
        assertNull(noBlur.scrollEdge)
    }
}
