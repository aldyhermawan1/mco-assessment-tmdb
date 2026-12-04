package com.hermaone.mcoassessmenttmdb.presentation.reviews

import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface ReviewsIntent {
    data object ClickBack : ReviewsIntent
}

/** What happened. The only input of `reduce`. */
sealed interface ReviewsEvent {
    data class TotalLoaded(val total: Int) : ReviewsEvent
}

/** What the UI renders. The reviews themselves come as paging data, beside the state. */
data class ReviewsState(
    val mediaType: MediaType,
    val id: Int,
    /** The movie or show reviewed. */
    val title: String,
    /** Null until the first page arrives. */
    val total: Int? = null,
)

/** One-off actions the UI consumes once. */
sealed interface ReviewsEffect {
    data object NavigateBack : ReviewsEffect
}
