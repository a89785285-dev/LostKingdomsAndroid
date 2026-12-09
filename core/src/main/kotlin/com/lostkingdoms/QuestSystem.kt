package com.lostkingdoms

enum class QuestStatus { AVAILABLE, ACTIVE, COMPLETED }

data class SideQuest(
    val id: String,
    val title: String,
    val giver: NpcId,
    val requirements: Map<String, Int>,
    val rewardGold: Int,
    val rewardXp: Int
)

object SideQuests {
    val workshopMaterials = SideQuest(
        id = "workshop_materials",
        title = "مواد الورشة",
        giver = NpcId.DARIUS,
        requirements = mapOf("wood" to 4, "stone" to 2),
        rewardGold = 12,
        rewardXp = 30
    )

    val firstTrade = SideQuest(
        id = "first_trade",
        title = "أول تجارة",
        giver = NpcId.ELDEN,
        requirements = mapOf("wood" to 2),
        rewardGold = 8,
        rewardXp = 20
    )

    val all = listOf(workshopMaterials, firstTrade)
}

class QuestLog {
    private val statuses = HashMap<String, QuestStatus>()

    fun status(quest: SideQuest): QuestStatus = statuses[quest.id] ?: QuestStatus.AVAILABLE

    fun accept(quest: SideQuest): Boolean {
        if (status(quest) != QuestStatus.AVAILABLE) return false
        statuses[quest.id] = QuestStatus.ACTIVE
        return true
    }

    fun canComplete(quest: SideQuest, inventory: Map<String, Int>): Boolean =
        status(quest) == QuestStatus.ACTIVE && quest.requirements.all { (kind, amount) ->
            (inventory[kind] ?: 0) >= amount
        }

    fun complete(quest: SideQuest, inventory: MutableMap<String, Int>, progression: ProgressionState): Boolean {
        if (!canComplete(quest, inventory)) return false
        quest.requirements.forEach { (kind, amount) ->
            val remaining = (inventory[kind] ?: 0) - amount
            if (remaining == 0) inventory.remove(kind) else inventory[kind] = remaining
        }
        progression.gold += quest.rewardGold
        progression.addXp(quest.rewardXp)
        statuses[quest.id] = QuestStatus.COMPLETED
        return true
    }
}
