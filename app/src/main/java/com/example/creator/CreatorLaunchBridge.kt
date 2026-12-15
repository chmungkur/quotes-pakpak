package com.example.creator

import com.example.data.local.entity.QuoteEntity
import com.example.poster.PosterRenderConfig
import com.example.poster.PosterTemplate
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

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
  private val pendingRequests = ConcurrentHashMap<String, CreatorLaunchRequest>()

  fun put(request: CreatorLaunchRequest): String {
    val key = UUID.randomUUID().toString()
    pendingRequests[key] = request
    return key
  }

  fun consume(key: String?): CreatorLaunchRequest? {
    if (key.isNullOrBlank()) return null
    return pendingRequests.remove(key)
  }
}
