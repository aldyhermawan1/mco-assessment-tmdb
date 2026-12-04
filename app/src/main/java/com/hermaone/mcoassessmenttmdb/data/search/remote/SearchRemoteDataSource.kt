package com.hermaone.mcoassessmenttmdb.data.search.remote

import com.hermaone.mcoassessmenttmdb.core.base.RemoteDataSource
import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.core.network.utils.safeApiCall
import com.hermaone.mcoassessmenttmdb.data.search.model.response.SearchItemResponse

interface SearchRemoteDataSource : RemoteDataSource {
    suspend fun search(type: String, query: String, page: Int): PagedResponse<SearchItemResponse>
}

class SearchRemoteDataSourceImpl(
    private val apiClient: SearchApiClient,
) : SearchRemoteDataSource {

    override suspend fun search(type: String, query: String, page: Int): PagedResponse<SearchItemResponse> =
        safeApiCall { apiClient.search(type = type, query = query, page = page) }
}
