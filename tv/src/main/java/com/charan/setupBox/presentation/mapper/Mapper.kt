package com.charan.setupBox.presentation.mapper

import com.charan.setupBox.presentation.home.ChannelData
import com.charan.setupBox.presentation.movies.MovieData
import com.charan.shared.data.local.entity.ChannelEntity
import com.charan.shared.data.remote.model.MovieDto
import java.util.Locale

fun ChannelEntity.toChannelData(): ChannelData {
    return ChannelData(
        channelName = this.name,
        channelCategory = this.category,
        channelImage = this.thumbnailURL,
        channelURL = this.url,
        channelAppPackage = this.appPackage,
    )
}

fun List<ChannelEntity>.toChannelDataList(): List<ChannelData> {
    return this.map { it.toChannelData() }
}

fun MovieDto.toMovieData(): MovieData {
    val imagePath = this.horizontalPoster
        ?.takeIf { it.isNotBlank() }
        ?: this.backdropPath?.takeIf { it.isNotBlank() }
        ?: this.posterPath.orEmpty()
    val backdrop = this.backdropPath?.takeIf { it.isNotBlank() }
        ?: this.posterPath.orEmpty()
    return MovieData(
        id = this.id,
        title = this.title,
        imageUrl = if (backdrop.isNotBlank()) "https://image.tmdb.org/t/p/w1280$backdrop" else "",
        posterUrl = if (imagePath.isNotBlank()) "https://image.tmdb.org/t/p/w500$imagePath" else "",
        year = this.releaseDate.take(4),
        genre = this.genreIds.firstOrNull()?.toGenreName().orEmpty(),
        language = this.originalLanguage.uppercase(Locale.getDefault()),
        rating = String.format(Locale.getDefault(), "%.1f", this.voteAverage),
        overview = this.overview
    )
}

fun List<MovieDto>.toMovieDataList(): List<MovieData> {
    return this.map { it.toMovieData() }
}

private fun Long.toGenreName(): String = when (this) {
    28L -> "Action"
    12L -> "Adventure"
    16L -> "Animation"
    35L -> "Comedy"
    80L -> "Crime"
    99L -> "Documentary"
    18L -> "Drama"
    10751L -> "Family"
    14L -> "Fantasy"
    36L -> "History"
    27L -> "Horror"
    10402L -> "Music"
    9648L -> "Mystery"
    10749L -> "Romance"
    878L -> "Sci-Fi"
    10770L -> "TV Movie"
    53L -> "Thriller"
    10752L -> "War"
    37L -> "Western"
    else -> "Featured"
}
