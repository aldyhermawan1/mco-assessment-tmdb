package com.hermaone.mcoassessmenttmdb.data.movie.mapper

import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.data.movie.model.response.MovieItemResponse
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie

fun MovieItemResponse.toDomain(): Movie = Movie(
    id = id,
    title = title.orEmpty(),
    overview = overview.orEmpty(),
    posterUrl = TmdbImage.url(posterPath, TmdbImage.Size.W342),
    backdropUrl = TmdbImage.url(backdropPath, TmdbImage.Size.W780),
    releaseYear = releaseDate?.take(4)?.takeIf { it.length == 4 }.orEmpty(),
    rating = voteAverage ?: 0.0,
    genreIds = genreIds.orEmpty(),
)
