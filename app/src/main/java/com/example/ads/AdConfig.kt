package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

object AdConfig {
  private val sdkInitialized = AtomicBoolean(false)
  private val consentInFlight = AtomicBoolean(false)
  private val mainHandler = Handler(Looper.getMainLooper())

  private val _isSdkInitialized = MutableStateFlow(false)
  val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

  private val _isPrivacyOptionsRequired = MutableStateFlow(false)
  val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

  val isTestMode: Boolean
    get() = BuildConfig.DEBUG

  val bannerUnitId: String
    get() = BuildConfig.ADMOB_BANNER_ID

  val nativeUnitId: String
    get() = BuildConfig.ADMOB_NATIVE_ID

  val nativeAdPool: PakpakNativeAdPool by lazy { PakpakNativeAdPool() }

  private fun hasConfiguredAdUnits(): Boolean =
    bannerUnitId.isNotBlank() || nativeUnitId.isNotBlank()

  private fun refreshPrivacyOptionsStatus(consentInfo: ConsentInformation) {
    _isPrivacyOptionsRequired.value =
      consentInfo.privacyOptionsRequirementStatus ==
        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
  }

  fun canRequestAds(context: Context): Boolean {
    return runCatching {
      UserMessagingPlatform.getConsentInformation(context.applicationContext).canRequestAds()
    }.getOrDefault(false)
  }

  /**
   * Coordinates Google User Messaging Platform (UMP) consent gathering when required and
   * initializes Google Mobile Ads SDK strictly after consent permits ad requests.
   */
  fun gatherConsentAndInitialize(activity: Activity?, context: Context) {
    if (!hasConfiguredAdUnits()) return
    val appCtx = context.applicationContext
    val consentInfo =
      runCatching { UserMessagingPlatform.getConsentInformation(appCtx) }.getOrNull()

    if (consentInfo != null) {
      refreshPrivacyOptionsStatus(consentInfo)
      if (consentInfo.canRequestAds()) {
        initializeMobileAdsIfNeeded(appCtx)
      }
    }

    if (
      consentInfo == null ||
        activity == null ||
        activity.isFinishing ||
        activity.isDestroyed ||
        !consentInFlight.compareAndSet(false, true)
    ) {
      return
    }

    mainHandler.post {
      try {
        val params = ConsentRequestParameters.Builder().build()
        consentInfo.requestConsentInfoUpdate(
          activity,
          params,
          {
            refreshPrivacyOptionsStatus(consentInfo)
            if (activity.isFinishing || activity.isDestroyed) {
              consentInFlight.set(false)
              return@requestConsentInfoUpdate
            }
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
              consentInFlight.set(false)
              if (formError != null && BuildConfig.DEBUG) {
                Log.w(
                  "AdConfig",
                  "UMP consent form notice (${formError.errorCode}): ${formError.message}",
                )
              }
              refreshPrivacyOptionsStatus(consentInfo)
              if (consentInfo.canRequestAds()) {
                initializeMobileAdsIfNeeded(appCtx)
              }
            }
          },
          { requestError ->
            consentInFlight.set(false)
            if (BuildConfig.DEBUG) {
              Log.w(
                "AdConfig",
                "UMP consent info update skipped (${requestError.errorCode}): ${requestError.message}",
              )
            }
            refreshPrivacyOptionsStatus(consentInfo)
            if (consentInfo.canRequestAds()) {
              initializeMobileAdsIfNeeded(appCtx)
            }
          },
        )
      } catch (t: Throwable) {
        consentInFlight.set(false)
        if (BuildConfig.DEBUG) {
          Log.w("AdConfig", "UMP consent flow skipped: ${t.message}")
        }
      }
    }
  }

  fun showPrivacyOptionsForm(activity: Activity?, onComplete: (String?) -> Unit = {}) {
    if (activity == null || activity.isFinishing || activity.isDestroyed) {
      onComplete("Opsi privasi tidak tersedia saat ini.")
      return
    }
    try {
      UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
        runCatching {
          refreshPrivacyOptionsStatus(
            UserMessagingPlatform.getConsentInformation(activity.applicationContext)
          )
        }
        onComplete(formError?.message)
      }
    } catch (t: Throwable) {
      onComplete(t.message)
    }
  }

  fun initializeIfNeeded(context: Context) {
    if (!hasConfiguredAdUnits()) return
    val act = context.findActivity()
    if (act != null) {
      gatherConsentAndInitialize(act, context)
      return
    }
    if (canRequestAds(context)) {
      initializeMobileAdsIfNeeded(context.applicationContext)
    }
  }

  private fun initializeMobileAdsIfNeeded(appCtx: Context) {
    if (!hasConfiguredAdUnits()) return
    if (sdkInitialized.compareAndSet(false, true)) {
      CoroutineScope(Dispatchers.IO).launch {
        sanitizeCorruptedWebViewSeedFiles(appCtx)
        mainHandler.post {
          try {
            MobileAds.initialize(appCtx) { status ->
              _isSdkInitialized.value = true
              if (BuildConfig.DEBUG) {
                Log.d("AdConfig", "MobileAds initialized: ${status.adapterStatusMap.keys}")
              }
              nativeAdPool.ensureWarm(appCtx)
            }
          } catch (t: Throwable) {
            sdkInitialized.set(false)
            if (BuildConfig.DEBUG) {
              Log.w("AdConfig", "MobileAds init skipped: ${t.message}")
            }
          }
        }
      }
    }
  }

  private fun sanitizeCorruptedWebViewSeedFiles(appCtx: Context) {
    runCatching {
      val webViewDir = File(appCtx.applicationInfo.dataDir, "app_webview")
      if (!webViewDir.isDirectory) return
      listOf("variations_seed", "variations_seed_new", "variations_seed_meta").forEach { name ->
        val seedFile = File(webViewDir, name)
        if (seedFile.isFile && seedFile.length() < 16L) {
          seedFile.delete()
        }
      }
    }
  }

  fun ensureNativePoolWarmed(context: Context) {
    if (!sdkInitialized.get()) {
      initializeIfNeeded(context)
      return
    }
    if (_isSdkInitialized.value && canRequestAds(context)) {
      nativeAdPool.ensureWarm(context.applicationContext)
    }
  }
}

/**
 * Policy-compliant Native Ad pool that preloads up to 3 rotating creatives per request,
 * cycles creatives across Category/Subcategory slots, expires ads before AdMob's 60-minute limit,
 * and replenishes conservatively only after real impressions or natural consumption.
 */
class PakpakNativeAdPool {
  private data class PooledEntry(
    val ad: NativeAd,
    val loadedAtMs: Long,
    var impressionCount: Int = 0,
  )

  private val mainHandler = Handler(Looper.getMainLooper())
  private val lock = Any()
  private val entries = mutableListOf<PooledEntry>()
  private val slotReservations = mutableMapOf<String, NativeAd>()
  private var activeLoader: AdLoader? = null
  private var lastRequestMs = 0L
  private var rotationCursor = 0

  private val _poolRevision = MutableStateFlow(0)
  val poolRevision: StateFlow<Int> = _poolRevision.asStateFlow()

  val currentPoolSize: Int
    get() = synchronized(lock) { entries.size }

  fun advanceCursor(): Int {
    synchronized(lock) {
      rotationCursor = (rotationCursor + 1) and 0x7fffffff
      return rotationCursor
    }
  }

  private fun reservationKey(
    slotKey: String,
    slotOrdinal: Int,
    visitEpoch: Int,
  ): String = "$slotKey#$slotOrdinal#$visitEpoch"

  private fun isReservedLocked(ad: NativeAd): Boolean =
    slotReservations.values.any { it === ad }

  fun acquireForSlot(slotKey: String, slotOrdinal: Int, visitEpoch: Int): NativeAd? {
    val now = System.currentTimeMillis()
    synchronized(lock) {
      pruneExpiredLocked(now)

      val key = reservationKey(slotKey, slotOrdinal, visitEpoch)
      val existing = slotReservations[key]
      if (existing != null && entries.any { it.ad === existing }) {
        return existing
      }
      slotReservations.remove(key)

      val available = entries.filterNot { isReservedLocked(it.ad) }
      if (available.isEmpty()) return null

      val idx = AdPlacementPlanner.selectRotatingAdIndex(
        poolSize = available.size,
        slotKeyHash = slotKey.hashCode() + (visitEpoch * 31),
        slotOrdinal = slotOrdinal,
        rotationCursor = rotationCursor,
      )
      val selected = available[idx].ad
      slotReservations[key] = selected
      return selected
    }
  }

  fun releaseForSlot(slotKey: String, slotOrdinal: Int, visitEpoch: Int) {
    val evictedAds: List<NativeAd>
    synchronized(lock) {
      val key = reservationKey(slotKey, slotOrdinal, visitEpoch)
      if (slotReservations.remove(key) == null) return

      pruneExpiredLocked(System.currentTimeMillis())
      evictedAds = trimPoolLocked()
      _poolRevision.update { it + 1 }
    }

    if (evictedAds.isNotEmpty()) {
      mainHandler.post { evictedAds.forEach { runCatching { it.destroy() } } }
    }
  }

  fun markImpressionAndMaybeReplenish(context: Context, ad: NativeAd) {
    val now = System.currentTimeMillis()
    var shouldReplenish = false
    synchronized(lock) {
      val entry = entries.firstOrNull { it.ad === ad }
      if (entry != null) {
        entry.impressionCount++
        rotationCursor = (rotationCursor + 1) and 0x7fffffff

        val freshUnseenCount = entries.count { it.impressionCount == 0 }
        if (freshUnseenCount < 2 &&
          (now - lastRequestMs) >= REPLENISH_COOLDOWN_MS
        ) {
          shouldReplenish = true
        }
      }
    }
    if (shouldReplenish) {
      ensureWarm(context.applicationContext, forceReplenish = true)
    }
  }

  fun ensureWarm(context: Context, forceReplenish: Boolean = false) {
    if (!AdConfig.isSdkInitialized.value) return
    val unitId = AdConfig.nativeUnitId
    if (unitId.isBlank()) return
    val appCtx = context.applicationContext
    if (!AdConfig.canRequestAds(appCtx)) return

    mainHandler.post {
      val now = System.currentTimeMillis()
      val loaderBusy = activeLoader?.isLoading == true
      val batchSize: Int
      synchronized(lock) {
        pruneExpiredLocked(now)
        if (loaderBusy) return@post
        if (!forceReplenish && entries.size >= TARGET_POOL_SIZE) return@post
        if (entries.isNotEmpty() && (now - lastRequestMs) < REPLENISH_COOLDOWN_MS) return@post
        if (entries.isEmpty() && lastRequestMs > 0L &&
          (now - lastRequestMs) < RETRY_FAILURE_COOLDOWN_MS
        ) {
          return@post
        }
        batchSize = (TARGET_POOL_SIZE - entries.count { it.impressionCount == 0 })
          .coerceIn(1, TARGET_POOL_SIZE)
        lastRequestMs = now
      }

      try {
        val adOptions = NativeAdOptions.Builder()
          .setRequestMultipleImages(false)
          .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
          .build()

        val loader = AdLoader.Builder(appCtx, unitId)
          .forNativeAd { nativeAd ->
            val evictedAds: List<NativeAd>
            synchronized(lock) {
              entries.add(
                PooledEntry(
                  ad = nativeAd,
                  loadedAtMs = System.currentTimeMillis(),
                )
              )
              evictedAds = trimPoolLocked()
            }

            if (evictedAds.isNotEmpty()) {
              mainHandler.post {
                evictedAds.forEach { runCatching { it.destroy() } }
              }
            }
            _poolRevision.update { it + 1 }
          }
          .withAdListener(
            object : AdListener() {
              override fun onAdFailedToLoad(error: LoadAdError) {
                activeLoader = null
                if (BuildConfig.DEBUG) {
                  Log.w("PakpakNativeAdPool", "Native batch load failed: ${error.message}")
                }
              }
            }
          )
          .withNativeAdOptions(adOptions)
          .build()

        activeLoader = loader
        loader.loadAds(AdRequest.Builder().build(), batchSize)
      } catch (t: Throwable) {
        activeLoader = null
        if (BuildConfig.DEBUG) {
          Log.w("PakpakNativeAdPool", "Native loadAds skipped: ${t.message}")
        }
      }
    }
  }

  fun destroyAll() {
    val toDestroy: List<NativeAd>
    synchronized(lock) {
      activeLoader = null
      slotReservations.clear()
      toDestroy = entries.map { it.ad }
      entries.clear()
    }
    if (toDestroy.isNotEmpty()) {
      mainHandler.post { toDestroy.forEach { runCatching { it.destroy() } } }
      _poolRevision.update { it + 1 }
    }
  }

  private fun trimPoolLocked(): List<NativeAd> {
    val removed = mutableListOf<NativeAd>()
    while (entries.size > MAX_POOL_SIZE) {
      val index = entries.indexOfFirst {
        it.impressionCount > 0 && !isReservedLocked(it.ad)
      }.takeIf { it >= 0 } ?: entries.indexOfFirst {
        !isReservedLocked(it.ad)
      }

      if (index < 0) break
      removed.add(entries.removeAt(index).ad)
    }
    return removed
  }

  private fun pruneExpiredLocked(nowMs: Long) {
    val iterator = entries.iterator()
    var pruned = false
    while (iterator.hasNext()) {
      val entry = iterator.next()
      if ((nowMs - entry.loadedAtMs) >= AD_EXPIRATION_MS &&
        !isReservedLocked(entry.ad)
      ) {
        iterator.remove()
        mainHandler.post { runCatching { entry.ad.destroy() } }
        pruned = true
      }
    }
    if (pruned) {
      _poolRevision.update { it + 1 }
    }
  }

  companion object {
    private const val TARGET_POOL_SIZE = 3
    private const val MAX_POOL_SIZE = 5
    private const val REPLENISH_COOLDOWN_MS = 25_000L
    private const val RETRY_FAILURE_COOLDOWN_MS = 30_000L
    private const val AD_EXPIRATION_MS = 45 * 60_000L
  }
}