package com.charan.setupBox.presentation.movies

data class MoviesState(
    val trendingMovies : List<MovieData> = emptyList(),
    val newOttMovies : List<MovieData> = emptyList(),
    val isLoading: Boolean = true,
    val isLatestPaginating: Boolean = false,
    val isTrendingPaginating: Boolean = false,
    val latestPage: Int = 0,
    val latestTotalPages: Int = 1,
    val trendingPage: Int = 0,
    val trendingTotalPages: Int = 1,
    val errorMessage: String? = null,
)


data class MovieData(
    val id : Long = 0,
    val title : String = "",
    val imageUrl : String = "",
    val posterUrl : String = "",
    val year: String = "",
    val genre: String = "",
    val language: String = "",
    val rating: String = "",
    val overview: String = "",
)
