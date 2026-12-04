package com.hermaone.mcoassessmenttmdb.domain.search

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import kotlinx.coroutines.flow.Flow

interface SearchRepository : BaseRepository {
    fun search(mediaType: MediaType, query: String): Flow<PagingData<MediaItem>>
}
