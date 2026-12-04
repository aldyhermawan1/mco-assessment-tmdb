package com.hermaone.mcoassessmenttmdb.domain.list.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import kotlinx.coroutines.flow.Flow

interface GetMediaListUseCase {
    operator fun invoke(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaListItem>>
}

class GetMediaListUseCaseImpl(
    private val repository: MediaListRepository,
) : GetMediaListUseCase {

    override fun invoke(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaListItem>> =
        repository.getList(mediaType, source)
}
