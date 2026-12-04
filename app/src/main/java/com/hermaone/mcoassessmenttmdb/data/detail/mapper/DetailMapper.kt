package com.hermaone.mcoassessmenttmdb.data.detail.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.MediaDetailResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.ReviewResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.VideoResponse
import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind

fun MediaDetailResponse.toDomain(): MediaDetail = MediaDetail(
    id = id,
    title = title ?: name.orEmpty(),
    tagline = tagline.orNullIfBlank(),
    overview = overview.orNullIfBlank(),
    posterUrl = TmdbImage.url(posterPath, TmdbImage.Size.W342),
    backdropUrl = TmdbImage.url(backdropPath, TmdbImage.Size.W780),
    releaseDate = (releaseDate ?: firstAirDate).orNullIfBlank(),
    runtimeMinutes = (runtime ?: episodeRunTime.firstOrNull())?.takeIf { it > 0 },
    status = status.orNullIfBlank(),
    // A 0.0 average with no votes means "not rated", not "rated zero"
    rating = voteAverage?.takeIf { (voteCount ?: 0) > 0 },
    voteCount = voteCount ?: 0,
    genres = genres.map { it.toDomain() }.filter { it.name.isNotBlank() },
    originalLanguage = originalLanguage.orNullIfBlank(),
    // TMDB sends 0 when it does not know the figure
    budget = budget?.takeIf { it > 0 },
    revenue = revenue?.takeIf { it > 0 },
    seasons = numberOfSeasons?.takeIf { it > 0 },
    episodes = numberOfEpisodes?.takeIf { it > 0 },
    networks = networks.mapNotNull { it.name.orNullIfBlank() },
)

/** Null for a video that is not on YouTube, as only YouTube videos can be played. */
fun VideoResponse.toDomainOrNull(): Video? {
    val key = key.orNullIfBlank() ?: return null
    if (!site.equals(SITE_YOUTUBE, ignoreCase = true)) return null
    return Video(
        key = key,
        name = name.orEmpty(),
        kind = when {
            type.equals("Trailer", ignoreCase = true) -> VideoKind.TRAILER
            type.equals("Teaser", ignoreCase = true) -> VideoKind.TEASER
            else -> VideoKind.OTHER
        },
        official = official,
    )
}

fun ReviewResponse.toDomain(): Review = Review(
    id = id,
    author = authorDetails?.name.orNullIfBlank()
        ?: author.orNullIfBlank()
        ?: authorDetails?.username.orEmpty(),
    avatarUrl = authorDetails?.avatarPath.toAvatarUrl(),
    rating = authorDetails?.rating,
    content = content.orEmpty().trim(),
    // ISO 8601, e.g. 2023-02-27T12:34:56.789Z
    createdAt = createdAt?.take(DATE_LENGTH)?.takeIf { it.length == DATE_LENGTH },
)

/** Older TMDB avatars are Gravatar URLs behind a leading slash, e.g. `/https://secure.gravatar.com/...`. */
private fun String?.toAvatarUrl(): String? {
    val path = orNullIfBlank() ?: return null
    return if (path.startsWith("/http")) path.removePrefix("/") else TmdbImage.url(path, TmdbImage.Size.W185)
}

private fun String?.orNullIfBlank(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

private const val SITE_YOUTUBE = "YouTube"
private const val DATE_LENGTH = 10
