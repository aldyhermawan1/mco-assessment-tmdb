package com.hermaone.mcoassessmenttmdb.data.list.remote

import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.data.list.model.response.MediaListItemResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** The Home rail endpoints, paged, plus discover by genre. `type` is TMDB's path segment: `movie` or `tv`. */
interface MediaListApiClient {

    @GET("trending/{type}/week")
    suspend fun getTrending(
        @Path("type") type: String,
        @Query("page") page: Int,
    ): Response<PagedResponse<MediaListItemResponse>>

    @GET("{type}/top_rated")
    suspend fun getTopRated(
        @Path("type") type: String,
        @Query("page") page: Int,
    ): Response<PagedResponse<MediaListItemResponse>>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("page") page: Int,
    ): Response<PagedResponse<MediaListItemResponse>>

    /** TMDB has no `tv/upcoming`, so upcoming shows are those first airing from [fromDate] on. */
    @GET("discover/tv")
    suspend fun getUpcomingTv(
        @Query("first_air_date.gte") fromDate: String,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false,
    ): Response<PagedResponse<MediaListItemResponse>>

    @GET("discover/{type}")
    suspend fun getByGenre(
        @Path("type") type: String,
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false,
    ): Response<PagedResponse<MediaListItemResponse>>
}
