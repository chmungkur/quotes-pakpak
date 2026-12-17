package com.example.util

import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes

/**
 * Byte-budgeted Bitmap LRU caches and sampled resource loader for UI artwork and gallery
 * thumbnails. Dropping entries on memory pressure releases backing pixel memory cleanly via ART
 * without unsafe manual Bitmap.recycle() races against RenderThread / Compose frames.
 */
object BitmapMemoryCache {
  private val maxHeapKb: Int = (Runtime.getRuntime().maxMemory() / 1024L).toInt().coerceAtLeast(16 * 1024)

  // Up to 3 MB for shared UI artwork (hero backdrop, sampled emblem)
  private val uiResourceBudgetKb: Int = (maxHeapKb / 24).coerceIn(1_536, 3 * 1024)

  // Up to 6 MB for gallery project thumbnails
  private val thumbnailBudgetKb: Int = (maxHeapKb / 16).coerceIn(2 * 1024, 6 * 1024)

  private val uiResourceCache =
    object : LruCache<String, Bitmap>(uiResourceBudgetKb) {
      override fun sizeOf(key: String, value: Bitmap): Int {
        return (value.allocationByteCount / 1024).coerceAtLeast(1)
      }
    }

  val thumbnailCache: LruCache<String, Bitmap> =
    object : LruCache<String, Bitmap>(thumbnailBudgetKb) {
      override fun sizeOf(key: String, value: Bitmap): Int {
        return (value.allocationByteCount / 1024).coerceAtLeast(1)
      }
    }

  fun getOrDecodeSampledResource(
    context: Context,
    @DrawableRes resId: Int,
    reqWidthPx: Int,
    reqHeightPx: Int,
    preferredConfig: Bitmap.Config = Bitmap.Config.ARGB_8888,
  ): Bitmap? {
    val safeW = reqWidthPx.coerceAtLeast(24)
    val safeH = reqHeightPx.coerceAtLeast(24)
    val key = "$resId|$safeW|$safeH|${preferredConfig.name}"
    uiResourceCache.get(key)?.takeIf { !it.isRecycled }?.let { return it }

    val appRes = context.applicationContext.resources
    val decoded =
      runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(appRes, resId, boundsOpts)
        val sample = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, safeW, safeH)
        val decodeOpts =
          BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = preferredConfig
          }
        BitmapFactory.decodeResource(appRes, resId, decodeOpts)
      }.getOrNull() ?: return null

    uiResourceCache.put(key, decoded)
    return decoded
  }

  fun getUiCacheSizeKb(): Int = uiResourceCache.size()

  fun getThumbnailCacheSizeKb(): Int = thumbnailCache.size()

  fun computeInSampleSize(rawWidth: Int, rawHeight: Int, reqWidth: Int, reqHeight: Int): Int {
    if (rawWidth <= 0 || rawHeight <= 0) return 1
    var sample = 1
    while (rawWidth / (sample * 2) >= reqWidth && rawHeight / (sample * 2) >= reqHeight) {
      sample *= 2
    }
    return sample
  }

  @Suppress("DEPRECATION")
  fun onTrimMemory(level: Int) {
    when {
      level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> {
        uiResourceCache.evictAll()
        thumbnailCache.evictAll()
      }
      level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
        uiResourceCache.evictAll()
        thumbnailCache.trimToSize(thumbnailBudgetKb / 2)
      }
      level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> {
        uiResourceCache.trimToSize(uiResourceBudgetKb / 2)
        thumbnailCache.trimToSize(thumbnailBudgetKb / 2)
      }
    }
  }

  fun clearAll() {
    uiResourceCache.evictAll()
    thumbnailCache.evictAll()
  }
}
