package com.charan.shared.data.remote.ktor

import com.charan.shared.BuildConfig
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse
import io.ktor.http.URLProtocol
import io.ktor.http.path

class APIService(
    private val ktorClient: KtorClient
) {

    private val client = ktorClient.httpClient

    companion object {
        private const val TMDB_HOST = "api.themoviedb.org"
        private const val API_KEY = BuildConfig.TMDB_API_KEY
    }

    suspend fun getTrendingOttMovies(
        ottProviders: List<Long>,
        selectedLanguages: List<String>,
        watchRegion: String,
        page: Int
    ): HttpResponse {
        val ottProvidersString = ottProviders.joinToString("|")
        val selectedLanguagesString = selectedLanguages.joinToString("|")

        return client.get {
            url {
                protocol = URLProtocol.HTTPS
                host = TMDB_HOST
                path("3", "discover", "movie")
            }
            parameter("with_original_language", selectedLanguagesString)
            parameter("with_watch_providers", ottProvidersString)
            parameter("watch_region", watchRegion)
            parameter("sort_by", "popularity.desc")
            parameter("page", page)
            parameter("api_key", API_KEY)
        }
    }

    suspend fun getLatestOttMovies(
        ottProviders: List<Long>,
        selectedLanguages: List<String>,
        watchRegion: String,
        page: Int
    ): HttpResponse {
        val ottProvidersString = ottProviders.joinToString("|")
        val selectedLanguagesString = selectedLanguages.joinToString("|")

        return client.get {
            url {
                protocol = URLProtocol.HTTPS
                host = TMDB_HOST
                path("3", "discover", "movie")
            }
            parameter("with_original_language", selectedLanguagesString)
            parameter("with_watch_providers", ottProvidersString)
            parameter("watch_region", watchRegion)
            parameter("sort_by", "primary_release_date.desc")
            parameter("page", page)
            parameter("api_key", API_KEY)
        }
    }

    suspend fun getBackdropImages(moviesId: Long): HttpResponse {
        return client.get {
            url {
                protocol = URLProtocol.HTTPS
                host = TMDB_HOST
                path("3", "movie", moviesId.toString(), "images")
            }
            parameter("api_key", API_KEY)
        }
    }

    suspend fun searchMovies(
        query: String,
        page: Int = 1
    ): HttpResponse {
        return client.get {
            url {
                protocol = URLProtocol.HTTPS
                host = TMDB_HOST
                path("3", "search", "movie")
            }
            parameter("query", query)
            parameter("page", page)
            parameter("include_adult", false)
            parameter("api_key", API_KEY)
        }
    }
}
