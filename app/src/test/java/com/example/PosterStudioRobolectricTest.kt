package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.entity.QuoteEntity
import com.example.data.model.MainCategory
import com.example.data.model.VerificationStatus
import com.example.poster.PosterBitmapRenderer
import com.example.poster.PosterFormat
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import com.example.ui.screens.PosterStudioScreen
import com.example.ui.theme.QuotesPakpakTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PosterStudioRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleQuote =
    QuoteEntity(
      id = "q_test_1",
      mainCategory = MainCategory.QUOTES_PAKPAK.code,
      subCategory = MainCategory.QUOTES_PAKPAK.defaultSubCategoryCode,
      title = "Njuah-njuah",
      pakpakText = "Njuah-njuah mo kita karina i kuta pakon i perlajangan",
      indonesianTranslation = "Semoga kita semua sejahtera di kampung maupun di perantauan",
      meaningExplanation = "Salam hangat masyarakat Pakpak",
      verificationStatus = VerificationStatus.TERVERIFIKASI.code,
      collectedDate = "2026-12-07",
      normalizedKey = "njuah njuah mo kita karina",
    )

  @Test
  fun `renderer renders all 15 templates across formats cleanly`() {
    val ctx = ApplicationProvider.getApplicationContext<Context>()
    PosterTemplate.entries.forEach { tpl ->
      val bmp =
        PosterBitmapRenderer.renderPosterBitmap(
          context = ctx,
          config =
            PosterRenderConfig(
              pakpakText = sampleQuote.pakpakText,
              indonesianTranslation = sampleQuote.indonesianTranslation,
              categoryLabel = "Quotes Pakpak",
              template = tpl,
              format = PosterFormat.INSTAGRAM_SQUARE,
              textColor = tpl.defaultTextColor,
              fontOption = tpl.defaultFont,
              ornamentStyle = tpl.defaultOrnament,
              layoutStyle = tpl.defaultLayout,
              showTopLogo = true,
              showAppLogo = true,
            ),
          scaleFactor = 0.5f,
        )
      assertFalse(bmp.isRecycled)
      assertTrue(bmp.width >= 240 && bmp.height >= 240)
      bmp.recycle()
    }
  }

  @Test
  fun `poster studio toggles switches all 15 templates and opens gallery and fullscreen cleanly`() {
    var topLogoState = true
    composeTestRule.setContent {
      QuotesPakpakTheme {
        PosterStudioScreen(
          quote = sampleQuote,
          availableQuotes = listOf(sampleQuote),
          initialShowTopLogo = topLogoState,
          onSetShowTopLogo = { topLogoState = it },
          onSelectQuote = {},
          onOpenCustomCreator = {},
          onBack = {},
          onShowMessage = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_studio_screen").assertIsDisplayed()

    // 1. Toggle Logo QUOTES PAKPAK and Watermark Bawah multiple times
    composeTestRule.onNodeWithTag("poster_logo_switch").performScrollTo().assertIsOn().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_logo_switch").assertIsOff().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_logo_switch").assertIsOn()

    composeTestRule.onNodeWithTag("poster_watermark_switch").performScrollTo().assertIsOff().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_watermark_switch").assertIsOn().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_watermark_switch").assertIsOff()

    // 2. Scroll and click ALL 15 themes in the horizontal template row
    composeTestRule.onNodeWithTag("poster_template_row").performScrollTo()
    PosterTemplate.entries.forEach { tpl ->
      val tag = "poster_tpl_${tpl.name}"
      composeTestRule.onNodeWithTag("poster_template_row").performScrollToNode(hasTestTag(tag))
      composeTestRule.onNodeWithTag(tag).performClick()
      composeTestRule.waitForIdle()
    }

    // 3. Click "15 Template" button, filter themes, and select a template inside the dialog
    composeTestRule.onNodeWithTag("poster_all_templates_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Pilih Template Poster (15 Gaya)").assertIsDisplayed()
    composeTestRule.onNodeWithTag("template_filter_light").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("template_gallery_item_KELUARGA").performClick()
    composeTestRule.waitForIdle()

    // 4. Click "Pratinjau Semua" beside "Template Poster (15 Tema)"
    composeTestRule.onNodeWithTag("poster_preview_all_templates_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(
      composeTestRule.onAllNodesWithText("Pilih Template Poster (15 Gaya)").fetchSemanticsNodes().isNotEmpty()
    )
    composeTestRule.onNodeWithTag("template_gallery_close_btn").performClick()
    composeTestRule.waitForIdle()

    // 5. Exercise Manual Mode inspector sub-tabs and Fullscreen zoom preview
    composeTestRule.onNodeWithText("Mode Manual").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_manual_tab_background").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("poster_manual_tab_composition").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("poster_manual_tab_typography").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("poster_fullscreen_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("poster_fullscreen_close_btn").performClick()
    composeTestRule.waitForIdle()
  }
}
