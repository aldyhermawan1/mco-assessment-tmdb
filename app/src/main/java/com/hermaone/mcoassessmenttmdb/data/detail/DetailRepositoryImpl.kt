package com.hermaone.mcoassessmenttmdb.data.detail

import com.hermaone.mcoassessmenttmdb.data.detail.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.detail.mapper.toDomainOrNull
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.detail.DetailRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

class DetailRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
) : DetailRepository {

    override suspend fun getDetail(mediaType: MediaType, id: Int): MediaDetail =
        remoteDataSource.getDetail(mediaType, id).toDomain()

    override suspend fun getVideos(mediaType: MediaType, id: Int): List<Video> =
        remoteDataSource.getVideos(mediaType, id).mapNotNull { it.toDomainOrNull() }

    override suspend fun getReviews(mediaType: MediaType, id: Int): ReviewsPreview {
        val page = remoteDataSource.getReviews(mediaType, id, page = 1)
        return ReviewsPreview(
            totalResults = page.totalResults,
            reviews = page.results.map { it.toDomain() },
        )
    }
}
