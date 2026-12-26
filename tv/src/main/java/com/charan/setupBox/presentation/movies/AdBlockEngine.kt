package com.charan.setupBox.presentation.movies

import android.content.Context
import android.util.Log
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdBlockEngine {

    // Strict allowlist of hosts that cinemaos.tech actually needs
    private val allowedHostSuffixes = listOf(
        "cinemaos.tech",
        "cinemaos.in",
        "tmdb.org",
        "themoviedb.org",
        "theintrodb.org",
        "vdrk.site"
    )

    // Always allow direct media stream chunks/manifests/subtitles/fonts
    private val mediaExtensions = listOf(
        ".m3u8", ".ts", ".mp4", ".m4s", ".vtt", ".srt", ".key",
        ".aac", ".webm", ".mpd", ".woff", ".woff2"
    )

    fun init(context: Context) {
        // Strict allowlist mode needs no external file load
    }

    fun shouldBlock(url: String?, host: String?): Boolean {
        val normalizedHost = host.orEmpty().trim().lowercase()
        if (normalizedHost.isEmpty()) return false

        // Allow known player, metadata, and subtitle hosts
        if (allowedHostSuffixes.any { normalizedHost == it || normalizedHost.endsWith(".$it") }) {
            return false
        }

        // Allow direct media stream URLs from any video CDN
        val pathOnly = url.orEmpty().lowercase().substringBefore('?')
        if (mediaExtensions.any { pathOnly.endsWith(it) }) {
            return false
        }

        // Block every other third-party domain (kills rotating ad/fake-CAPTCHA scripts like wz.afgodscarpe.com)
        Log.d("AdBlockEngine", "Blocked non-allowlisted host: $url")
        return true
    }

    fun emptyResponse(): WebResourceResponse =
        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
}
