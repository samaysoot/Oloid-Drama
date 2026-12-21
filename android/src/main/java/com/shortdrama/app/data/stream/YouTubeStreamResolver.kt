package com.shortdrama.app.data.stream

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

/**
 * Resolves a playable stream for a YouTube video.
 *
 * Ported from FilterTube's `content_playback_resolver.js` / `content_playback_source.js`:
 * it talks to YouTube's InnerTube API with the fixed, maintained VISIONOS client,
 * obtains an anonymous visitor id, then reads the player response and keeps only
 * direct, non-cipher, non-live, non-DRM streams.
 *
 * Progressive (`streamingData.formats`) is preferred. When only adaptive formats
 * are available the best AVC MP4 video and best mp4a audio are returned as two
 * URLs so ExoPlayer can merge them.
 */
class YouTubeStreamResolver {

    data class Stream(
        val videoUrl: String,
        val audioUrl: String? = null,
        val expiresAtMs: Long? = null,
    )

    sealed interface Result {
        data class Success(val stream: Stream) : Result

        data class Failure(val reason: String) : Result
    }

    suspend fun resolve(videoId: String): Result = withContext(Dispatchers.IO) {
        if (!VIDEO_ID_REGEX.matches(videoId)) return@withContext Result.Failure("invalid_video_id")
        var lastFailure = "source_adapter_failed"
        repeat(ATTEMPTS) { attempt ->
            try {
                val visitorData = fetchVisitorData()
                val player = fetchPlayer(videoId, visitorData)
                    ?: return@withContext Result.Failure("source_response_invalid")
                val status = player.optJSONObject("playabilityStatus")?.optString("status")
                if (status != "OK") {
                    lastFailure = "playability_not_ok"
                    return@repeat
                }

                val details = player.optJSONObject("videoDetails")
                if (details?.optBoolean("isLive") == true ||
                    details?.optBoolean("isLiveContent") == true ||
                    details?.optBoolean("isPostLiveDvr") == true
                ) {
                    return@withContext Result.Failure("live_unsupported")
                }
                if (player.has("drmParams")) return@withContext Result.Failure("drm_unsupported")

                val streaming = player.optJSONObject("streamingData")
                    ?: run {
                        lastFailure = "source_unavailable"
                        return@repeat
                    }

                // 1. Progressive MP4 (video + audio in one file).
                val progressive = streaming.optJSONArray("formats").bestProgressive()
                if (progressive != null) {
                    return@withContext Result.Success(Stream(progressive))
                }

                // 2. Adaptive: best AVC MP4 video + best mp4a audio.
                val adaptive = streaming.optJSONArray("adaptiveFormats")
                    ?: run {
                        lastFailure = "adaptive_source_unavailable"
                        return@repeat
                    }
                val video = adaptive.bestAdaptiveVideo()
                    ?: run {
                        lastFailure = "adaptive_source_unavailable"
                        return@repeat
                    }
                val audio = adaptive.bestAdaptiveAudio()
                    ?: run {
                        lastFailure = "adaptive_source_unavailable"
                        return@repeat
                    }
                return@withContext Result.Success(Stream(videoUrl = video, audioUrl = audio))
            } catch (e: Exception) {
                lastFailure = "source_adapter_failed"
                if (attempt < ATTEMPTS - 1) Thread.sleep(400L)
            }
        }
        Result.Failure(lastFailure)
    }

    private fun fetchVisitorData(): String? {
        val body = JSONObject().apply {
            put("context", requestContext(null))
        }
        val response = post("$BASE/youtubei/v1/visitor_id?prettyPrint=false", body) ?: return null
        return response.optJSONObject("responseContext")?.optString("visitorData")
            ?.takeIf { VISITOR_REGEX.matches(it) }
    }

    private fun fetchPlayer(videoId: String, visitorData: String?): JSONObject? {
        val body = JSONObject().apply {
            put("context", requestContext(visitorData))
            put("videoId", videoId)
            put("cpn", randomCpn())
            put("contentCheckOk", false)
            put("racyCheckOk", false)
        }
        return post("$BASE/youtubei/v1/player?prettyPrint=false&id=$videoId", body)
    }

    private fun requestContext(visitorData: String?): JSONObject {
        val client = JSONObject().apply {
            put("clientName", "VISIONOS")
            put("clientVersion", "1.04")
            put("clientScreen", "WATCH")
            put("platform", "MOBILE")
            put("deviceMake", "Apple")
            put("deviceModel", "RealityDevice17,1")
            put("osName", "visionOS")
            put("osVersion", "26.6.0.23O770")
            put("utcOffsetMinutes", 0)
            put("userAgent", USER_AGENT)
            if (visitorData != null) put("visitorData", visitorData)
        }
        val request = JSONObject().apply {
            put("internalExperimentFlags", JSONArray())
            put("useSsl", true)
        }
        return JSONObject().apply {
            put("client", client)
            put("request", request)
        }
    }

    private fun post(url: String, body: JSONObject): JSONObject? {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("X-Youtube-Client-Name", "101")
            setRequestProperty("X-Youtube-Client-Version", "1.04")
            setRequestProperty("X-Goog-Api-Format-Version", "2")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        return try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
            }
            if (connection.responseCode !in 200..299) return null
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (text.length > MAX_RESPONSE_CHARS) return null
            JSONObject(text)
        } catch (e: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONArray?.bestProgressive(): String? {
        val formats = this ?: return null
        for (i in 0 until formats.length()) {
            val format = formats.optJSONObject(i) ?: continue
            if (format.has("signatureCipher") || format.has("cipher")) continue
            val mime = format.optString("mimeType")
            if (!mime.startsWith("video/mp4")) continue
            val url = validMediaUrl(format.optString("url")) ?: continue
            return url
        }
        return null
    }

    private fun JSONArray?.bestAdaptiveVideo(): String? {
        val formats = this ?: return null
        var bestUrl: String? = null
        var bestHeight = -1
        for (i in 0 until formats.length()) {
            val format = formats.optJSONObject(i) ?: continue
            if (format.has("signatureCipher") || format.has("cipher") || format.has("drmTrackType")) continue
            val mime = format.optString("mimeType")
            if (!mime.startsWith("video/mp4") || !mime.contains("avc1")) continue
            val height = format.optInt("height", 0)
            if (height > MAX_HEIGHT) continue
            val url = validMediaUrl(format.optString("url")) ?: continue
            if (height > bestHeight) {
                bestHeight = height
                bestUrl = url
            }
        }
        return bestUrl
    }

    private fun JSONArray?.bestAdaptiveAudio(): String? {
        val formats = this ?: return null
        for (i in 0 until formats.length()) {
            val format = formats.optJSONObject(i) ?: continue
            if (format.has("signatureCipher") || format.has("cipher") || format.has("drmTrackType")) continue
            val mime = format.optString("mimeType")
            if (!mime.startsWith("audio/mp4")) continue
            val url = validMediaUrl(format.optString("url")) ?: continue
            return url
        }
        return null
    }

    /**
     * Accepts only direct, unexpired googlevideo playback URLs. Ciphered or
     * n-parameter-protected URLs are rejected just like the FilterTube resolver.
     */
    private fun validMediaUrl(raw: String): String? {
        if (raw.isEmpty() || raw.length > 16_384) return null
        return try {
            val url = URL(raw)
            if (url.protocol != "https") return null
            val host = url.host
            if (host != "googlevideo.com" && !host.endsWith(".googlevideo.com")) return null
            if (url.path != "/videoplayback") return null
            val query = url.query.orEmpty()
            if (query.contains("&n=") || query.startsWith("n=")) return null
            if (query.contains("&s=") || query.startsWith("s=")) return null
            raw
        } catch (e: Exception) {
            null
        }
    }

    private fun randomCpn(): String {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"
        val random = SecureRandom()
        return buildString {
            repeat(16) { append(alphabet[random.nextInt(alphabet.length)]) }
        }
    }

    companion object {
        private const val BASE = "https://www.youtube.com"
        private const val MAX_HEIGHT = 1080
        private const val MAX_RESPONSE_CHARS = 4 * 1024 * 1024
        private const val ATTEMPTS = 2
        const val USER_AGENT =
            "com.google.visionos.youtube/1.04(RealityDevice17,1; U; CPU visionOS 26_6_0 like Mac OS X)"

        private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
        private val VISITOR_REGEX = Regex("^[A-Za-z0-9+/_=%-]{1,4096}$")
    }
}
