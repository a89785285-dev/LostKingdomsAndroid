package com.lostkingdoms

import kotlin.math.sqrt

/** Pure geometry used by world logic. Has no graphics dependency, so it can be unit-tested on the JVM. */
object Geometry {
    fun inCircle(x: Float, z: Float, cx: Float, cz: Float, r: Float): Boolean {
        val dx = x - cx
        val dz = z - cz
        return dx * dx + dz * dz < r * r
    }

    /** Moves the point to the closest position on the circle's edge if it is inside the circle. */
    fun pushOut(x: Float, z: Float, cx: Float, cz: Float, r: Float): Pair<Float, Float> {
        val dx = x - cx
        val dz = z - cz
        val d = sqrt(dx * dx + dz * dz)
        if (d >= r) return x to z
        if (d < 1e-4f) return (cx + r) to z
        return (cx + dx / d * r) to (cz + dz / d * r)
    }
}
