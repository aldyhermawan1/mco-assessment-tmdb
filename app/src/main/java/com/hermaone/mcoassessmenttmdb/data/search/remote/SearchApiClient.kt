package com.hermaone.mcoassessmenttmdb.data.search.remote

import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.data.search.model.response.SearchItemResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** `type` is TMDB's path segment: `movie` or `tv`. */
interface SearchApiClient {

    @GET("search/{type}")
    suspend fun search(
        @Path("type") type: String,
        @Query("query") query: String,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean = false,
    ): Response<PagedResponse<SearchItemResponse>>
}
