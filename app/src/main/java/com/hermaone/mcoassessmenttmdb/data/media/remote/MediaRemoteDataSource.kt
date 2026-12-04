package com.hermaone.mcoassessmenttmdb.data.media.remote

import com.hermaone.mcoassessmenttmdb.core.base.RemoteDataSource
import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.core.network.utils.safeApiCall
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.MediaDetailResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.ReviewResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.VideoResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.GenreResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.MediaItemResponse
import com.hermaone.mcoassessmenttmdb.data.media.path
import com.hermaone.mcoassessmenttmdb.data.media.todayIso
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

private typealias MediaPage = PagedResponse<MediaItemResponse>

interface MediaRemoteDataSource : RemoteDataSource {
    suspend fun getGenres(mediaType: MediaType): List<GenreResponse>

    /** One page of a Home section: the rail shows page 1, its full list pages through all. */
    suspend fun getSection(mediaType: MediaType, section: HomeSection, page: Int): MediaPage

    suspend fun getByGenre(mediaType: MediaType, genreId: Int, page: Int): MediaPage

    suspend fun search(mediaType: MediaType, query: String, page: Int): MediaPage

    suspend fun getDetail(mediaType: MediaType, id: Int): MediaDetailResponse

    suspend fun getVideos(mediaType: MediaType, id: Int): List<VideoResponse>

    suspend fun getReviews(mediaType: MediaType, id: Int, page: Int): PagedResponse<ReviewResponse>
}

class MediaRemoteDataSourceImpl(
    private val apiClient: MediaApiClient,
) : MediaRemoteDataSource {

    override suspend fun getGenres(mediaType: MediaType): List<GenreResponse> =
        safeApiCall { apiClient.getGenres(mediaType.path) }.genres

    override suspend fun getSection(mediaType: MediaType, section: HomeSection, page: Int): MediaPage =
        safeApiCall {
            when (section) {
                HomeSection.TRENDING -> apiClient.getTrending(mediaType.path, page)
                HomeSection.TOP_RATED -> apiClient.getTopRated(mediaType.path, page)
                HomeSection.UPCOMING -> when (mediaType) {
                    MediaType.MOVIE -> apiClient.getUpcomingMovies(page)
                    // TMDB has no tv/upcoming, so upcoming shows are those first airing from today on
                    MediaType.TV -> apiClient.discover(mediaType.path, page, firstAirDateFrom = todayIso())
                }
            }
        }

    override suspend fun getByGenre(mediaType: MediaType, genreId: Int, page: Int): MediaPage =
        safeApiCall { apiClient.discover(mediaType.path, page, genreId = genreId) }

    override suspend fun search(mediaType: MediaType, query: String, page: Int): MediaPage =
        safeApiCall { apiClient.search(type = mediaType.path, query = query, page = page) }

    override suspend fun getDetail(mediaType: MediaType, id: Int): MediaDetailResponse =
        safeApiCall { apiClient.getDetail(mediaType.path, id) }

    override suspend fun getVideos(mediaType: MediaType, id: Int): List<VideoResponse> =
        safeApiCall { apiClient.getVideos(mediaType.path, id) }.results

    override suspend fun getReviews(mediaType: MediaType, id: Int, page: Int): PagedResponse<ReviewResponse> =
        safeApiCall { apiClient.getReviews(mediaType.path, id, page) }
}
