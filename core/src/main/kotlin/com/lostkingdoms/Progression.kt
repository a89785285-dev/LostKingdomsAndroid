package com.lostkingdoms

/** Core progression data for phase one. Rendering and movement remain outside these rules. */
class ProgressionState(
    var gold: Int = 0,
    var xp: Int = 0,
    var level: Int = 1,
    var skillPoints: Int = 0
) {
    fun addXp(amount: Int) {
        if (amount <= 0) return
        xp += amount
        while (xp >= xpForNextLevel()) {
            xp -= xpForNextLevel()
            level++
            skillPoints++
        }
    }

    private fun xpForNextLevel(): Int = 100 + (level - 1) * 50
}

data class Recipe(
    val id: String,
    val output: String,
    val outputAmount: Int,
    val costs: Map<String, Int>
)

object Recipes {
    val woodenAxe = Recipe("wooden_axe", "wooden_axe", 1, mapOf("wood" to 2, "stone" to 1))
    val pickaxe = Recipe("pickaxe", "pickaxe", 1, mapOf("wood" to 2, "iron" to 3))
    val chest = Recipe("chest", "chest", 1, mapOf("wood" to 4))
    val workbench = Recipe("workbench", "workbench", 1, mapOf("wood" to 4, "stone" to 2))
    val bed = Recipe("bed", "bed", 1, mapOf("wood" to 3, "fiber" to 2))
    val fence = Recipe("fence", "fence", 2, mapOf("wood" to 2))

    val all = listOf(woodenAxe, pickaxe, chest, workbench, bed, fence)
}

object Crafting {
    fun canCraft(inventory: Map<String, Int>, recipe: Recipe): Boolean =
        recipe.costs.all { (kind, amount) -> (inventory[kind] ?: 0) >= amount }

    fun craft(inventory: MutableMap<String, Int>, recipe: Recipe): Boolean {
        if (!canCraft(inventory, recipe)) return false
        recipe.costs.forEach { (kind, amount) ->
            val remaining = (inventory[kind] ?: 0) - amount
            if (remaining == 0) inventory.remove(kind) else inventory[kind] = remaining
        }
        inventory[recipe.output] = (inventory[recipe.output] ?: 0) + recipe.outputAmount
        return true
    }
}

enum class BuildingType(val id: String, val costs: Map<String, Int>) {
    HOME("home", mapOf("wood" to 8, "stone" to 4)),
    STORAGE("storage", mapOf("wood" to 6)),
    FARM("farm", mapOf("wood" to 4, "stone" to 2)),
    WORKSHOP("workshop", mapOf("wood" to 6, "stone" to 4)),
    SHOP("shop", mapOf("wood" to 10, "stone" to 8))
}

data class PlacedBuilding(val type: BuildingType, val x: Float, val z: Float)

object BuildingSystem {
    fun canBuild(inventory: Map<String, Int>, type: BuildingType): Boolean =
        type.costs.all { (kind, amount) -> (inventory[kind] ?: 0) >= amount }

    fun place(
        inventory: MutableMap<String, Int>,
        buildings: MutableList<PlacedBuilding>,
        type: BuildingType,
        x: Float,
        z: Float
    ): Boolean {
        if (!canBuild(inventory, type)) return false
        type.costs.forEach { (kind, amount) ->
            val remaining = (inventory[kind] ?: 0) - amount
            if (remaining == 0) inventory.remove(kind) else inventory[kind] = remaining
        }
        buildings += PlacedBuilding(type, x, z)
        return true
    }
}
