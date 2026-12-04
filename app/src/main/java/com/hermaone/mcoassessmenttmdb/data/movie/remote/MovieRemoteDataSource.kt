package com.hermaone.mcoassessmenttmdb.data.movie.remote

import com.hermaone.mcoassessmenttmdb.core.base.RemoteDataSource
import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.core.network.utils.safeApiCall
import com.hermaone.mcoassessmenttmdb.data.movie.model.response.MovieItemResponse

interface MovieRemoteDataSource : RemoteDataSource {
    suspend fun discoverMovies(page: Int, genreId: Int? = null): PagedResponse<MovieItemResponse>
}

class MovieRemoteDataSourceImpl(
    private val apiClient: MovieApiClient,
) : MovieRemoteDataSource {

    override suspend fun discoverMovies(page: Int, genreId: Int?): PagedResponse<MovieItemResponse> =
        safeApiCall { apiClient.discoverMovies(page = page, genreId = genreId) }
}