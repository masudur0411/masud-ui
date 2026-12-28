// Copyright 2026, masud-compose contributors
// SPDX-License-Identifier: Apache-2.0

package ui.masud.icons

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class DesktopIconResourcesTest {
    @Test
    fun catalogAndAliasesLoadFromClasspath() {
        runBlocking { MasudLucide.preload() }
        val catalog = MasudLucide.catalog()
        assertEquals(2170, catalog.size)
        assertSame(catalog, MasudIonicons.catalog())
        assertTrue(MasudLucide.search(catalog, "喜欢").any { it.name == "heart" })
        assertEquals("house", MasudLucide.resolveName("home"))
        assertTrue(MasudIonicons.exists("notifications-outline"))
        assertEquals("person", MasudLucide.resolveName("person"))
        assertEquals("user", MasudIonicons.vector("person-outline", optical = false)?.name)
        assertFalse(MasudLucide.exists("heart@fill"))
        assertNull(MasudLucide.vector("no-such-icon"))
        DesktopIconAssets.open("masud-icons/LICENSE-lucide.txt").use { assertTrue(it.read() >= 0) }
    }

    @Test
    fun skiaMaskReadsAndClearsAlpha() {
        val mask = CentroidMask(24)
        mask.clear()
        mask.canvas.drawRect(2f, 5f, 4f, 8f, Paint())
        val pixel = 5 * mask.rowBytes + 2
        assertEquals(255, mask.readAlpha()[pixel].toInt() and 0xff)
        mask.clear()
        assertEquals(0, mask.readAlpha()[pixel].toInt())
    }

    @Test
    fun asymmetricInkShiftsTheArrowAwayFromItsHead() {
        // 两侧箭头包围盒均以 (12, 12) 为中心。若蒙版无墨迹，两者都不会偏移。
        fun centerX(name: String): Float {
            val group = requireNotNull(MasudLucide.vector(name)).root.first() as VectorGroup
            return 12f * group.scaleX + group.translationX
        }

        assertTrue(centerX("arrow-right") < 11.5f)
        assertTrue(centerX("arrow-left") > 12.5f)
    }

    @Test
    fun outlineAndFilledShareOpticalTransform() {
        val outline = requireNotNull(MasudLucide.vector("heart"))
        val filled = requireNotNull(MasudLucide.vector("heart", MasudIconStyle.Filled))
        assertEquals("heart@fill", filled.name)
        val a = outline.root.first() as VectorGroup
        val b = filled.root.first() as VectorGroup
        assertTrue(a.scaleX in 0.85f..1.3f)
        assertEquals(a.scaleX, b.scaleX, 0f)
        assertEquals(a.translationX, b.translationX, 0f)
        assertEquals(a.translationY, b.translationY, 0f)
        assertSame(outline, MasudLucide.vector("heart"))
    }

    @Test
    fun sharpBoldKeepsNativeCoordinatesWhenOpticalIsOff() {
        val icon = requireNotNull(MasudLucide.vector("chevron-right", MasudIconStyle.Sharp, FontWeight.Bold, optical = false))
        val path = icon.root.first() as VectorPath
        assertEquals(StrokeCap.Square, path.strokeLineCap)
        assertEquals(StrokeJoin.Miter, path.strokeLineJoin)
        assertEquals(2.25f, path.strokeLineWidth, 0f)
    }
}
