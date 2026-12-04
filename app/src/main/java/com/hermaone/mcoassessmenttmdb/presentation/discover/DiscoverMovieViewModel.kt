package com.hermaone.mcoassessmenttmdb.presentation.discover

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import com.hermaone.mcoassessmenttmdb.domain.movie.usecase.GetDiscoverMoviesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class DiscoverMovieViewModel(
    private val getDiscoverMoviesUseCase: GetDiscoverMoviesUseCase,
) : BaseMviViewModel<DiscoverMovieIntent, DiscoverMovieEvent, DiscoverMovieState, DiscoverMovieEffect>(
    DiscoverMovieState()
) {

    /** A new pager starts whenever the genre changes or a refresh is requested. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val movies: Flow<PagingData<Movie>> = state
        .map { it.genreId to it.refreshSignal }
        .distinctUntilChanged()
        .flatMapLatest { (genreId, _) -> getDiscoverMoviesUseCase(genreId) }
        .cachedIn(viewModelScope)

    override fun onIntent(intent: DiscoverMovieIntent) {
        when (intent) {
            is DiscoverMovieIntent.SelectGenre ->
                sendEvent(DiscoverMovieEvent.GenreChanged(intent.genreId, intent.genreName))

            DiscoverMovieIntent.Refresh -> sendEvent(DiscoverMovieEvent.RefreshRequested)

            is DiscoverMovieIntent.ClickMovie ->
                sendEffect(DiscoverMovieEffect.NavigateToDetail(intent.movie.id))
        }
    }

    override fun reduce(currentState: DiscoverMovieState, event: DiscoverMovieEvent): DiscoverMovieState =
        when (event) {
            is DiscoverMovieEvent.GenreChanged -> currentState.copy(
                genreId = event.genreId,
                genreName = event.genreName,
            )

            DiscoverMovieEvent.RefreshRequested -> currentState.copy(
                refreshSignal = currentState.refreshSignal + 1,
            )
        }
}
