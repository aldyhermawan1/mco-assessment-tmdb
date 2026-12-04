package com.hermaone.mcoassessmenttmdb.domain.home

import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType

interface HomeRepository : BaseRepository {
    /** Always fetches, and refreshes the cache [getCachedGenres] reads. */
    suspend fun getGenres(mediaType: MediaType): List<Genre>

    /** The genres Home already loaded, fetched only when there are none yet (e.g. after process death). */
    suspend fun getCachedGenres(mediaType: MediaType): List<Genre>
    suspend fun getSection(mediaType: MediaType, section: HomeSection): List<MediaItem>
}
