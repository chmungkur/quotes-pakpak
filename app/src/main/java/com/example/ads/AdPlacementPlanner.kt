package com.example.ads

import kotlin.math.min
import kotlin.random.Random

/**
 * Computes AdMob-compliant native ad insertion slots inside Category and Subcategory lists.
 *
 * Placement strategy:
 * - Never places ads on empty lists (itemCount == 0).
 * - Displays at most 1 native ad per category or subcategory list (MAX_ADS_PER_LIST = 1).
 * - For lists with >= 3 items, that single native ad appears at a randomized position
 *   after item 3..8 (clamped to min(8, itemCount) when list size is 3..7).
 * - For compact subcategories with 1..2 items, places 1 ad after the last item so every
 *   populated subcategory still displays a single non-intrusive native ad below content.
 */
object AdPlacementPlanner {

  const val MIN_FIRST_AFTER_ITEM = 3
  const val MAX_FIRST_AFTER_ITEM = 8
  const val MIN_REPEAT_GAP = 5
  const val MAX_REPEAT_GAP = 8
  const val MAX_ADS_PER_LIST = 1

  /**
   * Returns an ordered map of 0-based content index -> 0-based ad slot ordinal.
   * When item index `i` matches a key in the returned map, the ad card should render
   * immediately below item `i`.
   */
  fun computeNativeSlots(
    itemCount: Int,
    seed: Long,
    maxAds: Int = MAX_ADS_PER_LIST,
  ): Map<Int, Int> {
    if (itemCount <= 0 || maxAds <= 0) return emptyMap()

    if (itemCount < MIN_FIRST_AFTER_ITEM) {
      return mapOf((itemCount - 1) to 0)
    }

    val rng = Random(seed)
    val upperBound = min(MAX_FIRST_AFTER_ITEM, itemCount)
    val span = (upperBound - MIN_FIRST_AFTER_ITEM) + 1
    val firstAfterItem = MIN_FIRST_AFTER_ITEM + rng.nextInt(span)

    val result = linkedMapOf<Int, Int>()
    var currentAfterItem = firstAfterItem
    var slotOrdinal = 0

    while (currentAfterItem <= itemCount && slotOrdinal < maxAds) {
      result[currentAfterItem - 1] = slotOrdinal
      slotOrdinal++
      val nextGap = MIN_REPEAT_GAP + rng.nextInt((MAX_REPEAT_GAP - MIN_REPEAT_GAP) + 1)
      currentAfterItem += nextGap
    }

    return result
  }

  /**
   * Selects a rotating creative index from [poolSize] so consecutive slots and repeated visits
   * display different native ad creatives when multiple creatives are available.
   */
  fun selectRotatingAdIndex(
    poolSize: Int,
    slotKeyHash: Int,
    slotOrdinal: Int,
    rotationCursor: Int,
  ): Int {
    if (poolSize <= 1) return 0
    val raw = rotationCursor + slotOrdinal + (slotKeyHash and 0x7fffffff)
    return ((raw % poolSize) + poolSize) % poolSize
  }
}
