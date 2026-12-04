package com.hermaone.mcoassessmenttmdb.domain.home

import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType

interface HomeRepository : BaseRepository {
    suspend fun getGenres(mediaType: MediaType): List<Genre>
    suspend fun getSection(mediaType: MediaType, section: HomeSection): List<MediaItem>
}
