package com.example

import com.example.ads.AdPlacementPlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPlacementPlannerTest {

  @Test
  fun `empty lists receive zero native ad slots`() {
    assertTrue(AdPlacementPlanner.computeNativeSlots(0, seed = 42L).isEmpty())
  }

  @Test
  fun `short subcategories with 1 to 2 items still display 1 native ad after last item`() {
    assertEquals(mapOf(0 to 0), AdPlacementPlanner.computeNativeSlots(1, seed = 100L))
    assertEquals(mapOf(1 to 0), AdPlacementPlanner.computeNativeSlots(2, seed = 100L))
  }

  @Test
  fun `long lists receive strictly 1 native ad slot randomized after 3rd to 8th item`() {
    assertEquals(1, AdPlacementPlanner.MAX_ADS_PER_LIST)
    val firstPositions = mutableSetOf<Int>()
    for (seed in 1L..200L) {
      val slots = AdPlacementPlanner.computeNativeSlots(itemCount = 50, seed = seed)
      assertEquals("Expected strictly 1 native ad per list, got ${slots.size}", 1, slots.size)
      val firstZeroBasedIndex = slots.keys.first()
      val afterItemCount = firstZeroBasedIndex + 1
      assertTrue(
        "Expected first ad after item 3..8, got $afterItemCount",
        afterItemCount in 3..8,
      )
      firstPositions.add(afterItemCount)
    }
    // Verify randomness spans multiple distinct positions across 3..8
    assertTrue("Expected randomized distribution across 3..8, got $firstPositions", firstPositions.size >= 4)
  }

  @Test
  fun `medium lists of 4 items (Umpama and Pantun main tabs) place ad after 3rd or 4th item`() {
    val positions = mutableSetOf<Int>()
    for (seed in 1L..50L) {
      val slots = AdPlacementPlanner.computeNativeSlots(itemCount = 4, seed = seed)
      assertEquals(1, slots.size)
      val afterItem = slots.keys.first() + 1
      assertTrue(afterItem in 3..4)
      positions.add(afterItem)
    }
    assertEquals(setOf(3, 4), positions)
  }

  @Test
  fun `rotating creative index alternates across slots and visits without sticking`() {
    val poolSize = 3
    val slot0 = AdPlacementPlanner.selectRotatingAdIndex(poolSize, "cat_QUOTES".hashCode(), 0, 0)
    val slot1 = AdPlacementPlanner.selectRotatingAdIndex(poolSize, "cat_QUOTES".hashCode(), 1, 0)
    val slot2 = AdPlacementPlanner.selectRotatingAdIndex(poolSize, "cat_QUOTES".hashCode(), 2, 0)
    assertEquals(setOf(0, 1, 2), setOf(slot0, slot1, slot2))

    val nextVisitSlot0 = AdPlacementPlanner.selectRotatingAdIndex(poolSize, "cat_QUOTES".hashCode() + 31, 0, 1)
    assertTrue(nextVisitSlot0 != slot0 || poolSize == 1)
  }
}
