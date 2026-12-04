package com.hermaone.mcoassessmenttmdb.data.movie

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.pagination.model.PagingResult
import com.hermaone.mcoassessmenttmdb.core.pagination.paginatedFlow
import com.hermaone.mcoassessmenttmdb.core.pagination.strategy.PageStrategy
import com.hermaone.mcoassessmenttmdb.data.movie.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.movie.remote.MovieRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.movie.MovieRepository
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import kotlinx.coroutines.flow.Flow

class MovieRepositoryImpl(
    override val remoteDataSource: MovieRemoteDataSource,
) : MovieRepository {

    override fun discoverMovies(genreId: Int?): Flow<PagingData<Movie>> = paginatedFlow(
        strategy = PageStrategy(startPage = 1),
        pagingConfig = PagingConfig(
            pageSize = TMDB_PAGE_SIZE,
            initialLoadSize = TMDB_PAGE_SIZE,
            enablePlaceholders = false,
        ),
        fetch = { page, _ ->
            val response = remoteDataSource.discoverMovies(page = page, genreId = genreId)
            PagingResult(
                items = response.results,
                endOfPaginationReached = response.isLastPage,
            )
        },
        mapper = { it.toDomain() },
    )

    private companion object {
        // Fixed by TMDB, it cannot be requested
        const val TMDB_PAGE_SIZE = 20
    }
}
