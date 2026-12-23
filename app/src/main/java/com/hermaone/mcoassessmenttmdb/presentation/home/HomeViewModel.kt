package com.hermaone.mcoassessmenttmdb.presentation.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.core.extensions.isUnauthorized
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.core.state.isSuccess
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenresUseCase
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

class HomeViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val getGenresUseCase: GetGenresUseCase,
    private val getHomeSectionUseCase: GetHomeSectionUseCase,
    private val favoriteRepository: FavoriteRepository,
) : BaseMviViewModel<HomeIntent, HomeEvent, HomeState, HomeEffect>(HomeState()) {

    private val loadedTabs = mutableSetOf<MediaType>()

    private val jobs = mutableMapOf<Pair<MediaType, HomeSection?>, Job>()

    init {
        // The selected tab survives process death
        savedStateHandle.get<String>(KEY_TAB)
            ?.let { saved -> MediaType.entries.firstOrNull { it.name == saved } }
            ?.let { sendEvent(HomeEvent.TabSelected(it)) }
        loadTabOnce(state.value.selectedTab)
        MediaType.entries.forEach(::observeFavorites)
    }

    override fun onIntent(intent: HomeIntent) {
        val mediaType = state.value.selectedTab
        when (intent) {
            is HomeIntent.SelectTab -> {
                savedStateHandle[KEY_TAB] = intent.mediaType.name
                sendEvent(HomeEvent.TabSelected(intent.mediaType))
                loadTabOnce(intent.mediaType)
            }

            HomeIntent.Refresh -> refresh(mediaType)
            HomeIntent.RetryAll -> {
                loadGenres(mediaType)
                HomeSection.entries.forEach { loadSection(mediaType, it) }
            }

            HomeIntent.RetryGenres -> loadGenres(mediaType)
            is HomeIntent.RetrySection -> loadSection(mediaType, intent.section)
            HomeIntent.ClickSearch -> sendEffect(HomeEffect.NavigateToSearch(mediaType))
            is HomeIntent.ClickGenre -> sendEffect(HomeEffect.NavigateToGenre(mediaType, intent.genre))
            is HomeIntent.ClickSeeAll -> sendEffect(HomeEffect.NavigateToList(mediaType, intent.section))
            is HomeIntent.ClickItem -> sendEffect(HomeEffect.NavigateToDetail(mediaType, intent.item.id))
        }
    }

    override fun reduce(currentState: HomeState, event: HomeEvent): HomeState = when (event) {
        is HomeEvent.TabSelected -> currentState.copy(selectedTab = event.mediaType)

        is HomeEvent.GenresChanged -> currentState.updateTab(event.mediaType) {
            copy(genres = event.genres)
        }

        is HomeEvent.SectionChanged -> currentState.updateTab(event.mediaType) {
            copy(sections = sections + (event.section to event.items))
        }

        is HomeEvent.RefreshingChanged -> currentState.updateTab(event.mediaType) {
            copy(isRefreshing = event.isRefreshing)
        }

        is HomeEvent.FavoritesChanged -> currentState.updateTab(event.mediaType) {
            copy(favorites = event.items)
        }
    }

    private fun HomeState.updateTab(
        mediaType: MediaType,
        update: HomeTabState.() -> HomeTabState,
    ): HomeState = when (mediaType) {
        MediaType.MOVIE -> copy(movies = movies.update())
        MediaType.TV -> copy(tvShows = tvShows.update())
    }

    private fun observeFavorites(mediaType: MediaType) {
        viewModelScope.launch {
            favoriteRepository.observeFavorites(mediaType)
                .startMviFlow { sendEvent(HomeEvent.FavoritesChanged(mediaType, it)) }
        }
    }

    private fun loadTabOnce(mediaType: MediaType) {
        if (!loadedTabs.add(mediaType)) return
        loadGenres(mediaType)
        HomeSection.entries.forEach { loadSection(mediaType, it) }
    }

    private fun refresh(mediaType: MediaType) {
        if (state.value.tab(mediaType).isRefreshing) return
        sendEvent(HomeEvent.RefreshingChanged(mediaType, true))

        var failed = false
        val onFailed = { failed = true }
        val requests = listOf(loadGenres(mediaType, onFailed)) +
            HomeSection.entries.map { loadSection(mediaType, it, onFailed) }

        viewModelScope.launch {
            requests.joinAll()
            sendEvent(HomeEvent.RefreshingChanged(mediaType, false))
            // Parts that kept their old content give no other sign that the refresh failed
            val tab = state.value.tab(mediaType)
            if (failed && tab.fullScreenError == null) sendEffect(HomeEffect.ShowRefreshFailed)
        }
    }

    private fun loadGenres(mediaType: MediaType, onFailed: () -> Unit = {}): Job =
        load(
            key = mediaType to null,
            current = { state.value.tab(mediaType).genres },
            emit = { sendEvent(HomeEvent.GenresChanged(mediaType, it)) },
            onFailed = onFailed,
            fetch = { getGenresUseCase(mediaType) },
        )

    private fun loadSection(
        mediaType: MediaType,
        section: HomeSection,
        onFailed: () -> Unit = {},
    ): Job =
        load(
            key = mediaType to section,
            current = { state.value.tab(mediaType).sections.getValue(section) },
            emit = { sendEvent(HomeEvent.SectionChanged(mediaType, section, it)) },
            onFailed = onFailed,
            fetch = { getHomeSectionUseCase(mediaType, section) },
        )

    /** Content already on screen stays there while reloading, and when the reload fails. */
    private fun <T> load(
        key: Pair<MediaType, HomeSection?>,
        current: () -> ScreenState<T>,
        emit: (ScreenState<T>) -> Unit,
        onFailed: () -> Unit,
        fetch: suspend () -> T,
    ): Job {
        jobs[key]?.cancel()
        return viewModelScope.launch {
            startMviSuspend(
                onLoading = { if (!current().isSuccess()) emit(ScreenState.loading()) },
                onError = { error ->
                    onFailed()
                    // A rejected token must surface even over old content
                    if (!current().isSuccess() || error.isUnauthorized()) emit(ScreenState.error(error))
                },
                onSuccess = { emit(ScreenState.success(it)) },
                block = fetch,
            )
        }.also { jobs[key] = it }
    }

    private companion object {
        const val KEY_TAB = "tab"
    }
}
