package com.hermaone.mcoassessmenttmdb.data.search

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.network.utils.TmdbImage
import com.hermaone.mcoassessmenttmdb.core.pagination.tmdbPagedFlow
import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.SearchRepository
import kotlinx.coroutines.flow.Flow

class SearchRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
) : SearchRepository {

    override fun search(mediaType: MediaType, query: String): Flow<PagingData<MediaItem>> =
        tmdbPagedFlow(
            fetch = { page -> remoteDataSource.search(mediaType, query, page) },
            // Result rows show a small poster
            mapper = { it.toDomain(TmdbImage.Size.W185) },
        )
}
