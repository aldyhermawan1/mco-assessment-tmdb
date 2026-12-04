package com.hermaone.mcoassessmenttmdb.data.list

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.pagination.tmdbPagedFlow
import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.flow.Flow

class MediaListRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
) : MediaListRepository {

    override fun getList(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaItem>> =
        tmdbPagedFlow(
            fetch = { page ->
                when (source) {
                    is MediaListSource.Section -> remoteDataSource.getSection(mediaType, source.section, page)
                    is MediaListSource.ByGenre -> remoteDataSource.getByGenre(mediaType, source.genre.id, page)
                }
            },
            mapper = { it.toDomain() },
        )
}
