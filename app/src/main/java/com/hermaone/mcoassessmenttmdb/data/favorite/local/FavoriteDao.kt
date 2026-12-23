package com.hermaone.mcoassessmenttmdb.data.favorite.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE mediaType = :mediaType ORDER BY addedAt DESC")
    fun observeAll(mediaType: MediaType): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id AND mediaType = :mediaType)")
    fun observeIsFavorite(id: Int, mediaType: MediaType): Flow<Boolean>

    @Upsert
    suspend fun upsert(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id AND mediaType = :mediaType")
    suspend fun delete(id: Int, mediaType: MediaType)
}
