package com.example

import com.example.data.GameCatalog
import com.example.model.CaughtFish
import com.example.model.GameSaveState
import com.example.model.KitchenStep
import com.example.model.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasOver12DepthsAndOver30FishSpecies() {
        assertTrue("Expected > 12 depths", GameCatalog.depths.size > 12)
        assertTrue("Expected >= 30 fish species", GameCatalog.fishSpecies.size >= 30)
        assertEquals(0, GameCatalog.depths[0].rockCount)
        assertEquals(0, GameCatalog.depths[1].rockCount)
        assertTrue("Rocks must appear from depth 3 onwards", GameCatalog.depths[2].rockCount > 0)
    }

    @Test
    fun bucketStartsAtThreeAndPlayerStartsWithTwoUpgradeAttempts() {
        val initialSave = GameSaveState()
        assertEquals(1, initialSave.level)
        assertEquals(2, initialSave.upgradeAttempts)
        assertEquals(3, GameCatalog.getBucketCapacity(initialSave.upgradeLevels[UpgradeType.BUCKET_CAPACITY.name] ?: 1))
    }

    @Test
    fun kitchenPreparationDoublesFishValueCleanly() {
        val fish = CaughtFish(
            instanceId = "f1",
            speciesId = "sardine",
            weightKg = 0.5,
            lengthCm = 20.0,
            caughtDepthIndex = 0,
            baseValue = 100,
            completedKitchenSteps = 0
        )
        assertEquals(100, fish.currentValue)
        val prepared = fish.copy(completedKitchenSteps = KitchenStep.entries.size)
        assertTrue(prepared.isFullyPrepared)
        assertEquals(200, prepared.currentValue)
    }
}
