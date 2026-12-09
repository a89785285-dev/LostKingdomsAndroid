package com.lostkingdoms

import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector3
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Kael: camera-relative movement, solid collisions, and separately swinging legs and arms. */
class Player(private val world: World) {
    var x = 0f
    var z = 0f
    var y = 0f
    private var vy = 0f
    private var grounded = true
    private var heading = 0f
    private var walkT = 0f
    private val rig = Characters.kaelRig()
    private val rootM = Matrix4()
    private val scratch = Matrix4()
    private val jointM = Matrix4()

    /** Built once; the renderer receives the same list every frame. */
    val instances: List<ModelInstance> =
        rig.body.instances + rig.legL.instances + rig.legR.instances + rig.armL.instances + rig.armR.instances

    fun setPos(px: Float, pz: Float) { x = px; z = pz }

    fun update(dt: Float, jx: Float, jy: Float, yaw: Float, jump: Boolean) {
        val fx = -sin(yaw); val fz = -cos(yaw)
        val rx = cos(yaw); val rz = -sin(yaw)
        val sy = -jy
        val mag = min(1f, sqrt(jx * jx + sy * sy))
        val moving = mag > 0.05f
        if (moving) {
            val dx = rx * jx + fx * sy
            val dz = rz * jx + fz * sy
            val len = max(0.001f, sqrt(dx * dx + dz * dz))
            val sx = dx / len * 5.5f * mag * dt
            val sz = dz / len * 5.5f * mag * dt
            if (world.isLand(x + sx, z)) x += sx
            if (world.isLand(x, z + sz)) z += sz
            heading = atan2(dx, dz)
            walkT += dt * 9f
        }
        val solved = world.resolve(x, z)
        x = solved.first
        z = solved.second

        if (jump && grounded) { vy = 7f; grounded = false }
        if (!grounded) {
            vy -= 20f * dt
            y += vy * dt
            if (y <= 0f) { y = 0f; vy = 0f; grounded = true }
        }

        val bob = if (moving && grounded) abs(sin(walkT)) * 0.06f else 0f
        rootM.setToTranslation(x, y + bob, z).rotateRad(Vector3.Y, heading)
        rig.body.placeWith(rootM)

        val swing = if (moving && grounded) sin(walkT) * 0.7f else 0f
        val air = !grounded
        rig.legL.placeWith(joint(-0.25f, 1.5f, if (air) -0.4f else swing))
        rig.legR.placeWith(joint(0.25f, 1.5f, if (air) -0.4f else -swing))
        rig.armL.placeWith(joint(-0.66f, 2.45f, if (air) -2.2f else -swing))
        rig.armR.placeWith(joint(0.66f, 2.45f, if (air) -2.2f else swing))
    }

    /** Root transform, then the joint's translation, then the swing around the joint. */
    private fun joint(px: Float, py: Float, angle: Float): Matrix4 =
        scratch.set(rootM).mul(jointM.setToTranslation(px, py, 0f)).rotateRad(Vector3.X, angle)
}
