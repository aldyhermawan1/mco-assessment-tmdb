package com.hermaone.mcoassessmenttmdb.domain.favorite

import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun observeFavorites(mediaType: MediaType): Flow<List<MediaItem>>
    fun observeIsFavorite(mediaType: MediaType, id: Int): Flow<Boolean>
    suspend fun add(mediaType: MediaType, item: MediaItem)
    suspend fun remove(mediaType: MediaType, id: Int)
}
