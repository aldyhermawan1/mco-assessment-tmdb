package com.hermaone.mcoassessmenttmdb.data.home.remote

import com.hermaone.mcoassessmenttmdb.core.base.RemoteDataSource
import com.hermaone.mcoassessmenttmdb.core.network.utils.safeApiCall
import com.hermaone.mcoassessmenttmdb.data.home.model.response.GenreResponse
import com.hermaone.mcoassessmenttmdb.data.home.model.response.MediaItemResponse

interface HomeRemoteDataSource : RemoteDataSource {
    suspend fun getGenres(type: String): List<GenreResponse>
    suspend fun getTrending(type: String): List<MediaItemResponse>
    suspend fun getTopRated(type: String): List<MediaItemResponse>
    suspend fun getUpcomingMovies(): List<MediaItemResponse>
    suspend fun getUpcomingTv(fromDate: String): List<MediaItemResponse>
}

class HomeRemoteDataSourceImpl(
    private val apiClient: HomeApiClient,
) : HomeRemoteDataSource {

    override suspend fun getGenres(type: String): List<GenreResponse> =
        safeApiCall { apiClient.getGenres(type) }.genres

    override suspend fun getTrending(type: String): List<MediaItemResponse> =
        safeApiCall { apiClient.getTrending(type) }.results

    override suspend fun getTopRated(type: String): List<MediaItemResponse> =
        safeApiCall { apiClient.getTopRated(type) }.results

    override suspend fun getUpcomingMovies(): List<MediaItemResponse> =
        safeApiCall { apiClient.getUpcomingMovies() }.results

    override suspend fun getUpcomingTv(fromDate: String): List<MediaItemResponse> =
        safeApiCall { apiClient.getUpcomingTv(fromDate) }.results
}
