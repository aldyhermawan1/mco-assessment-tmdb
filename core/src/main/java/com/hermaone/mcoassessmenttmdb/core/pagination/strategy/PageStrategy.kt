package com.hermaone.mcoassessmenttmdb.core.pagination.strategy

import com.hermaone.mcoassessmenttmdb.core.pagination.isLastPage
import com.hermaone.mcoassessmenttmdb.core.pagination.model.PagingResult

/**
 * The page number is the key, which is how every paged TMDB endpoint works.
 * Example, starting from page 1:
 * page = 1 -> prevKey = null, nextKey = 2
 * page = 2 -> prevKey = 1,    nextKey = 3
 * page = N (last) -> prevKey = N - 1, nextKey = null
 */
class PageStrategy(
    private val startPage: Int = 1,
    private val refreshPolicy: PagingRefreshPolicy = PagingRefreshPolicy.RESET_TO_INITIAL,
) : PaginationStrategy<Int> {
    override val initialKey = startPage

    override fun prevKey(key: Int, loadSize: Int, result: PagingResult<*>) =
        if (key <= startPage) null else key - 1

    override fun nextKey(key: Int, loadSize: Int, result: PagingResult<*>) =
        if (result.isLastPage(loadSize)) null else key + 1

    override fun refreshKey(prevKey: Int?, nextKey: Int?, pageSize: Int) =
        when (refreshPolicy) {
            PagingRefreshPolicy.RESET_TO_INITIAL -> initialKey
            PagingRefreshPolicy.PRESERVE_POSITION -> prevKey?.plus(1) ?: nextKey?.minus(1)
        }
}
