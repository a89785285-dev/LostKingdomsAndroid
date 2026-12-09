package com.lostkingdoms

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveStateTest {
    private val valid = SaveFormat.Snapshot(
        x = 4f,
        z = -3f,
        quest = 1,
        inventory = mapOf("wood" to 5, "stone" to 3),
        removed = listOf(2, 7),
        hits = listOf(4 to 2)
    )

    @Test
    fun acceptsRestoredPositionInventoryResourcesAndQuest() {
        assertTrue(SaveFormat.isValid(valid, resourceCount = 10, questCount = 2) { x, z -> x.isFinite() && z.isFinite() })
    }

    @Test
    fun rejectsPositionOutsideLand() {
        val snapshot = valid.copy(x = 1000f, z = 1000f)
        assertFalse(SaveFormat.isValid(snapshot, 10, 2) { x, z -> x * x + z * z < 100f })
    }

    @Test
    fun rejectsInvalidInventoryAndQuest() {
        assertFalse(SaveFormat.isValid(valid.copy(inventory = mapOf("wood" to -1)), 10, 2) { _, _ -> true })
        assertFalse(SaveFormat.isValid(valid.copy(quest = 3), 10, 2) { _, _ -> true })
    }

    @Test
    fun rejectsDuplicateOrConflictingResourceEntries() {
        assertFalse(SaveFormat.isValid(valid.copy(removed = listOf(2, 2)), 10, 2) { _, _ -> true })
        assertFalse(SaveFormat.isValid(valid.copy(removed = listOf(2), hits = listOf(2 to 1)), 10, 2) { _, _ -> true })
        assertFalse(SaveFormat.isValid(valid.copy(hits = listOf(4 to 2, 4 to 1)), 10, 2) { _, _ -> true })
    }
}
