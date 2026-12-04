package com.hermaone.mcoassessmenttmdb.domain.reviews.usecase

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.reviews.ReviewsRepository
import kotlinx.coroutines.flow.Flow

interface GetReviewsUseCase {
    operator fun invoke(mediaType: MediaType, id: Int, onTotal: (Int) -> Unit): Flow<PagingData<Review>>
}

class GetReviewsUseCaseImpl(
    private val repository: ReviewsRepository,
) : GetReviewsUseCase {

    override fun invoke(mediaType: MediaType, id: Int, onTotal: (Int) -> Unit): Flow<PagingData<Review>> =
        repository.getReviews(mediaType, id, onTotal)
}
