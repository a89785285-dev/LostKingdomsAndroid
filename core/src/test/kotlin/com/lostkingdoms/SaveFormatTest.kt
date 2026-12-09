package com.lostkingdoms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SaveFormatTest {
    @Test
    fun parsesInventory() {
        assertEquals(mapOf("wood" to 3, "stone" to 1), SaveFormat.parseInventory("wood=3;stone=1"))
    }

    @Test
    fun rejectsCorruptInventory() {
        assertNull(SaveFormat.parseInventory("wood=x"))
        assertNull(SaveFormat.parseInventory("wood=-1"))
        assertNull(SaveFormat.parseInventory("wood"))
    }

    @Test
    fun rejectsDuplicateInventoryResourceNames() {
        assertNull(SaveFormat.parseInventory("wood=3;wood=4"))
    }

    @Test
    fun keepsLegacyVersionReadableButRequiresChecksumForNewVersion() {
        assertEquals(true, SaveFormat.isSupportedVersion(SaveFormat.LEGACY_VERSION))
        assertEquals(true, SaveFormat.isSupportedVersion(SaveFormat.VERSION))
        assertEquals(false, SaveFormat.requiresChecksum(SaveFormat.LEGACY_VERSION))
        assertEquals(true, SaveFormat.requiresChecksum(SaveFormat.VERSION))
    }

    @Test
    fun parsesIndexList() {
        assertEquals(listOf(1, 2), SaveFormat.parseIndexList("1,2", 5))
    }

    @Test
    fun rejectsOutOfRangeIndex() {
        assertNull(SaveFormat.parseIndexList("9", 5))
    }

    @Test
    fun parsesHitsAndRejectsZero() {
        assertEquals(listOf(3 to 2), SaveFormat.parseHits("3=2", 10))
        assertNull(SaveFormat.parseHits("3=0", 10))
    }
}
