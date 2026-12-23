package com.hermaone.mcoassessmenttmdb.presentation.detail

import androidx.lifecycle.viewModelScope
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.core.state.isSuccess
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetMediaDetailUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetReviewsPreviewUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetTrailerUseCase
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DetailViewModel(
    mediaType: MediaType,
    id: Int,
    private val getMediaDetailUseCase: GetMediaDetailUseCase,
    private val getTrailerUseCase: GetTrailerUseCase,
    private val getReviewsPreviewUseCase: GetReviewsPreviewUseCase,
    private val favoriteRepository: FavoriteRepository,
) : BaseMviViewModel<DetailIntent, DetailEvent, DetailState, DetailEffect>(DetailState(mediaType, id)) {

    private val jobs = mutableMapOf<Part, Job>()

    init {
        // In parallel: each part replaces its own shimmer as soon as it arrives
        Part.entries.forEach(::load)
        viewModelScope.launch {
            favoriteRepository.observeIsFavorite(mediaType, id)
                .startMviFlow { sendEvent(DetailEvent.FavoriteChanged(it)) }
        }
    }

    override fun onIntent(intent: DetailIntent) {
        val current = state.value
        when (intent) {
            DetailIntent.ClickBack -> sendEffect(DetailEffect.NavigateBack)
            DetailIntent.Retry -> Part.entries.filterNot { it.isLoaded(current) }.forEach(::load)
            DetailIntent.RetryReviews -> load(Part.REVIEWS)
            DetailIntent.PlayTrailer -> sendEvent(DetailEvent.PlaybackChanged(TrailerPlayback.PLAYING))
            DetailIntent.TrailerFailed -> sendEvent(DetailEvent.PlaybackChanged(TrailerPlayback.FAILED))
            DetailIntent.WatchOnYouTube -> {
                val trailer = (current.trailer as? ScreenState.Success)?.data ?: return
                sendEffect(DetailEffect.OpenUrl(trailer.watchUrl))
            }

            is DetailIntent.ClickGenre -> {
                stopTrailer()
                sendEffect(DetailEffect.NavigateToGenre(current.mediaType, intent.genre))
            }

            DetailIntent.ClickSeeAllReviews -> {
                stopTrailer()
                val title = (current.detail as? ScreenState.Success)?.data?.title.orEmpty()
                sendEffect(DetailEffect.NavigateToReviews(current.mediaType, current.id, title))
            }

            DetailIntent.ToggleFavorite -> toggleFavorite(current)
        }
    }

    override fun reduce(currentState: DetailState, event: DetailEvent): DetailState = when (event) {
        is DetailEvent.DetailChanged -> currentState.copy(detail = event.detail)
        is DetailEvent.TrailerChanged -> currentState.copy(trailer = event.trailer)
        is DetailEvent.ReviewsChanged -> currentState.copy(reviews = event.reviews)
        is DetailEvent.PlaybackChanged -> currentState.copy(playback = event.playback)
        is DetailEvent.FavoriteChanged -> currentState.copy(isFavorite = event.isFavorite)
    }

    /** Only writes: the new value comes back through the observed flow. */
    private fun toggleFavorite(current: DetailState) {
        val detail = (current.detail as? ScreenState.Success)?.data ?: return
        viewModelScope.launch {
            startMviSuspend {
                if (current.isFavorite) {
                    favoriteRepository.remove(current.mediaType, current.id)
                } else {
                    val item = MediaItem(
                        id = detail.id,
                        title = detail.title,
                        posterUrl = detail.posterUrl,
                        releaseDate = detail.releaseDate,
                        rating = detail.rating,
                    )
                    favoriteRepository.add(current.mediaType, item)
                }
            }
        }
    }

    /** Leaving the screen releases the player, so it must not start by itself again on return. */
    private fun stopTrailer() {
        if (state.value.playback == TrailerPlayback.PLAYING) {
            sendEvent(DetailEvent.PlaybackChanged(TrailerPlayback.IDLE))
        }
    }

    private fun load(part: Part) {
        val [mediaType, id] = state.value.let { it.mediaType to it.id }
        when (part) {
            Part.DETAIL -> load(part, { sendEvent(DetailEvent.DetailChanged(it)) }) {
                getMediaDetailUseCase(mediaType, id)
            }

            Part.TRAILER -> load(part, { sendEvent(DetailEvent.TrailerChanged(it)) }) {
                getTrailerUseCase(mediaType, id)
            }

            Part.REVIEWS -> load(part, { sendEvent(DetailEvent.ReviewsChanged(it)) }) {
                getReviewsPreviewUseCase(mediaType, id)
            }
        }
    }

    private fun <T> load(part: Part, emit: (ScreenState<T>) -> Unit, fetch: suspend () -> T) {
        jobs[part]?.cancel()
        jobs[part] = viewModelScope.launch {
            startMviSuspend(
                onLoading = { emit(ScreenState.loading()) },
                onError = { emit(ScreenState.error(it)) },
                onSuccess = { emit(ScreenState.success(it)) },
                block = fetch,
            )
        }
    }

    /** One call of the screen. */
    private enum class Part {
        DETAIL, TRAILER, REVIEWS;

        fun isLoaded(state: DetailState): Boolean = when (this) {
            DETAIL -> state.detail.isSuccess()
            TRAILER -> state.trailer.isSuccess()
            REVIEWS -> state.reviews.isSuccess()
        }
    }
}
