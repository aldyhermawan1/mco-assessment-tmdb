package com.hermaone.mcoassessmenttmdb.presentation.home

import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.ScreenError
import com.hermaone.mcoassessmenttmdb.presentation.common.toScreenError

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface HomeIntent {
    data class SelectTab(val mediaType: MediaType) : HomeIntent
    data object Refresh : HomeIntent
    data object RetryAll : HomeIntent
    data object RetryGenres : HomeIntent
    data class RetrySection(val section: HomeSection) : HomeIntent
    data object ClickSearch : HomeIntent
    data class ClickGenre(val genre: Genre) : HomeIntent
    data class ClickSeeAll(val section: HomeSection) : HomeIntent
    data class ClickItem(val item: MediaItem) : HomeIntent
}

/** What happened. The only input of `reduce`. */
sealed interface HomeEvent {
    data class TabSelected(val mediaType: MediaType) : HomeEvent
    data class GenresChanged(val mediaType: MediaType, val genres: ScreenState<List<Genre>>) : HomeEvent
    data class SectionChanged(
        val mediaType: MediaType,
        val section: HomeSection,
        val items: ScreenState<List<MediaItem>>,
    ) : HomeEvent

    data class RefreshingChanged(val mediaType: MediaType, val isRefreshing: Boolean) : HomeEvent
}

/** One tab. Every part loads and fails on its own. */
data class HomeTabState(
    val genres: ScreenState<List<Genre>> = ScreenState.Loading,
    val sections: Map<HomeSection, ScreenState<List<MediaItem>>> =
        HomeSection.entries.associateWith { ScreenState.Loading },
    val isRefreshing: Boolean = false,
) {
    /** Set when the token is rejected, or when nothing at all could be loaded. */
    val fullScreenError: ScreenError?
        get() {
            val parts: List<ScreenState<Any>> = listOf(genres) + sections.values
            val errors = parts.map { it.toScreenError() }
            return when {
                ScreenError.UNAUTHORIZED in errors -> ScreenError.UNAUTHORIZED
                errors.any { it == null } -> null
                ScreenError.OFFLINE in errors -> ScreenError.OFFLINE
                else -> ScreenError.GENERIC
            }
        }

    /** Null for a part that loaded or is loading. */
    private fun ScreenState<Any>.toScreenError(): ScreenError? = when (this) {
        ScreenState.Offline -> ScreenError.OFFLINE
        is ScreenState.Error -> throwable.toScreenError()
        else -> null
    }
}

/** What the UI renders. */
data class HomeState(
    val selectedTab: MediaType = MediaType.MOVIE,
    val movies: HomeTabState = HomeTabState(),
    val tvShows: HomeTabState = HomeTabState(),
) {
    fun tab(mediaType: MediaType): HomeTabState = when (mediaType) {
        MediaType.MOVIE -> movies
        MediaType.TV -> tvShows
    }
}

/** One-off actions the UI consumes once. */
sealed interface HomeEffect {
    data class NavigateToSearch(val mediaType: MediaType) : HomeEffect
    data class NavigateToGenre(val mediaType: MediaType, val genre: Genre) : HomeEffect
    data class NavigateToList(val mediaType: MediaType, val section: HomeSection) : HomeEffect
    data class NavigateToDetail(val mediaType: MediaType, val id: Int) : HomeEffect
    data object ShowRefreshFailed : HomeEffect
}
