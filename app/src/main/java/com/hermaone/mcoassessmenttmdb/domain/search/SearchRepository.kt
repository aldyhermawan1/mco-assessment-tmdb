package com.hermaone.mcoassessmenttmdb.domain.search

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import kotlinx.coroutines.flow.Flow

interface SearchRepository : BaseRepository {
    fun search(mediaType: MediaType, query: String): Flow<PagingData<SearchResult>>
}
