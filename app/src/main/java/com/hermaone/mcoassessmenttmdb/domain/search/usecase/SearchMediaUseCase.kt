package com.hermaone.mcoassessmenttmdb.domain.search.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.SearchRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface SearchMediaUseCase {
    operator fun invoke(mediaType: MediaType, query: String): Flow<PagingData<MediaItem>>
}

class SearchMediaUseCaseImpl(
    private val repository: SearchRepository,
) : SearchMediaUseCase {

    override fun invoke(mediaType: MediaType, query: String): Flow<PagingData<MediaItem>> =
        repository.search(mediaType, query)
}
