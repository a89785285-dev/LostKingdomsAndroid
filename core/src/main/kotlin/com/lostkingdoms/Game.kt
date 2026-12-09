package com.lostkingdoms

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.PerspectiveCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class LostKingdomsGame : ApplicationAdapter() {
    private lateinit var cam: PerspectiveCamera
    private lateinit var hud: OrthographicCamera
    private lateinit var env: Environment
    private lateinit var modelBatch: ModelBatch
    private lateinit var batch: SpriteBatch
    private lateinit var shapes: ShapeRenderer
    private lateinit var world: World
    private lateinit var player: Player

    private var yaw = 0f
    private var joyPointer = -1; private var joyCx = 0f; private var joyCy = 0f
    private var joyX = 0f; private var joyY = 0f
    private var camPointer = -1; private var lastX = 0f
    private var jumpPressed = false; private var actPressed = false
    private var msg = ""; private var msgTime = 0f; private var saveTimer = 0f

    private data class Controls(val actX: Float, val actY: Float, val jumpX: Float, val jumpY: Float, val radius: Float)

    private fun controls(w: Float, h: Float): Controls {
        val scale = (min(w, h) / 720f).coerceIn(0.75f, 1.25f)
        val radius = 50f * scale
        val x = w - 90f * scale
        return Controls(x, 90f * scale, x, 200f * scale, radius)
    }

    private val input = object : InputAdapter() {
        override fun touchDown(x: Int, y: Int, pointer: Int, button: Int): Boolean {
            val w = Gdx.graphics.width.toFloat()
            val h = Gdx.graphics.height.toFloat()
            val c = controls(w, h)
            // Android reports y from the top; HUD coordinates start at the bottom.
            val hudY = h - y
            when {
                near(x, hudY, c.actX, c.actY, c.radius + 5f) -> actPressed = true
                near(x, hudY, c.jumpX, c.jumpY, c.radius + 5f) -> jumpPressed = true
                x < w * 0.45f && joyPointer == -1 -> { joyPointer = pointer; joyCx = x.toFloat(); joyCy = y.toFloat() }
                camPointer == -1 -> { camPointer = pointer; lastX = x.toFloat() }
            }
            return true
        }

        override fun touchDragged(x: Int, y: Int, pointer: Int): Boolean {
            if (pointer == joyPointer) {
                joyX = ((x - joyCx) / 90f).coerceIn(-1f, 1f)
                joyY = ((y - joyCy) / 90f).coerceIn(-1f, 1f)
            }
            if (pointer == camPointer) {
                yaw -= (x - lastX) * 0.01f
                lastX = x.toFloat()
            }
            return true
        }

        override fun touchUp(x: Int, y: Int, pointer: Int, button: Int): Boolean {
            if (pointer == joyPointer) { joyPointer = -1; joyX = 0f; joyY = 0f }
            if (pointer == camPointer) camPointer = -1
            return true
        }
    }

    private fun near(x: Int, y: Float, cx: Float, cy: Float, radius: Float): Boolean {
        val dx = x - cx
        val dy = y - cy
        return dx * dx + dy * dy < radius * radius
    }

    override fun create() {
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        cam = PerspectiveCamera(55f, w, h).apply { near = 0.5f; far = 400f }
        hud = OrthographicCamera(w, h)
        env = Environment()
        env.set(ColorAttribute(ColorAttribute.AmbientLight, 0.5f, 0.5f, 0.55f, 1f))
        env.add(DirectionalLight().set(1f, 0.95f, 0.85f, -0.4f, -1f, -0.3f))
        modelBatch = ModelBatch()
        batch = SpriteBatch()
        shapes = ShapeRenderer()
        world = World()
        player = Player(world)
        Save.read(world, player)
        Gdx.input.inputProcessor = input
    }

    override fun render() {
        val dt = min(Gdx.graphics.deltaTime, 0.05f)
        if (actPressed) {
            msg = world.interact(player.x, player.z)
            msgTime = 1.5f
            actPressed = false
            // Resource hits, inventory and quest progress are important changes.
            Save.write(world, player)
        }
        player.update(dt, joyX, joyY, yaw, jumpPressed)
        jumpPressed = false
        msgTime = max(0f, msgTime - dt)

        val d = 9f
        val p = 0.42f
        cam.position.set(player.x + sin(yaw) * d * cos(p), 2.2f + sin(p) * d, player.z + cos(yaw) * d * cos(p))
        cam.lookAt(player.x, 2.2f, player.z)
        cam.update()

        Gdx.gl.glClearColor(0.62f, 0.83f, 0.93f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        modelBatch.begin(cam)
        modelBatch.render(world.instances(), env)
        modelBatch.render(player.instances, env)
        modelBatch.end()
        drawHud()

        saveTimer += dt
        if (saveTimer > 15f) { saveTimer = 0f; Save.write(world, player) }
    }

    private fun drawHud() {
        val w = Gdx.graphics.width.toFloat()
        val h = Gdx.graphics.height.toFloat()
        val c = controls(w, h)
        hud.update()
        shapes.projectionMatrix = hud.combined
        batch.projectionMatrix = hud.combined
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color(0f, 0f, 0f, 0.35f)
        shapes.circle(c.actX, c.actY, c.radius)
        shapes.circle(c.jumpX, c.jumpY, c.radius)
        if (joyPointer != -1) {
            val cx = joyCx
            val cy = h - joyCy
            shapes.color = Color(1f, 1f, 1f, 0.2f)
            shapes.circle(cx, cy, 90f)
            shapes.color = Color(1f, 1f, 1f, 0.6f)
            shapes.circle(cx + joyX * 90f, cy - joyY * 90f, 30f)
        }
        shapes.end()
        batch.begin()
        Text.draw(batch, "الخشب ${world.count("wood")}   الحجر ${world.count("stone")}", 20f, h - 40f)
        Text.draw(batch, "المستوى ${world.progression.level}   XP ${world.progression.xp}   الذهب ${world.progression.gold}", 20f, h - 80f)
        Text.draw(batch, "المهمة: ${world.questText()}", 20f, h - 120f)
        Text.draw(batch, "تفاعل", c.actX - 28f * (c.radius / 50f), c.actY - 18f * (c.radius / 50f))
        Text.draw(batch, "قفز", c.jumpX - 20f * (c.radius / 50f), c.jumpY - 18f * (c.radius / 50f))
        if (msgTime > 0f) Text.draw(batch, msg, w / 2 - 80f, h / 2 + 60f, 32)
        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        cam.viewportWidth = width.toFloat()
        cam.viewportHeight = height.toFloat()
        cam.update()
        hud.setToOrtho(false, width.toFloat(), height.toFloat())
    }

    override fun pause() = Save.write(world, player)

    override fun dispose() {
        Save.write(world, player)
        modelBatch.dispose()
        batch.dispose()
        shapes.dispose()
        Text.dispose()
        Parts.dispose()
    }
}
