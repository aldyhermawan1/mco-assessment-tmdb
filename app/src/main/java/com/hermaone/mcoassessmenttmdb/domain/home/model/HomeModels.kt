package com.hermaone.mcoassessmenttmdb.domain.home.model

enum class MediaType { MOVIE, TV }

enum class HomeSection { TRENDING, TOP_RATED, UPCOMING }

data class Genre(
    val id: Int,
    val name: String,
)

data class MediaItem(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double?,
)
