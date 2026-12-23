package com.hermaone.mcoassessmenttmdb.presentation.detail

import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.ScreenError
import com.hermaone.mcoassessmenttmdb.presentation.common.toScreenError

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface DetailIntent {
    data object ClickBack : DetailIntent

    /** Reloads every part that failed. */
    data object Retry : DetailIntent
    data object RetryReviews : DetailIntent
    data object PlayTrailer : DetailIntent

    /** The player could not play the trailer, e.g. its owner blocks embedding. */
    data object TrailerFailed : DetailIntent
    data object WatchOnYouTube : DetailIntent
    data class ClickGenre(val genre: Genre) : DetailIntent
    data object ClickSeeAllReviews : DetailIntent
    data object ToggleFavorite : DetailIntent
}

/** What happened. The only input of `reduce`. */
sealed interface DetailEvent {
    data class DetailChanged(val detail: ScreenState<MediaDetail>) : DetailEvent
    data class TrailerChanged(val trailer: ScreenState<Video?>) : DetailEvent
    data class ReviewsChanged(val reviews: ScreenState<ReviewsPreview>) : DetailEvent
    data class PlaybackChanged(val playback: TrailerPlayback) : DetailEvent
    data class FavoriteChanged(val isFavorite: Boolean) : DetailEvent
}

/** The trailer shows as a thumbnail until the user taps Play: nothing plays on its own. */
enum class TrailerPlayback { IDLE, PLAYING, FAILED }

/**
 * What the UI renders. Each part has its own call and its own state, so a part shows as soon as
 * its response arrives, without waiting for the others.
 */
data class DetailState(
    val mediaType: MediaType,
    val id: Int,
    /** Title, poster, genres, overview and facts. */
    val detail: ScreenState<MediaDetail> = ScreenState.Loading,
    /** Success with null when the title has no trailer: the backdrop shows instead. */
    val trailer: ScreenState<Video?> = ScreenState.Loading,
    val reviews: ScreenState<ReviewsPreview> = ScreenState.Loading,
    val playback: TrailerPlayback = TrailerPlayback.IDLE,
    /** Read from Room, so it stays in step with the home screen. */
    val isFavorite: Boolean = false,
) {
    /**
     * Set when the primary info failed, as the rest means little without it, or when the token
     * is rejected. A failed trailer or reviews call only affects its own part.
     */
    val fullScreenError: ScreenError?
        get() {
            val errors = listOf(detail, trailer, reviews).mapNotNull { it.toScreenError() }
            return when {
                ScreenError.UNAUTHORIZED in errors -> ScreenError.UNAUTHORIZED
                else -> detail.toScreenError()
            }
        }
}

/** One-off actions the UI consumes once. */
sealed interface DetailEffect {
    data object NavigateBack : DetailEffect
    data class NavigateToGenre(val mediaType: MediaType, val genre: Genre) : DetailEffect
    data class NavigateToReviews(val mediaType: MediaType, val id: Int, val title: String) : DetailEffect
    data class OpenUrl(val url: String) : DetailEffect
}
