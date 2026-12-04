package com.hermaone.mcoassessmenttmdb.data.media.local

import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import java.util.concurrent.ConcurrentHashMap

/** The last genre list fetched per media type, kept for the app's lifetime so other screens skip the call. */
class GenreCache {

    private val genres = ConcurrentHashMap<MediaType, List<Genre>>()

    operator fun get(mediaType: MediaType): List<Genre>? = genres[mediaType]

    operator fun set(mediaType: MediaType, value: List<Genre>) {
        genres[mediaType] = value
    }
}
