package com.example.ads

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Non-intrusive Adaptive Banner Ad placed cleanly below reading or discovery content,
 * lifecycle-aware (`resume`/`pause`) for accurate AdMob impression counting and auto-rotation.
 */
@Composable
fun PakpakBannerAdSlot(
  adSlotKey: String = "default_banner",
  modifier: Modifier = Modifier,
) {
  val unitId = AdConfig.bannerUnitId
  if (unitId.isBlank()) return

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val isSdkInitialized by AdConfig.isSdkInitialized.collectAsStateWithLifecycle()

  BoxWithConstraints(modifier = modifier.fillMaxWidth().testTag("ad_banner_$adSlotKey")) {
    val availableWidthDp = maxWidth.value.toInt().coerceAtLeast(300)
    val adaptiveSize =
      remember(context, availableWidthDp) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, availableWidthDp)
      }
    var isLoaded by
      remember(adSlotKey, unitId, adaptiveSize, isSdkInitialized) { mutableStateOf(false) }

    val adView =
      remember(adSlotKey, unitId, adaptiveSize, isSdkInitialized) {
        if (!isSdkInitialized || !AdConfig.canRequestAds(context)) {
          null
        } else {
          runCatching {
            AdView(context).apply {
              setAdSize(adaptiveSize)
              adUnitId = unitId
              adListener =
                object : AdListener() {
                  override fun onAdLoaded() {
                    isLoaded = true
                  }

                  override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoaded = false
                    if (AdConfig.isTestMode) {
                      Log.w(
                        "PakpakBannerAdSlot",
                        "Banner failed ($adSlotKey): ${error.code} ${error.message}",
                      )
                    }
                  }
                }
              loadAd(AdRequest.Builder().build())
            }
          }.getOrNull()
        }
      }

    DisposableEffect(lifecycleOwner, adView) {
      if (adView == null) {
        onDispose {}
      } else {
        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
            Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
            else -> Unit
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
          lifecycleOwner.lifecycle.removeObserver(observer)
          runCatching { adView.destroy() }
        }
      }
    }

    val bannerHeightDp = adaptiveSize.height.coerceAtLeast(50).dp
    val showBannerChrome = adView != null && (isLoaded || AdConfig.isTestMode)

    if (adView != null) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .then(if (showBannerChrome) Modifier else Modifier.height(1.dp).alpha(0f)),
        shape = RoundedCornerShape(14.dp),
        color =
          if (showBannerChrome) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
          else Color.Transparent,
        border =
          if (showBannerChrome) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          else null,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .then(if (showBannerChrome) Modifier.padding(vertical = 6.dp, horizontal = 8.dp) else Modifier),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          if (showBannerChrome && !isLoaded) {
            Text(
              text = "Slot Iklan Uji AdMob (Banner)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(vertical = 8.dp),
            )
          }
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AndroidView(
              factory = {
                (adView.parent as? ViewGroup)?.removeView(adView)
                adView
              },
              modifier =
                Modifier.fillMaxWidth()
                  .height(if (isLoaded) bannerHeightDp else 1.dp),
            )
          }
        }
      }
    } else {
      Spacer(modifier = Modifier.fillMaxWidth().height(0.dp))
    }
  }
}

/**
 * Policy-compliant Native Ad card backed by [AdConfig.nativeAdPool] so different creatives
 * alternate across categories, subcategories, and scroll slots with proper asset binding.
 */
@Composable
fun PakpakNativeAdCard(
  slotKey: String,
  slotOrdinal: Int = 0,
  visitEpoch: Int = 0,
  modifier: Modifier = Modifier,
) {
  val unitId = AdConfig.nativeUnitId
  if (unitId.isBlank()) return

  val context = LocalContext.current
  val poolRevision by AdConfig.nativeAdPool.poolRevision.collectAsStateWithLifecycle()

  LaunchedEffect(slotKey, visitEpoch) {
    AdConfig.ensureNativePoolWarmed(context)
  }

  val nativeAd =
    remember(slotKey, slotOrdinal, visitEpoch, poolRevision) {
      AdConfig.nativeAdPool.acquireForSlot(
        slotKey = slotKey,
        slotOrdinal = slotOrdinal,
        visitEpoch = visitEpoch,
      )
    }

  if (nativeAd == null) return

  val lifecycleOwner = LocalLifecycleOwner.current
  val hostView = LocalView.current
  var hasRecordedVisible by remember(nativeAd) { mutableStateOf(false) }

  DisposableEffect(slotKey, slotOrdinal, visitEpoch, nativeAd) {
    onDispose {
      AdConfig.nativeAdPool.releaseForSlot(
        slotKey = slotKey,
        slotOrdinal = slotOrdinal,
        visitEpoch = visitEpoch,
      )
    }
  }

  val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
  val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
  val advertiserColor = MaterialTheme.colorScheme.secondary.toArgb()
  val accentColor = MaterialTheme.colorScheme.primary.toArgb()
  val onAccentColor = MaterialTheme.colorScheme.onPrimary.toArgb()

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("native_ad_card_${slotKey}_$slotOrdinal")
      .onGloballyPositioned { coordinates ->
        if (!hasRecordedVisible &&
          lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        ) {
          val bounds = coordinates.boundsInWindow()
          val rootView = hostView.rootView
          val rootLocation = IntArray(2)
          rootView.getLocationInWindow(rootLocation)

          val left = maxOf(bounds.left, rootLocation[0].toFloat())
          val top = maxOf(bounds.top, rootLocation[1].toFloat())
          val right = minOf(bounds.right, (rootLocation[0] + rootView.width).toFloat())
          val bottom = minOf(bounds.bottom, (rootLocation[1] + rootView.height).toFloat())

          val totalArea = bounds.width * bounds.height
          val visibleArea =
            (right - left).coerceAtLeast(0f) * (bottom - top).coerceAtLeast(0f)

          if (totalArea > 0f && visibleArea / totalArea >= 0.5f) {
            hasRecordedVisible = true
            AdConfig.nativeAdPool.markImpressionAndMaybeReplenish(context, nativeAd)
          }
        }
      },
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = if (AdConfig.isTestMode) "IKLAN UJI ADMOB" else "IKLAN",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
        val advertiser = nativeAd.advertiser
        if (!advertiser.isNullOrBlank()) {
          Text(
            text = advertiser,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx ->
          NativeAdView(ctx).apply {
            val density = ctx.resources.displayMetrics.density
            val root =
              LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams =
                  ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                  )
              }

            val headerRow =
              LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 0, (24 * density).toInt(), 0)
                layoutParams =
                  LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                  )
              }

            val iconSizePx = (42 * density).toInt()
            val iconMarginPx = (10 * density).toInt()
            val iconImage =
              ImageView(ctx).apply {
                layoutParams =
                  LinearLayout.LayoutParams(iconSizePx, iconSizePx).apply {
                    marginEnd = iconMarginPx
                  }
                scaleType = ImageView.ScaleType.CENTER_CROP
              }

            val titleCol =
              LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams =
                  LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
              }

            val headlineTv =
              TextView(ctx).apply {
                textSize = 15f
                setTextColor(titleColor)
              }

            val advertiserTv =
              TextView(ctx).apply {
                textSize = 11.5f
                setTextColor(advertiserColor)
              }

            titleCol.addView(headlineTv)
            titleCol.addView(advertiserTv)
            headerRow.addView(iconImage)
            headerRow.addView(titleCol)

            val mediaHeightPx = (140 * density).toInt()
            val mediaContainer =
              MediaView(ctx).apply {
                layoutParams =
                  LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    mediaHeightPx,
                  ).apply {
                    topMargin = (8 * density).toInt()
                    bottomMargin = (6 * density).toInt()
                  }
              }

            val bodyTv =
              TextView(ctx).apply {
                textSize = 13f
                setTextColor(bodyColor)
                setPadding(0, (4 * density).toInt(), 0, (10 * density).toInt())
              }

            val ctaBtn =
              Button(ctx).apply {
                setBackgroundColor(accentColor)
                setTextColor(onAccentColor)
                gravity = Gravity.CENTER
                textSize = 12.5f
                minimumHeight = (48 * density).toInt()
              }

            root.addView(headerRow)
            root.addView(mediaContainer)
            root.addView(bodyTv)
            root.addView(ctaBtn)
            addView(root)

            this.iconView = iconImage
            this.headlineView = headlineTv
            this.advertiserView = advertiserTv
            this.mediaView = mediaContainer
            this.bodyView = bodyTv
            this.callToActionView = ctaBtn
          }
        },
        update = { adView ->
          val headlineTv = adView.headlineView as? TextView
          val advView = adView.advertiserView as? TextView
          val iconImg = adView.iconView as? ImageView
          val mv = adView.mediaView
          val bodyTv = adView.bodyView as? TextView
          val cta = adView.callToActionView as? Button

          headlineTv?.setTextColor(titleColor)
          advView?.setTextColor(advertiserColor)
          bodyTv?.setTextColor(bodyColor)
          cta?.setBackgroundColor(accentColor)
          cta?.setTextColor(onAccentColor)

          if (adView.tag !== nativeAd) {
            adView.tag = nativeAd
            headlineTv?.text = nativeAd.headline.orEmpty()
            if (nativeAd.advertiser.isNullOrBlank()) {
              advView?.visibility = View.GONE
            } else {
              advView?.visibility = View.VISIBLE
              advView?.text = nativeAd.advertiser
            }

            val iconDrawable = nativeAd.icon?.drawable
            if (iconDrawable == null) {
              iconImg?.visibility = View.GONE
            } else {
              iconImg?.visibility = View.VISIBLE
              iconImg?.setImageDrawable(iconDrawable)
            }

            val mc = nativeAd.mediaContent
            if (mc != null && (mc.hasVideoContent() || nativeAd.images.isNotEmpty())) {
              mv?.visibility = View.VISIBLE
              mv?.mediaContent = mc
            } else {
              mv?.visibility = View.GONE
            }

            if (nativeAd.body.isNullOrBlank()) {
              bodyTv?.visibility = View.GONE
            } else {
              bodyTv?.visibility = View.VISIBLE
              bodyTv?.text = nativeAd.body
            }

            if (nativeAd.callToAction.isNullOrBlank()) {
              cta?.visibility = View.GONE
            } else {
              cta?.visibility = View.VISIBLE
              cta?.text = nativeAd.callToAction
            }

            runCatching { adView.setNativeAd(nativeAd) }
          }
        },
        onRelease = { adView ->
          runCatching { adView.destroy() }
        },
      )
    }
  }
}
