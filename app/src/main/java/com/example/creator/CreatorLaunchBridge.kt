package com.example.creator

import com.example.data.local.entity.QuoteEntity
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import java.util.UUID

sealed class CreatorLaunchRequest {
  data object NewBlankCanvas : CreatorLaunchRequest()

  data class EditGalleryPhoto(val uriString: String) : CreatorLaunchRequest()

  data class FromTemplateAndQuote(
    val template: PosterTemplate,
    val quote: QuoteEntity,
  ) : CreatorLaunchRequest()

  data class FromPosterConfig(val config: PosterRenderConfig) : CreatorLaunchRequest()
}

/**
 * In-memory one-shot navigation payload holder so complex objects (Uri, PosterRenderConfig, QuoteEntity)
 * pass cleanly between Compose destinations without brittle URL query encoding.
 */
object CreatorLaunchBridge {
  private const val MAX_PENDING_REQUESTS = 8
  private val lock = Any()
  private val pendingRequests =
    object : LinkedHashMap<String, CreatorLaunchRequest>(MAX_PENDING_REQUESTS + 2, 0.75f, false) {
      override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CreatorLaunchRequest>?): Boolean {
        return size > MAX_PENDING_REQUESTS
      }
    }

  fun put(request: CreatorLaunchRequest): String {
    val key = UUID.randomUUID().toString()
    synchronized(lock) {
      pendingRequests[key] = request
    }
    return key
  }

  fun consume(key: String?): CreatorLaunchRequest? {
    if (key.isNullOrBlank()) return null
    return synchronized(lock) {
      pendingRequests.remove(key)
    }
  }

  internal fun pendingCount(): Int = synchronized(lock) { pendingRequests.size }

  internal fun clearForTests() {
    synchronized(lock) {
      pendingRequests.clear()
    }
  }
}
