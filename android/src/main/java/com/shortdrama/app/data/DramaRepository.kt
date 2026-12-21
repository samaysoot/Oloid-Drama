package com.shortdrama.app.data

data class Episode(
    val id: String,
    val dramaId: String,
    val number: Int,
    val title: String,
    val videoUrl: String,
    val durationSec: Int,
    val thumbnailUrl: String? = null,
    val youtubeVideoId: String? = null,
)

data class Drama(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String? = null,
    val categories: List<String> = emptyList(),
    val episodes: List<Episode> = emptyList(),
)

data class Clip(
    val id: String,
    val dramaId: String,
    val title: String,
    val videoUrl: String,
    val likeCount: Int,
    val durationSec: Int = 0,
    val thumbnailUrl: String? = null,
    val youtubeVideoId: String? = null,
)

data class DownloadItem(
    val id: String,
    val title: String,
    val progress: Float,
    val sizeLabel: String,
)

interface DramaRepository {
    suspend fun getHomeDramas(): List<Drama>

    suspend fun getDrama(id: String): Drama?

    suspend fun search(query: String): List<Drama>

    suspend fun getClips(): List<Clip>
}

/**
 * Simple provider so a real backend can be swapped in later without touching
 * the screens: assign a new implementation to [instance] at startup.
 */
object DramaRepositoryProvider {
    var instance: DramaRepository = YouTubeDramaRepository()
}
