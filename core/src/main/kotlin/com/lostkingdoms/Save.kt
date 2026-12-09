package com.lostkingdoms

import com.badlogic.gdx.Gdx
import java.security.MessageDigest

/** Saves progress. Reading validates every field; a corrupt or unknown save is ignored, never crashes. */
object Save {
    private const val NAME = "lostkingdoms"

    fun write(world: World, player: Player) {
        val p = Gdx.app.getPreferences(NAME)
        val inv = world.inv.entries.sortedBy { it.key }.joinToString(";") { "${it.key}=${it.value}" }
        val removed = world.resources.indices.filter { !world.resources[it].alive }.joinToString(",")
        val hits = world.resources.indices
            .filter { world.resources[it].alive && world.resources[it].hits < world.resources[it].maxHits }
            .joinToString(";") { "$it=${world.resources[it].hits}" }
        val payload = payload(SaveFormat.VERSION, player.x, player.z, world.quest, inv, removed, hits)
        p.putInteger("v", SaveFormat.VERSION)
        p.putFloat("x", player.x)
        p.putFloat("z", player.z)
        p.putInteger("quest", world.quest)
        p.putString("inv", inv)
        p.putString("removed", removed)
        p.putString("hits", hits)
        p.putString("sha256", sha256(payload))
        p.flush()
    }

    fun read(world: World, player: Player) {
        try {
            val p = Gdx.app.getPreferences(NAME)
            if (!p.contains("quest")) return
            val version = p.getInteger("v", 0)
            if (!SaveFormat.isSupportedVersion(version)) return reject("version")
            val x = p.getFloat("x")
            val z = p.getFloat("z")
            val quest = p.getInteger("quest")
            val inv = SaveFormat.parseInventory(p.getString("inv")) ?: return reject("inventory")
            val removed = SaveFormat.parseIndexList(p.getString("removed"), world.resources.size) ?: return reject("removed")
            val hits = SaveFormat.parseHits(p.getString("hits"), world.resources.size) ?: return reject("hits")
            val snapshot = SaveFormat.Snapshot(x, z, quest, inv, removed, hits)
            if (!SaveFormat.isValid(snapshot, world.resources.size, world.questCount(), world::isLand)) return reject("state")
            val invText = p.getString("inv")
            val removedText = p.getString("removed")
            val hitsText = p.getString("hits")
            val checksum = p.getString("sha256", "")
            if (SaveFormat.requiresChecksum(version) && checksum.isBlank()) return reject("checksum")
            if (checksum.isNotEmpty() && checksum != sha256(payload(version, x, z, quest, invText, removedText, hitsText))) {
                return reject("checksum")
            }
            player.setPos(x, z)
            world.quest = quest
            world.inv.clear()
            world.inv.putAll(inv)
            removed.forEach { world.removeAt(it) }
            hits.forEach { (i, h) -> world.setHits(i, h) }
        } catch (e: Exception) {
            reject("exception: ${e.message}")
        }
    }

    private fun reject(what: String) {
        Gdx.app.error("LostKingdoms", "Ignoring save, invalid $what")
    }

    private fun payload(version: Int, x: Float, z: Float, quest: Int, inv: String, removed: String, hits: String) =
        "$version|$x|$z|$quest|$inv|$removed|$hits"

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
