package com.hermaone.mcoassessmenttmdb.data.list.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.list.model.response.MediaListItemResponse
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem

fun MediaListItemResponse.toDomain(): MediaListItem = MediaListItem(
    id = id,
    title = title ?: name.orEmpty(),
    posterUrl = TmdbImage.url(posterPath, TmdbImage.Size.W342),
    releaseDate = (releaseDate ?: firstAirDate)?.takeIf { it.isNotBlank() },
    rating = voteAverage?.takeIf { (voteCount ?: 0) > 0 },
    overview = overview?.takeIf { it.isNotBlank() },
    genreIds = genreIds,
)
