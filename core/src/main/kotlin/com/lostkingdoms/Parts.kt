package com.lostkingdoms

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Vector3

/** Cached procedural meshes. Replace with glTF models later. Call dispose() on exit. */
object Parts {
    private val mb = ModelBuilder()
    private val cache = HashMap<String, Model>()
    private val attr = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()

    private fun model(key: String, make: () -> Model): Model = cache.getOrPut(key) { make() }
    private fun mat(c: Color) = Material(ColorAttribute.createDiffuse(c))

    fun box(w: Float, h: Float, d: Float, c: Color): Model =
        model("b$w/$h/$d/${c.toIntBits()}") { mb.createBox(w, h, d, mat(c), attr) }

    fun ball(rx: Float, ry: Float, rz: Float, c: Color): Model =
        model("s$rx/$ry/$rz/${c.toIntBits()}") { mb.createSphere(rx * 2, ry * 2, rz * 2, 16, 12, mat(c), attr) }

    fun cylinder(r: Float, h: Float, c: Color): Model =
        model("c$r/$h/${c.toIntBits()}") { mb.createCylinder(r * 2, h, r * 2, 16, mat(c), attr) }

    fun cone(r: Float, h: Float, c: Color): Model =
        model("k$r/$h/${c.toIntBits()}") { mb.createCone(r * 2, h, r * 2, 16, mat(c), attr) }

    fun dispose() {
        for (m in cache.values) m.dispose()
        cache.clear()
    }
}

/** A group of model parts. The instance list is built once; placeWith() positions all parts at once. */
class Prop(parts: List<Pair<ModelInstance, Matrix4>>) {
    private val locals: List<Matrix4> = parts.map { it.second }
    val instances: List<ModelInstance> = parts.map { it.first }

    fun place(x: Float, y: Float, z: Float, yaw: Float = 0f) {
        placeWith(Matrix4().setToTranslation(x, y, z).rotateRad(Vector3.Y, yaw))
    }

    fun placeWith(root: Matrix4) {
        for (i in instances.indices) instances[i].transform.set(root).mul(locals[i])
    }
}

class PropBuilder {
    internal val parts = ArrayList<Pair<ModelInstance, Matrix4>>()

    fun add(m: Model, x: Float, y: Float, z: Float, yaw: Float = 0f) {
        parts.add(ModelInstance(m) to Matrix4().setToTranslation(x, y, z).rotateRad(Vector3.Y, yaw))
    }
}

fun buildProp(build: PropBuilder.() -> Unit): Prop = Prop(PropBuilder().apply(build).parts)
