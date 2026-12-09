package com.lostkingdoms

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.ModelInstance
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class Res(val kind: String, val x: Float, val z: Float, var hits: Int, val prop: Prop) {
    val maxHits = hits
    var alive = true
}

class Island(val cx: Float, val cz: Float, val r: Float)

/** A circular obstacle. Resource-backed solids stop counting once the resource is gathered. */
class Solid(val x: Float, val z: Float, val r: Float, val res: Res?) {
    val alive: Boolean get() = res?.alive ?: true
}

class World {
    private val rnd = Random(42)  // fixed seed keeps resource indices stable for saves
    val inv = HashMap<String, Int>()
    var quest = 0
    val progression = ProgressionState()
    val buildings = ArrayList<PlacedBuilding>()
    val npcs = listOf(Npcs.lyra) + Npcs.village
    val dialogue = DialogueState()
    val sideQuests = QuestLog()
    val resources = ArrayList<Res>()
    private val statics = ArrayList<Prop>()
    private var cache: List<ModelInstance>? = null
    private val goals = listOf("wood" to 5, "stone" to 3)
    private val islands = listOf(Island(0f, 0f, 66f), Island(100f, 0f, 22f))
    val solids = ArrayList<Solid>()

    init {
        val grass = Color.valueOf("6CAE4F"); val sand = Color.valueOf("E8D5A0"); val sea = Color.valueOf("3A8FC7")
        val desert = Color.valueOf("E6C77A"); val plank = Color.valueOf("9A7048")
        statics += buildProp { add(Parts.cylinder(60f, 0.4f, grass), 0f, 0.2f, 0f) }
        statics += buildProp { add(Parts.cylinder(66f, 0.3f, sand), 0f, 0.15f, 0f) }
        statics += buildProp { add(Parts.cylinder(22f, 0.4f, desert), 100f, 0.2f, 0f) }
        statics += buildProp { add(Parts.box(24f, 0.3f, 2.2f, plank), 70f, 0.15f, 0f) }
        statics += buildProp { add(Parts.box(1200f, 0.2f, 1200f, sea), 0f, -0.3f, 0f) }

        val trunk = Color.valueOf("7A4F2A"); val leaf = Color.valueOf("2F8A3A"); val stone = Color.valueOf("8A8F96")
        repeat(40) {
            val (x, z) = spot(10f, 52f)
            val p = buildProp {
                add(Parts.cylinder(0.35f, 3f, trunk), 0f, 1.5f, 0f)
                add(Parts.ball(1.8f, 2.2f, 1.8f, leaf), 0f, 4f, 0f)
            }
            p.place(x, 0f, z)
            Res("wood", x, z, 3, p).also { resources += it; solids += Solid(x, z, 1.1f, it) }
        }
        repeat(20) {
            val (x, z) = spot(10f, 52f)
            val p = buildProp { add(Parts.ball(0.9f, 0.6f, 0.8f, stone), 0f, 0.4f, 0f) }
            p.place(x, 0f, z)
            Res("stone", x, z, 3, p).also { resources += it; solids += Solid(x, z, 1.3f, it) }
        }
        repeat(8) {
            val a = rnd.nextFloat() * 6.2832f
            val d = 4f + rnd.nextFloat() * 13f
            val x = 100f + cos(a) * d
            val z = sin(a) * d
            val p = buildProp { add(Parts.ball(0.9f, 0.9f, 0.9f, stone), 0f, 0.5f, 0f) }
            p.place(x, 0f, z)
            Res("stone", x, z, 3, p).also { resources += it; solids += Solid(x, z, 1.3f, it) }
        }

        val wall = Color.valueOf("C9A46A"); val roof = Color.valueOf("B5523B"); val door = Color.valueOf("4A2E1A")
        for ((x, z) in listOf(4f to 30f, 12f to 30f, -18f to 20f)) {
            val p = buildProp {
                add(Parts.box(2.4f, 1.6f, 2.4f, wall), 0f, 0.8f, 0f)
                add(Parts.cone(2.1f, 1.2f, roof), 0f, 2.2f, 0f, yaw = 0.785f)
                add(Parts.box(0.5f, 0.9f, 0.06f, door), 0f, 0.45f, 1.22f)
            }
            p.place(x, 0f, z)
            statics += p
            solids += Solid(x, z, 2.0f, null)
        }
        val lyra = Characters.lyra()
        lyra.place(4f, 0f, -4f)
        statics += lyra
        solids += Solid(4f, -4f, 0.8f, null)

        val villageColors = mapOf(
            NpcId.DARIUS to (Color.valueOf("5B3A29") to Color.valueOf("A9B1BA")),
            NpcId.ELDEN to (Color.valueOf("6B4A2C") to Color.valueOf("D9A441")),
            NpcId.MIRA to (Color.valueOf("3E9B6A") to Color.valueOf("E8D9B0")),
            NpcId.THORIN to (Color.valueOf("7A2F2F") to Color.valueOf("A9B1BA"))
        )
        for (npc in Npcs.village) {
            val colors = villageColors.getValue(npc.id)
            val prop = Characters.villager(colors.first, colors.second)
            prop.place(npc.x, 0f, npc.z)
            statics += prop
            solids += Solid(npc.x, npc.z, 0.8f, null)
        }
    }

    private fun spot(minR: Float, maxR: Float): Pair<Float, Float> {
        while (true) {
            val a = rnd.nextFloat() * 6.2832f
            val d = minR + rnd.nextFloat() * (maxR - minR)
            val x = cos(a) * d
            val z = sin(a) * d
            val dz = z - 24f
            if (sqrt(x * x + dz * dz) > 20f) return x to z
        }
    }

    /** True where the player can walk: the islands and the stone bridge between them. */
    fun isLand(x: Float, z: Float): Boolean {
        for (i in islands) {
            val dx = x - i.cx
            val dz = z - i.cz
            if (dx * dx + dz * dz < i.r * i.r) return true
        }
        return x > 58f && x < 82f && abs(z) < 1.2f
    }

    fun questCount() = goals.size

    /** Pushes (x, z) out of every solid so the player cannot pass through trees, rocks, houses or Lyra. */
    fun resolve(px: Float, pz: Float): Pair<Float, Float> {
        var x = px
        var z = pz
        for (s in solids) {
            if (!s.alive) continue
            val p = Geometry.pushOut(x, z, s.x, s.z, s.r)
            x = p.first
            z = p.second
        }
        return x to z
    }

    fun count(kind: String) = inv[kind] ?: 0

    fun craft(recipeId: String): Boolean {
        val recipe = Recipes.all.firstOrNull { it.id == recipeId } ?: return false
        val crafted = Crafting.craft(inv, recipe)
        if (crafted) progression.addXp(5)
        return crafted
    }

    fun build(type: BuildingType, x: Float, z: Float): Boolean {
        if (!isLand(x, z)) return false
        val placed = BuildingSystem.place(inv, buildings, type, x, z)
        if (placed) progression.addXp(20)
        return placed
    }

    fun acceptSideQuest(id: String): Boolean {
        val quest = SideQuests.all.firstOrNull { it.id == id } ?: return false
        return sideQuests.accept(quest)
    }

    fun completeSideQuest(id: String): Boolean {
        val quest = SideQuests.all.firstOrNull { it.id == id } ?: return false
        return sideQuests.complete(quest, inv, progression)
    }

    fun ar(kind: String): String = when (kind) {
        "wood" -> "خشب"
        "stone" -> "حجر"
        else -> kind
    }

    fun questText(): String =
        if (quest < goals.size) "${ar(goals[quest].first)} ${count(goals[quest].first)}/${goals[quest].second}"
        else "أنهيت الجزيرة الأولى"

    fun removeAt(i: Int) {
        resources[i].alive = false
        cache = null
    }

    fun setHits(i: Int, h: Int) {
        resources[i].hits = h
    }

    /** Gathers the nearest resource in reach. Returns a short Arabic message for the HUD. */
    fun interact(px: Float, pz: Float): String {
        val npc = npcs.minByOrNull { distance(it.x, it.z, px, pz) }
        val npcDistance = npc?.let { distance(it.x, it.z, px, pz) } ?: Float.MAX_VALUE
        var best: Res? = null
        var bd = Float.MAX_VALUE
        for (r in resources) {
            if (!r.alive) continue
            val dx = r.x - px
            val dz = r.z - pz
            val d = sqrt(dx * dx + dz * dz)
            if (d < bd) { bd = d; best = r }
        }
        if (npc != null && npcDistance <= 3.2f && npcDistance <= bd) {
            val line = dialogue.next(npc)
            return "${line.speaker}: ${line.text}"
        }
        val r = best ?: return "لا يوجد شيء قريب"
        if (bd > 3.2f) return "اقترب أكثر"
        r.hits--
        if (r.hits > 0) return "استمر"
        removeAt(resources.indexOf(r))
        inv[r.kind] = count(r.kind) + 1
        progression.addXp(10)
        while (quest < goals.size && count(goals[quest].first) >= goals[quest].second) quest++
        return "+1 ${ar(r.kind)}"
    }

    private fun distance(ax: Float, az: Float, bx: Float, bz: Float): Float {
        val dx = ax - bx
        val dz = az - bz
        return sqrt(dx * dx + dz * dz)
    }

    fun instances(): List<ModelInstance> =
        cache ?: (statics.flatMap { it.instances } + resources.filter { it.alive }.flatMap { it.prop.instances })
            .also { cache = it }
}
