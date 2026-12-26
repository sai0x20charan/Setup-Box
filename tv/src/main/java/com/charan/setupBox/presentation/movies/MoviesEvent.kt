package com.charan.setupBox.presentation.movies

sealed class MoviesEvent {
    data object LoadMoreLatestMovies : MoviesEvent()
    data object LoadMoreTrendingMovies : MoviesEvent()
}
