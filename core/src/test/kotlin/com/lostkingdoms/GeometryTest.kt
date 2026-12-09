package com.lostkingdoms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeometryTest {
    @Test
    fun insidePointIsPushedToEdge() {
        val (x, z) = Geometry.pushOut(1f, 0f, 0f, 0f, 2f)
        assertEquals(2f, x, 1e-4f)
        assertEquals(0f, z, 1e-4f)
    }

    @Test
    fun outsidePointIsUnchanged() {
        val (x, z) = Geometry.pushOut(5f, 5f, 0f, 0f, 2f)
        assertEquals(5f, x, 1e-6f)
        assertEquals(5f, z, 1e-6f)
    }

    @Test
    fun insideCircleIsDetected() {
        assertTrue(Geometry.inCircle(1f, 1f, 0f, 0f, 2f))
        assertFalse(Geometry.inCircle(3f, 0f, 0f, 0f, 2f))
    }
}
