package com.charan.shared.data.repository.impl

import android.util.Log
import com.charan.shared.data.remote.ktor.APIService
import com.charan.shared.data.remote.model.ImageResponse
import com.charan.shared.data.remote.model.MovieResponse
import com.charan.shared.data.repository.TmdbRepository
import com.charan.shared.utils.ProcessState
import io.ktor.client.call.body
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class TmdbRepositoryImpl(
    private val apiService: APIService
) : TmdbRepository {

    override suspend fun getTrendingOttMovies(
        providers: List<Long>,
        selectedLanguages: List<String>,
        page: Int
    ): ProcessState<MovieResponse> {
        return try {
            val response = apiService.getTrendingOttMovies(
                ottProviders = providers,
                selectedLanguages = selectedLanguages,
                watchRegion = "IN",
                page = page
            )
            when (response.status.value) {
                in 200..299 -> ProcessState.Success(response.body<MovieResponse>().withHorizontalBackdropImages())
                else -> ProcessState.Error(response.status.description)
            }
        } catch (e: Exception) {
            Log.d("TAG", "getTrendingOttMovies: $e")
            ProcessState.Error(e.message.toString())
        }
    }

    override suspend fun getLatestOttMovies(
        providers: List<Long>,
        selectedLanguages: List<String>,
        page: Int
    ): ProcessState<MovieResponse> {
        return try {
            val response = apiService.getLatestOttMovies(
                ottProviders = providers,
                selectedLanguages = selectedLanguages,
                watchRegion = "IN",
                page = page
            )
            when (response.status.value) {
                in 200..299 -> ProcessState.Success(response.body<MovieResponse>().withHorizontalBackdropImages())
                else -> ProcessState.Error(response.status.description)
            }
        } catch (e: Exception) {
            ProcessState.Error(e.message.toString())
        }
    }

    override suspend fun searchMovies(
        query: String,
        page: Int
    ): ProcessState<MovieResponse> {
        return try {
            val response = apiService.searchMovies(query = query, page = page)
            when (response.status.value) {
                in 200..299 -> ProcessState.Success(response.body<MovieResponse>())
                else -> ProcessState.Error(response.status.description)
            }
        } catch (e: Exception) {
            Log.d("TAG", "searchMovies: $e")
            ProcessState.Error(e.message.toString())
        }
    }

    private suspend fun MovieResponse.withHorizontalBackdropImages(): MovieResponse = coroutineScope {
        val updatedResults = results.map { movie ->
            async {
                try {
                    val imageResponse = apiService.getBackdropImages(movie.id).body<ImageResponse>()
                    val firstBackdropPath = imageResponse.backdrops
                        .firstOrNull { it.iso6391 != null }
                        ?.filePath
                        ?: imageResponse.backdrops.firstOrNull()?.filePath
                    movie.copy(horizontalPoster = firstBackdropPath)
                } catch (_: Exception) {
                    movie
                }
            }
        }.awaitAll()
        copy(results = updatedResults)
    }
}
