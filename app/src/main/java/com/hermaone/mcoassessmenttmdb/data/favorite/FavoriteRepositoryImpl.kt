package com.hermaone.mcoassessmenttmdb.data.favorite

import com.hermaone.mcoassessmenttmdb.data.favorite.local.FavoriteDao
import com.hermaone.mcoassessmenttmdb.data.favorite.local.toDomain
import com.hermaone.mcoassessmenttmdb.data.favorite.local.toFavoriteEntity
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(private val dao: FavoriteDao) : FavoriteRepository {

    override fun observeFavorites(mediaType: MediaType): Flow<List<MediaItem>> =
        dao.observeAll(mediaType).map { list -> list.map { it.toDomain() } }

    override fun observeIsFavorite(mediaType: MediaType, id: Int): Flow<Boolean> =
        dao.observeIsFavorite(id, mediaType)

    override suspend fun add(mediaType: MediaType, item: MediaItem) =
        dao.upsert(item.toFavoriteEntity(mediaType))

    override suspend fun remove(mediaType: MediaType, id: Int) = dao.delete(id, mediaType)
}
