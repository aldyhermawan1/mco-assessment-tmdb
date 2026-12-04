package com.hermaone.mcoassessmenttmdb.domain.detail.usecase

import com.hermaone.mcoassessmenttmdb.domain.detail.DetailRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** The first few reviews shown on the Detail screen, with the total for "See all". */
interface GetReviewsPreviewUseCase {
    suspend operator fun invoke(mediaType: MediaType, id: Int): ReviewsPreview
}

class GetReviewsPreviewUseCaseImpl(
    private val repository: DetailRepository,
) : GetReviewsPreviewUseCase {

    override suspend fun invoke(mediaType: MediaType, id: Int): ReviewsPreview {
        val preview = repository.getReviews(mediaType, id)
        return preview.copy(reviews = preview.reviews.take(PREVIEW_SIZE))
    }

    private companion object {
        const val PREVIEW_SIZE = 3
    }
}
