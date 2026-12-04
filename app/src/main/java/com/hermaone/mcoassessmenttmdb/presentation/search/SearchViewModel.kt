package com.hermaone.mcoassessmenttmdb.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import com.hermaone.mcoassessmenttmdb.domain.search.usecase.SearchMediaUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    mediaType: MediaType,
    private val savedStateHandle: SavedStateHandle,
    private val searchMediaUseCase: SearchMediaUseCase,
) : BaseMviViewModel<SearchIntent, SearchEvent, SearchState, SearchEffect>(SearchState(mediaType)) {

    /** A new pager starts for each settled query, cancelling the one before. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val results: Flow<PagingData<SearchResult>> = state
        .map { it.searchedQuery }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            // Drops the previous results, so they never show under a new query
            if (query == null) flowOf(loadingData()) else searchMediaUseCase(mediaType, query)
        }
        .cachedIn(viewModelScope)

    private var debounceJob: Job? = null

    init {
        // The typed query survives process death
        savedStateHandle.get<String>(KEY_QUERY)?.let { changeQuery(it) }
    }

    override fun onIntent(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.ChangeQuery -> changeQuery(intent.query)
            SearchIntent.ClearQuery -> changeQuery("")
            SearchIntent.SubmitQuery -> settle()
            SearchIntent.ClickBack -> sendEffect(SearchEffect.NavigateBack)
            is SearchIntent.ClickItem ->
                sendEffect(SearchEffect.NavigateToDetail(state.value.mediaType, intent.item.id))
        }
    }

    override fun reduce(currentState: SearchState, event: SearchEvent): SearchState = when (event) {
        is SearchEvent.QueryChanged -> currentState.copy(
            query = event.query,
            // Any other text cancels the current search. Surrounding spaces do not count
            searchedQuery = currentState.searchedQuery.takeIf { it == event.query.trim() },
        )

        is SearchEvent.QuerySettled -> currentState.copy(searchedQuery = event.query)
    }

    private fun changeQuery(query: String) {
        if (query == state.value.query) return
        savedStateHandle[KEY_QUERY] = query
        sendEvent(SearchEvent.QueryChanged(query))
        debounceJob?.cancel()
        if (!state.value.isPending) return
        debounceJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS.milliseconds)
            settle()
        }
    }

    private fun settle() {
        debounceJob?.cancel()
        if (state.value.isPending) sendEvent(SearchEvent.QuerySettled(state.value.query.trim()))
    }

    private fun loadingData(): PagingData<SearchResult> = PagingData.empty(
        sourceLoadStates = LoadStates(
            refresh = LoadState.Loading,
            prepend = LoadState.NotLoading(endOfPaginationReached = false),
            append = LoadState.NotLoading(endOfPaginationReached = false),
        ),
    )

    private companion object {
        const val KEY_QUERY = "query"
    }
}
