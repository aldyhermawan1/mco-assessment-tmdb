package com.hermaone.mcoassessmenttmdb.data.media.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.media.model.response.GenreResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.MediaItemResponse
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem

/** [posterSize] fits where the poster shows: rails and grids use the default, small rows can go smaller. */
fun MediaItemResponse.toDomain(posterSize: TmdbImage.Size = TmdbImage.Size.W342): MediaItem = MediaItem(
    id = id,
    title = title ?: name.orEmpty(),
    posterUrl = TmdbImage.url(posterPath, posterSize),
    releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() },
    // A 0.0 average with no votes means "not rated", not "rated zero"
    rating = voteAverage?.takeIf { (voteCount ?: 0) > 0 },
    overview = overview?.takeIf { it.isNotBlank() },
    genreIds = genreIds,
)

fun GenreResponse.toDomain(): Genre = Genre(id = id, name = name.orEmpty())
