package com.lostkingdoms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NpcQuestTest {
    @Test
    fun dialogueCyclesForTheSameNpc() {
        val state = DialogueState()
        val first = state.next(Npcs.darius)
        val second = state.next(Npcs.darius)
        assertEquals("داريوس", first.speaker)
        assertTrue(first.text != second.text)
    }

    @Test
    fun questCanBeAcceptedAndCompletedWithRewards() {
        val log = QuestLog()
        val inventory = mutableMapOf("wood" to 4, "stone" to 2)
        val progress = ProgressionState()
        assertTrue(log.accept(SideQuests.workshopMaterials))
        assertTrue(log.canComplete(SideQuests.workshopMaterials, inventory))
        assertTrue(log.complete(SideQuests.workshopMaterials, inventory, progress))
        assertEquals(QuestStatus.COMPLETED, log.status(SideQuests.workshopMaterials))
        assertEquals(12, progress.gold)
        assertEquals(30, progress.xp)
        assertTrue(inventory.isEmpty())
    }

    @Test
    fun questCannotBeCompletedBeforeAcceptanceOrWithoutMaterials() {
        val log = QuestLog()
        val inventory = mutableMapOf("wood" to 1)
        val progress = ProgressionState()
        assertFalse(log.complete(SideQuests.workshopMaterials, inventory, progress))
        assertTrue(log.accept(SideQuests.workshopMaterials))
        assertFalse(log.complete(SideQuests.workshopMaterials, inventory, progress))
        assertEquals(0, progress.gold)
    }
}
