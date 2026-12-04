package com.hermaone.mcoassessmenttmdb.data.search.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.search.model.response.SearchItemResponse
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult

fun SearchItemResponse.toDomain(): SearchResult = SearchResult(
    id = id,
    title = title ?: name.orEmpty(),
    posterUrl = TmdbImage.url(posterPath, TmdbImage.Size.W185),
    releaseYear = (releaseDate ?: firstAirDate)?.take(4)?.takeIf { it.length == 4 },
    rating = voteAverage?.takeIf { (voteCount ?: 0) > 0 },
    overview = overview?.takeIf { it.isNotBlank() },
)
