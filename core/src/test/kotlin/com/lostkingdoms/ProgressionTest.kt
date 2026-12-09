package com.lostkingdoms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {
    @Test
    fun craftingConsumesCostsAndAddsOutput() {
        val inventory = mutableMapOf("wood" to 4, "stone" to 1)
        assertTrue(Crafting.craft(inventory, Recipes.woodenAxe))
        assertEquals(mapOf("wood" to 2, "wooden_axe" to 1), inventory)
    }

    @Test
    fun craftingDoesNotChangeInventoryWhenCostsAreMissing() {
        val inventory = mutableMapOf("wood" to 1)
        assertFalse(Crafting.craft(inventory, Recipes.workbench))
        assertEquals(mapOf("wood" to 1), inventory)
    }

    @Test
    fun experienceAdvancesLevelAndAwardsSkillPoint() {
        val progress = ProgressionState()
        progress.addXp(100)
        assertEquals(2, progress.level)
        assertEquals(1, progress.skillPoints)
        assertEquals(0, progress.xp)
    }

    @Test
    fun buildingPlacementConsumesResourcesAndStoresPosition() {
        val inventory = mutableMapOf("wood" to 8, "stone" to 4)
        val buildings = mutableListOf<PlacedBuilding>()
        assertTrue(BuildingSystem.place(inventory, buildings, BuildingType.HOME, 3f, -2f))
        assertEquals(1, buildings.size)
        assertEquals(3f, buildings.single().x, 0f)
        assertEquals(-2f, buildings.single().z, 0f)
        assertTrue(inventory.isEmpty())
    }

    @Test
    fun buildingPlacementFailsWithoutResources() {
        val inventory = mutableMapOf("wood" to 7, "stone" to 4)
        val buildings = mutableListOf<PlacedBuilding>()
        assertFalse(BuildingSystem.place(inventory, buildings, BuildingType.HOME, 0f, 0f))
        assertTrue(buildings.isEmpty())
        assertEquals(mapOf("wood" to 7, "stone" to 4), inventory)
    }
}
