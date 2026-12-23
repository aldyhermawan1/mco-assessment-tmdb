package com.hermaone.mcoassessmenttmdb.data.favorite.local

import androidx.room.Entity
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** TMDB ids are only unique per media type, so the key needs both. */
@Entity(tableName = "favorites", primaryKeys = ["id", "mediaType"])
data class FavoriteEntity(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double?,
    val addedAt: Long,
)

fun FavoriteEntity.toDomain() = MediaItem(id, title, posterUrl, releaseDate, rating)

fun MediaItem.toFavoriteEntity(mediaType: MediaType) = FavoriteEntity(
    id = id,
    mediaType = mediaType,
    title = title,
    posterUrl = posterUrl,
    releaseDate = releaseDate,
    rating = rating,
    addedAt = System.currentTimeMillis(),
)
