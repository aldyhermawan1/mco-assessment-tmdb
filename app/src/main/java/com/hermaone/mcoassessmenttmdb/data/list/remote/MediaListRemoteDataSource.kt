package com.hermaone.mcoassessmenttmdb.data.list.remote

import com.hermaone.mcoassessmenttmdb.core.base.RemoteDataSource
import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.core.network.utils.safeApiCall
import com.hermaone.mcoassessmenttmdb.data.list.model.response.MediaListItemResponse

private typealias Page = PagedResponse<MediaListItemResponse>

interface MediaListRemoteDataSource : RemoteDataSource {
    suspend fun getTrending(type: String, page: Int): Page
    suspend fun getTopRated(type: String, page: Int): Page
    suspend fun getUpcomingMovies(page: Int): Page
    suspend fun getUpcomingTv(fromDate: String, page: Int): Page
    suspend fun getByGenre(type: String, genreId: Int, page: Int): Page
}

class MediaListRemoteDataSourceImpl(
    private val apiClient: MediaListApiClient,
) : MediaListRemoteDataSource {

    override suspend fun getTrending(type: String, page: Int): Page =
        safeApiCall { apiClient.getTrending(type, page) }

    override suspend fun getTopRated(type: String, page: Int): Page =
        safeApiCall { apiClient.getTopRated(type, page) }

    override suspend fun getUpcomingMovies(page: Int): Page =
        safeApiCall { apiClient.getUpcomingMovies(page) }

    override suspend fun getUpcomingTv(fromDate: String, page: Int): Page =
        safeApiCall { apiClient.getUpcomingTv(fromDate = fromDate, page = page) }

    override suspend fun getByGenre(type: String, genreId: Int, page: Int): Page =
        safeApiCall { apiClient.getByGenre(type = type, genreId = genreId, page = page) }
}
