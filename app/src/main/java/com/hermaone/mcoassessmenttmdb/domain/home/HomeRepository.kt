package com.hermaone.mcoassessmenttmdb.domain.home

import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

interface HomeRepository : BaseRepository {
    suspend fun getSection(mediaType: MediaType, section: HomeSection): List<MediaItem>
}
