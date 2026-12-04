package com.hermaone.mcoassessmenttmdb.data.media.remote

import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.MediaDetailResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.ReviewResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.VideoListResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.GenreListResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.MediaItemResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

private typealias ApiPage = Response<PagedResponse<MediaItemResponse>>

/** Every TMDB movie and TV list the app reads. `type` is TMDB's path segment: `movie` or `tv`. */
interface MediaApiClient {

    @GET("genre/{type}/list")
    suspend fun getGenres(@Path("type") type: String): Response<GenreListResponse>

    @GET("trending/{type}/week")
    suspend fun getTrending(@Path("type") type: String, @Query("page") page: Int): ApiPage

    @GET("{type}/top_rated")
    suspend fun getTopRated(@Path("type") type: String, @Query("page") page: Int): ApiPage

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(@Query("page") page: Int): ApiPage

    /** Filters left null are not sent. */
    @GET("discover/{type}")
    suspend fun discover(
        @Path("type") type: String,
        @Query("page") page: Int,
        @Query("with_genres") genreId: Int? = null,
        @Query("first_air_date.gte") firstAirDateFrom: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false,
    ): ApiPage

    @GET("search/{type}")
    suspend fun search(
        @Path("type") type: String,
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean = false,
    ): ApiPage

    @GET("{type}/{id}")
    suspend fun getDetail(@Path("type") type: String, @Path("id") id: Int): Response<MediaDetailResponse>

    @GET("{type}/{id}/videos")
    suspend fun getVideos(@Path("type") type: String, @Path("id") id: Int): Response<VideoListResponse>

    @GET("{type}/{id}/reviews")
    suspend fun getReviews(
        @Path("type") type: String,
        @Path("id") id: Int,
        @Query("page") page: Int,
    ): Response<PagedResponse<ReviewResponse>>
}
