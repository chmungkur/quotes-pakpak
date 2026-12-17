package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import com.example.util.BitmapMemoryCache

class QuotesPakpakApplication : Application() {

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    BitmapMemoryCache.onTrimMemory(level)
  }

  override fun onLowMemory() {
    super.onLowMemory()
    BitmapMemoryCache.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND)
  }
}
