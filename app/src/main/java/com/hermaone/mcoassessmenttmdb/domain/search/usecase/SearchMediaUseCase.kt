package com.hermaone.mcoassessmenttmdb.domain.search.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.SearchRepository
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import kotlinx.coroutines.flow.Flow

interface SearchMediaUseCase {
    operator fun invoke(mediaType: MediaType, query: String): Flow<PagingData<SearchResult>>
}

class SearchMediaUseCaseImpl(
    private val repository: SearchRepository,
) : SearchMediaUseCase {

    override fun invoke(mediaType: MediaType, query: String): Flow<PagingData<SearchResult>> =
        repository.search(mediaType, query)
}
