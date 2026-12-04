package com.hermaone.mcoassessmenttmdb.data.detail.model.response

import com.hermaone.mcoassessmenttmdb.data.media.model.response.GenreResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /movie/{id}` or `GET /tv/{id}`. Movies send `title`, `release_date`, `runtime`, `budget`
 * and `revenue`; TV shows send `name`, `first_air_date`, `episode_run_time`, seasons and networks.
 */
@Serializable
data class MediaDetailResponse(
    @SerialName("id")
    val id: Int,
    @SerialName("title")
    val title: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("tagline")
    val tagline: String? = null,
    @SerialName("overview")
    val overview: String? = null,
    @SerialName("poster_path")
    val posterPath: String? = null,
    @SerialName("backdrop_path")
    val backdropPath: String? = null,
    @SerialName("release_date")
    val releaseDate: String? = null,
    @SerialName("first_air_date")
    val firstAirDate: String? = null,
    @SerialName("runtime")
    val runtime: Int? = null,
    @SerialName("episode_run_time")
    val episodeRunTime: List<Int> = emptyList(),
    @SerialName("status")
    val status: String? = null,
    @SerialName("vote_average")
    val voteAverage: Double? = null,
    @SerialName("vote_count")
    val voteCount: Int? = null,
    @SerialName("genres")
    val genres: List<GenreResponse> = emptyList(),
    @SerialName("original_language")
    val originalLanguage: String? = null,
    @SerialName("budget")
    val budget: Long? = null,
    @SerialName("revenue")
    val revenue: Long? = null,
    @SerialName("number_of_seasons")
    val numberOfSeasons: Int? = null,
    @SerialName("number_of_episodes")
    val numberOfEpisodes: Int? = null,
    @SerialName("networks")
    val networks: List<NetworkResponse> = emptyList(),
)

@Serializable
data class NetworkResponse(
    @SerialName("name")
    val name: String? = null,
)

/** `GET /{type}/{id}/videos`. Not paginated. */
@Serializable
data class VideoListResponse(
    @SerialName("results")
    val results: List<VideoResponse> = emptyList(),
)

@Serializable
data class VideoResponse(
    @SerialName("key")
    val key: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("site")
    val site: String? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("official")
    val official: Boolean = false,
)

/** One item of `GET /{type}/{id}/reviews`. */
@Serializable
data class ReviewResponse(
    @SerialName("id")
    val id: String,
    @SerialName("author")
    val author: String? = null,
    @SerialName("author_details")
    val authorDetails: AuthorDetailsResponse? = null,
    @SerialName("content")
    val content: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
)

@Serializable
data class AuthorDetailsResponse(
    @SerialName("name")
    val name: String? = null,
    @SerialName("username")
    val username: String? = null,
    @SerialName("avatar_path")
    val avatarPath: String? = null,
    @SerialName("rating")
    val rating: Double? = null,
)
