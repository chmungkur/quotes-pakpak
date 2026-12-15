package com.example

import com.example.ui.NavLabelFitPolicy
import com.example.ui.components.PakpakMotionSpec
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun reduceMotionScale_and_durationResolver_behaveCorrectly() {
    assertTrue(PakpakMotionSpec.isReduceMotionScale(0f))
    assertTrue(PakpakMotionSpec.isReduceMotionScale(0.005f))
    assertFalse(PakpakMotionSpec.isReduceMotionScale(1f))
    assertFalse(PakpakMotionSpec.isReduceMotionScale(0.5f))

    assertEquals(0, PakpakMotionSpec.resolveDuration(240, reduceMotion = true))
    assertEquals(240, PakpakMotionSpec.resolveDuration(240, reduceMotion = false))
    assertEquals(0, PakpakMotionSpec.resolveDuration(-50, reduceMotion = false))

    assertEquals(650L, PakpakMotionSpec.resolveFeedbackHoldMillis(1150L, reduceMotion = true))
    assertEquals(1150L, PakpakMotionSpec.resolveFeedbackHoldMillis(1150L, reduceMotion = false))
    assertEquals(0L, PakpakMotionSpec.resolveFeedbackHoldMillis(-100L, reduceMotion = false))
    assertTrue(PakpakMotionSpec.DIALOG_ENTER_MS in 100..250)
    assertTrue(PakpakMotionSpec.SHARE_FEEDBACK_HOLD_MS >= 900L)

    assertEquals(
      PakpakMotionSpec.SPLASH_HOLD_MS,
      PakpakMotionSpec.resolveSplashHoldMillis(reduceMotion = false),
    )
    assertEquals(
      PakpakMotionSpec.SPLASH_REDUCE_MOTION_HOLD_MS,
      PakpakMotionSpec.resolveSplashHoldMillis(reduceMotion = true),
    )
    assertTrue(PakpakMotionSpec.SPLASH_HOLD_MS in 1200L..2200L)
    assertTrue(PakpakMotionSpec.SPLASH_EXIT_MS in 240..450)
    assertEquals(
      PakpakMotionSpec.SPLASH_SHOWCASE_HOLD_MS,
      PakpakMotionSpec.resolveSplashShowcaseHoldMillis(reduceMotion = false, hasDeepLink = false),
    )
    assertEquals(
      PakpakMotionSpec.SPLASH_DEEP_LINK_HOLD_MS,
      PakpakMotionSpec.resolveSplashShowcaseHoldMillis(reduceMotion = false, hasDeepLink = true),
    )
    assertEquals(
      PakpakMotionSpec.SPLASH_REDUCE_MOTION_HOLD_MS,
      PakpakMotionSpec.resolveSplashShowcaseHoldMillis(reduceMotion = true, hasDeepLink = false),
    )
    assertTrue(PakpakMotionSpec.SPLASH_SHOWCASE_HOLD_MS in 2500L..4000L)
  }

  @Test
  fun navLabelFitPolicy_selectsLargestFittingStepAndClampsFallback() {
    val measured =
      listOf(
        listOf(100f, 110f, 90f, 95f, 175f), // 11.0sp (too wide for 155px)
        listOf(95f, 104f, 85f, 90f, 162f), // 10.5sp (still slightly too wide)
        listOf(88f, 98f, 80f, 84f, 151f), // 10.0sp (fits inside 155px!)
        listOf(82f, 92f, 75f, 79f, 140f),
      )

    assertEquals(2, NavLabelFitPolicy.selectFittingCandidateIndex(155f, measured))
    assertEquals(0, NavLabelFitPolicy.selectFittingCandidateIndex(200f, measured))
    assertEquals(3, NavLabelFitPolicy.selectFittingCandidateIndex(120f, measured))

    val scaledDown =
      NavLabelFitPolicy.computeFallbackFontSizeSp(
        baseFontSizeSp = 8f,
        maxAllowedWidthPx = 120f,
        widestLabelWidthPx = 150f,
      )
    assertTrue(scaledDown < 8f && scaledDown >= 6.5f)
    assertEquals(
      8f,
      NavLabelFitPolicy.computeFallbackFontSizeSp(
        baseFontSizeSp = 8f,
        maxAllowedWidthPx = 160f,
        widestLabelWidthPx = 150f,
      ),
      0.001f,
    )
  }
}
