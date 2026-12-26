package com.charan.shared.data.repository

import com.charan.shared.data.remote.model.MovieResponse
import com.charan.shared.utils.ProcessState

interface TmdbRepository {
    suspend fun getTrendingOttMovies(
        providers: List<Long>,
        selectedLanguages: List<String>,
        page: Int
    ): ProcessState<MovieResponse>

    suspend fun getLatestOttMovies(
        providers: List<Long>,
        selectedLanguages: List<String>,
        page: Int
    ): ProcessState<MovieResponse>

    suspend fun searchMovies(
        query: String,
        page: Int = 1
    ): ProcessState<MovieResponse>
}
