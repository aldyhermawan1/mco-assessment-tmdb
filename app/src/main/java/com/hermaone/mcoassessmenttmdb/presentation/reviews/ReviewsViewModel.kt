package com.hermaone.mcoassessmenttmdb.presentation.reviews

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.reviews.usecase.GetReviewsUseCase
import kotlinx.coroutines.flow.Flow

class ReviewsViewModel(
    mediaType: MediaType,
    id: Int,
    title: String,
    getReviewsUseCase: GetReviewsUseCase,
) : BaseMviViewModel<ReviewsIntent, ReviewsEvent, ReviewsState, ReviewsEffect>(
    ReviewsState(mediaType, id, title),
) {

    val reviews: Flow<PagingData<Review>> =
        getReviewsUseCase(mediaType, id) { sendEvent(ReviewsEvent.TotalLoaded(it)) }.cachedIn(viewModelScope)

    override fun onIntent(intent: ReviewsIntent) {
        when (intent) {
            ReviewsIntent.ClickBack -> sendEffect(ReviewsEffect.NavigateBack)
        }
    }

    override fun reduce(currentState: ReviewsState, event: ReviewsEvent): ReviewsState = when (event) {
        is ReviewsEvent.TotalLoaded -> currentState.copy(total = event.total)
    }
}
