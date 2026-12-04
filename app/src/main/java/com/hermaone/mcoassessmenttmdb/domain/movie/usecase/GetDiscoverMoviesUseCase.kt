package com.hermaone.mcoassessmenttmdb.domain.movie.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.movie.MovieRepository
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import kotlinx.coroutines.flow.Flow

interface GetDiscoverMoviesUseCase {
    operator fun invoke(genreId: Int? = null): Flow<PagingData<Movie>>
}

class GetDiscoverMoviesUseCaseImpl(
    private val repository: MovieRepository,
) : GetDiscoverMoviesUseCase {

    override fun invoke(genreId: Int?): Flow<PagingData<Movie>> =
        repository.discoverMovies(genreId = genreId?.takeIf { it > 0 })
}
