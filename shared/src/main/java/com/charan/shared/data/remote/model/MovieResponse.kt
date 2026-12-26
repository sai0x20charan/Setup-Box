package com.charan.shared.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieResponse(
    val page: Long,
    val results: List<MovieDto>,
    @SerialName("total_pages")
    val totalPages: Long,
    @SerialName("total_results")
    val totalResults: Long,
)

@Serializable
data class MovieDto(
    val adult: Boolean = false,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("genre_ids")
    val genreIds: List<Long> = emptyList(),
    val id: Long,
    @SerialName("original_language")
    val originalLanguage: String = "",
    @SerialName("original_title")
    val originalTitle: String = "",
    val overview: String = "",
    val popularity: Double = 0.0,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("release_date")
    val releaseDate: String = "",
    val title: String = "",
    val video: Boolean = false,
    @SerialName("vote_average")
    val voteAverage: Double = 0.0,
    @SerialName("vote_count")
    val voteCount: Long = 0,
    val horizontalPoster: String? = null
)

@Serializable
data class ImageResponse(
    val id: Long = 0,
    val backdrops: List<BackdropDto> = emptyList()
)

@Serializable
data class BackdropDto(
    @SerialName("file_path")
    val filePath: String = "",
    @SerialName("iso_639_1")
    val iso6391: String? = null
)
