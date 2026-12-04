package com.hermaone.mcoassessmenttmdb.domain.list

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import kotlinx.coroutines.flow.Flow

interface MediaListRepository : BaseRepository {
    fun getList(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaListItem>>
}
