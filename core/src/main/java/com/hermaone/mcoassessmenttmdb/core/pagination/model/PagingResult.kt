package com.hermaone.mcoassessmenttmdb.core.pagination.model

/**
 * One fetched page. Set [endOfPaginationReached] when the API says so (TMDB sends `total_pages`);
 * left null, a page shorter than the requested size is treated as the last one.
 */
data class PagingResult<T>(
    val items: List<T>,
    val endOfPaginationReached: Boolean? = null,
)
