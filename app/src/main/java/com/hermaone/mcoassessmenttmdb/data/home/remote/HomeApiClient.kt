package com.hermaone.mcoassessmenttmdb.data.home.remote

import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.data.home.model.response.GenreListResponse
import com.hermaone.mcoassessmenttmdb.data.home.model.response.MediaItemResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** `type` is TMDB's path segment: `movie` or `tv`. */
interface HomeApiClient {

    @GET("genre/{type}/list")
    suspend fun getGenres(@Path("type") type: String): Response<GenreListResponse>

    @GET("trending/{type}/week")
    suspend fun getTrending(@Path("type") type: String): Response<PagedResponse<MediaItemResponse>>

    @GET("{type}/top_rated")
    suspend fun getTopRated(@Path("type") type: String): Response<PagedResponse<MediaItemResponse>>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(): Response<PagedResponse<MediaItemResponse>>

    /** TMDB has no `tv/upcoming`, so upcoming shows are those first airing from [fromDate] on. */
    @GET("discover/tv")
    suspend fun getUpcomingTv(
        @Query("first_air_date.gte") fromDate: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false,
    ): Response<PagedResponse<MediaItemResponse>>
}
