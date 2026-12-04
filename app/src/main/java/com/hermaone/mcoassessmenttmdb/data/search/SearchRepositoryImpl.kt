package com.hermaone.mcoassessmenttmdb.data.search

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.pagination.model.PagingResult
import com.hermaone.mcoassessmenttmdb.core.pagination.paginatedFlow
import com.hermaone.mcoassessmenttmdb.core.pagination.strategy.PageStrategy
import com.hermaone.mcoassessmenttmdb.data.search.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.search.remote.SearchRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.SearchRepository
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import kotlinx.coroutines.flow.Flow

class SearchRepositoryImpl(
    override val remoteDataSource: SearchRemoteDataSource,
) : SearchRepository {

    override fun search(mediaType: MediaType, query: String): Flow<PagingData<SearchResult>> {
        val type = when (mediaType) {
            MediaType.MOVIE -> "movie"
            MediaType.TV -> "tv"
        }
        return paginatedFlow(
            strategy = PageStrategy(startPage = 1),
            pagingConfig = PagingConfig(
                pageSize = TMDB_PAGE_SIZE,
                initialLoadSize = TMDB_PAGE_SIZE,
                enablePlaceholders = false,
            ),
            fetch = { page, _ ->
                val response = remoteDataSource.search(type = type, query = query, page = page)
                PagingResult(
                    items = response.results,
                    endOfPaginationReached = response.isLastPage || page >= TMDB_MAX_PAGE,
                )
            },
            mapper = { it.toDomain() },
        )
    }

    private companion object {
        // Both fixed by TMDB
        const val TMDB_PAGE_SIZE = 20
        const val TMDB_MAX_PAGE = 500
    }
}
