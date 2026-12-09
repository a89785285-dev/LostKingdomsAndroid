package com.lostkingdoms

/** Parsing for stored save values. Each function returns null when the text is malformed or out of range. */
object SaveFormat {
    const val LEGACY_VERSION = 2
    const val VERSION = 3

    fun isSupportedVersion(version: Int): Boolean = version == LEGACY_VERSION || version == VERSION

    fun requiresChecksum(version: Int): Boolean = version == VERSION

    data class Snapshot(
        val x: Float,
        val z: Float,
        val quest: Int,
        val inventory: Map<String, Int>,
        val removed: List<Int>,
        val hits: List<Pair<Int, Int>>
    )

    fun isValid(snapshot: Snapshot, resourceCount: Int, questCount: Int, isLand: (Float, Float) -> Boolean): Boolean {
        if (!snapshot.x.isFinite() || !snapshot.z.isFinite() || !isLand(snapshot.x, snapshot.z)) return false
        if (snapshot.quest !in 0..questCount) return false
        if (snapshot.inventory.any { it.key.isBlank() || it.value !in 0..99999 }) return false
        if (snapshot.removed.any { it !in 0 until resourceCount } || snapshot.removed.toSet().size != snapshot.removed.size) return false
        if (snapshot.hits.any { (i, h) -> i !in 0 until resourceCount || h !in 1..99 || i in snapshot.removed }) return false
        return snapshot.hits.map { it.first }.toSet().size == snapshot.hits.size
    }

    fun parseInventory(s: String): Map<String, Int>? {
        val out = HashMap<String, Int>()
        for (part in s.split(';')) {
            if (part.isBlank()) continue
            val kv = part.split('=')
            if (kv.size != 2 || kv[0].isBlank()) return null
            if (out.containsKey(kv[0])) return null
            val v = kv[1].toIntOrNull() ?: return null
            if (v < 0 || v > 99999) return null
            out[kv[0]] = v
        }
        return out
    }

    fun parseIndexList(s: String, size: Int): List<Int>? {
        val out = ArrayList<Int>()
        for (part in s.split(',')) {
            if (part.isBlank()) continue
            val i = part.toIntOrNull() ?: return null
            if (i < 0 || i >= size) return null
            out.add(i)
        }
        return out
    }

    fun parseHits(s: String, size: Int): List<Pair<Int, Int>>? {
        val out = ArrayList<Pair<Int, Int>>()
        for (part in s.split(';')) {
            if (part.isBlank()) continue
            val kv = part.split('=')
            if (kv.size != 2) return null
            val i = kv[0].toIntOrNull() ?: return null
            val h = kv[1].toIntOrNull() ?: return null
            if (i < 0 || i >= size || h < 1 || h > 99) return null
            out.add(i to h)
        }
        return out
    }
}
