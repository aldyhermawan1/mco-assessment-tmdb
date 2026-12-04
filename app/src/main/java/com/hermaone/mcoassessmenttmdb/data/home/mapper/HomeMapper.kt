package com.hermaone.mcoassessmenttmdb.data.home.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.home.model.response.GenreResponse
import com.hermaone.mcoassessmenttmdb.data.home.model.response.MediaItemResponse
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaItem

fun MediaItemResponse.toDomain(): MediaItem = MediaItem(
    id = id,
    title = title ?: name.orEmpty(),
    posterUrl = TmdbImage.url(posterPath, TmdbImage.Size.W342),
    releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() },
    rating = voteAverage?.takeIf { (voteCount ?: 0) > 0 },
)

fun GenreResponse.toDomain(): Genre = Genre(id = id, name = name.orEmpty())
