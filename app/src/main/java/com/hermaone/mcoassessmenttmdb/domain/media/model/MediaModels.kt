package com.hermaone.mcoassessmenttmdb.domain.media.model

enum class MediaType { MOVIE, TV }

enum class HomeSection { TRENDING, TOP_RATED, UPCOMING }

data class Genre(
    val id: Int,
    val name: String,
)

/** One movie or TV show in any list: a Home rail, a full list or search results. */
data class MediaItem(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    /** TMDB's `yyyy-MM-dd`, null when unknown. */
    val releaseDate: String?,
    /** Null when nobody voted yet. */
    val rating: Double?,
    val overview: String? = null,
    val genreIds: List<Int> = emptyList(),
)
