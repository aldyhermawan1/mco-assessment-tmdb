package com.hermaone.mcoassessmenttmdb.data.reviews

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.pagination.tmdbPagedFlow
import com.hermaone.mcoassessmenttmdb.data.detail.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.reviews.ReviewsRepository
import kotlinx.coroutines.flow.Flow

class ReviewsRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
) : ReviewsRepository {

    override fun getReviews(mediaType: MediaType, id: Int, onTotal: (Int) -> Unit): Flow<PagingData<Review>> =
        tmdbPagedFlow(
            fetch = { page -> remoteDataSource.getReviews(mediaType, id, page).also { onTotal(it.totalResults) } },
            mapper = { it.toDomain() },
        )
}
