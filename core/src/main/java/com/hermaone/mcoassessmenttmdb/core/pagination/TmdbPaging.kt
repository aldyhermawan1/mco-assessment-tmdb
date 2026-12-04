package com.hermaone.mcoassessmenttmdb.core.pagination

import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.core.pagination.model.PagingResult
import com.hermaone.mcoassessmenttmdb.core.pagination.strategy.PageStrategy
import kotlinx.coroutines.flow.Flow

// Both fixed by TMDB: the page size cannot be requested, and no endpoint serves past page 500
private const val TMDB_PAGE_SIZE = 20
private const val TMDB_MAX_PAGE = 500

/** Pages through any paged TMDB endpoint, from page 1 until its last page or TMDB's page cap. */
fun <T : Any, R : Any> tmdbPagedFlow(
    fetch: suspend (page: Int) -> PagedResponse<T>,
    mapper: (T) -> R,
): Flow<PagingData<R>> = paginatedFlow(
    strategy = PageStrategy(startPage = 1),
    pagingConfig = PagingConfig(
        pageSize = TMDB_PAGE_SIZE,
        initialLoadSize = TMDB_PAGE_SIZE,
        enablePlaceholders = false,
    ),
    fetch = { page, _ ->
        val response = fetch(page)
        PagingResult(
            items = response.results,
            endOfPaginationReached = response.isLastPage || page >= TMDB_MAX_PAGE,
        )
    },
    mapper = mapper,
)

/** Empty data that renders as a first-page load, e.g. while waiting for the input of the next pager. */
fun <T : Any> loadingPagingData(): PagingData<T> = PagingData.empty(
    sourceLoadStates = LoadStates(
        refresh = LoadState.Loading,
        prepend = LoadState.NotLoading(endOfPaginationReached = false),
        append = LoadState.NotLoading(endOfPaginationReached = false),
    ),
)
