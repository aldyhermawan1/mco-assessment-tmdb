package com.hermaone.mcoassessmenttmdb.data.list.model.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Movies send `title` and `release_date`, TV shows send `name` and `first_air_date`. */
@Serializable
data class MediaListItemResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("title")
    val title: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    @SerialName("first_air_date")
    val firstAirDate: String? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("vote_count")
    val voteCount: Int? = null,
    @SerialName("overview")
    val overview: String? = null,
    @SerialName("genre_ids")
    val genreIds: List<Int> = emptyList(),
)
