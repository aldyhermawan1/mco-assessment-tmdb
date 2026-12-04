package com.hermaone.mcoassessmenttmdb.domain.detail.model

import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre

/** The primary info of one movie or TV show. Fields TMDB leaves empty are null. */
data class MediaDetail(
    val id: Int,
    val title: String,
    val tagline: String?,
    val overview: String?,
    val posterUrl: String?,
    /** The landscape image, shown in place of the trailer when there is none. */
    val backdropUrl: String?,
    /** TMDB's `yyyy-MM-dd`: the release date of a movie, the first air date of a show. */
    val releaseDate: String?,
    /** A movie's runtime, or a show's usual episode length. */
    val runtimeMinutes: Int?,
    val status: String?,
    /** Null when nobody voted yet. */
    val rating: Double?,
    val voteCount: Int,
    val genres: List<Genre>,
    /** ISO 639-1, e.g. `en`. */
    val originalLanguage: String?,
    /** Movies only. Null when TMDB does not know it. */
    val budget: Long? = null,
    val revenue: Long? = null,
    /** TV shows only. */
    val seasons: Int? = null,
    val episodes: Int? = null,
    val networks: List<String> = emptyList(),
)

enum class VideoKind { TRAILER, TEASER, OTHER }

/** A YouTube video of a title, played by its [key]. */
data class Video(
    val key: String,
    val name: String,
    val kind: VideoKind,
    val official: Boolean,
) {
    val thumbnailUrl: String
        get() = "https://img.youtube.com/vi/$key/hqdefault.jpg"

    val watchUrl: String
        get() = "https://www.youtube.com/watch?v=$key"
}

data class Review(
    val id: String,
    val author: String,
    val avatarUrl: String?,
    /** Out of 10. Null when the author did not rate. */
    val rating: Double?,
    val content: String,
    /** TMDB's `yyyy-MM-dd`, null when unknown. */
    val createdAt: String?,
)

/** The first reviews of a title, and how many there are in all. */
data class ReviewsPreview(
    val totalResults: Int,
    val reviews: List<Review>,
)
