package com.hermaone.mcoassessmenttmdb.domain.list.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import kotlinx.coroutines.flow.Flow

interface GetMediaListUseCase {
    operator fun invoke(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaItem>>
}

class GetMediaListUseCaseImpl(
    private val repository: MediaListRepository,
) : GetMediaListUseCase {

    override fun invoke(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaItem>> =
        repository.getList(mediaType, source)
}
