package com.hermaone.mcoassessmenttmdb.data.list

import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.pagination.model.PagingResult
import com.hermaone.mcoassessmenttmdb.core.pagination.paginatedFlow
import com.hermaone.mcoassessmenttmdb.core.pagination.strategy.PageStrategy
import com.hermaone.mcoassessmenttmdb.data.list.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.list.remote.MediaListRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MediaListRepositoryImpl(
    override val remoteDataSource: MediaListRemoteDataSource,
) : MediaListRepository {

    override fun getList(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaListItem>> {
        val type = mediaType.path
        // Fixed when the list opens, so every page agrees on what "upcoming" means
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return paginatedFlow(
            strategy = PageStrategy(startPage = 1),
            pagingConfig = PagingConfig(
                pageSize = TMDB_PAGE_SIZE,
                initialLoadSize = TMDB_PAGE_SIZE,
                enablePlaceholders = false,
            ),
            fetch = { page, _ ->
                val response = when (source) {
                    is MediaListSource.ByGenre -> remoteDataSource.getByGenre(type, source.genre.id, page)
                    is MediaListSource.Section -> when (source.section) {
                        HomeSection.TRENDING -> remoteDataSource.getTrending(type, page)
                        HomeSection.TOP_RATED -> remoteDataSource.getTopRated(type, page)
                        HomeSection.UPCOMING -> when (mediaType) {
                            MediaType.MOVIE -> remoteDataSource.getUpcomingMovies(page)
                            MediaType.TV -> remoteDataSource.getUpcomingTv(today, page)
                        }
                    }
                }
                PagingResult(
                    items = response.results,
                    endOfPaginationReached = response.isLastPage || page >= TMDB_MAX_PAGE,
                )
            },
            mapper = { it.toDomain() },
        )
    }

    private val MediaType.path: String
        get() = when (this) {
            MediaType.MOVIE -> "movie"
            MediaType.TV -> "tv"
        }

    private companion object {
        // Both fixed by TMDB
        const val TMDB_PAGE_SIZE = 20
        const val TMDB_MAX_PAGE = 500
    }
}
