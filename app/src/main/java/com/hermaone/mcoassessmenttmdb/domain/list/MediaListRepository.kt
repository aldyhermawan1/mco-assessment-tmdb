package com.hermaone.mcoassessmenttmdb.domain.list

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import kotlinx.coroutines.flow.Flow

interface MediaListRepository : BaseRepository {
    fun getList(mediaType: MediaType, source: MediaListSource): Flow<PagingData<MediaItem>>
}
