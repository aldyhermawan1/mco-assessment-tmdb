package com.hermaone.mcoassessmenttmdb.domain.media

import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

interface GenreRepository : BaseRepository {
    /** Always fetches, and refreshes the cache [getCachedGenres] reads. */
    suspend fun getGenres(mediaType: MediaType): List<Genre>

    /** The genres already loaded (by Home), fetched only when there are none yet (e.g. after process death). */
    suspend fun getCachedGenres(mediaType: MediaType): List<Genre>
}
