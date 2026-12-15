package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.notifications.QuotesNotificationHelper
import com.example.ui.QuotesPakpakApp

class MainActivity : ComponentActivity() {
  private var pendingQuoteId by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    pendingQuoteId =
      if (savedInstanceState != null) {
        savedInstanceState.getString(STATE_PENDING_QUOTE_ID)
      } else {
        intent?.getStringExtra(QuotesNotificationHelper.EXTRA_QUOTE_ID)
      }

    setContent {
      androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
          QuotesNotificationHelper.ensureChannels(applicationContext)
        }
      }
      QuotesPakpakApp(
        initialQuoteId = pendingQuoteId,
        onConsumePendingQuoteId = { pendingQuoteId = null },
      )
    }
  }

  override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString(STATE_PENDING_QUOTE_ID, pendingQuoteId)
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val incomingQuoteId = intent.getStringExtra(QuotesNotificationHelper.EXTRA_QUOTE_ID)
    if (!incomingQuoteId.isNullOrBlank()) {
      pendingQuoteId = incomingQuoteId
    }
  }

  override fun onDestroy() {
    if (isFinishing) {
      com.example.ads.AdConfig.nativeAdPool.destroyAll()
    }
    super.onDestroy()
  }


  companion object {
    private const val STATE_PENDING_QUOTE_ID = "state_pending_quote_id"
  }
}

