package com.hermaone.mcoassessmenttmdb.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.hermaone.mcoassessmenttmdb.core.base.BaseMviViewModel
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetGenreNamesUseCase
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MediaListViewModel(
    mediaType: MediaType,
    source: MediaListSource,
    private val savedStateHandle: SavedStateHandle,
    getMediaListUseCase: GetMediaListUseCase,
    private val getGenreNamesUseCase: GetGenreNamesUseCase,
) : BaseMviViewModel<MediaListIntent, MediaListEvent, MediaListState, MediaListEffect>(
    MediaListState(mediaType, source),
) {

    val items: Flow<PagingData<MediaListItem>> = getMediaListUseCase(mediaType, source).cachedIn(viewModelScope)

    init {
        // The chosen layout survives process death
        savedStateHandle.get<String>(KEY_LAYOUT)
            ?.let { saved -> ListLayout.entries.firstOrNull { it.name == saved } }
            ?.let { sendEvent(MediaListEvent.LayoutChanged(it)) }
        loadGenreNames(mediaType)
    }

    override fun onIntent(intent: MediaListIntent) {
        when (intent) {
            MediaListIntent.ClickBack -> sendEffect(MediaListEffect.NavigateBack)
            is MediaListIntent.SelectLayout -> {
                savedStateHandle[KEY_LAYOUT] = intent.layout.name
                sendEvent(MediaListEvent.LayoutChanged(intent.layout))
            }

            is MediaListIntent.ClickItem ->
                sendEffect(MediaListEffect.NavigateToDetail(state.value.mediaType, intent.item.id))
        }
    }

    override fun reduce(currentState: MediaListState, event: MediaListEvent): MediaListState = when (event) {
        is MediaListEvent.LayoutChanged -> currentState.copy(layout = event.layout)
        is MediaListEvent.GenreNamesLoaded -> currentState.copy(genreNames = event.names)
    }

    /** Usually a cache hit, as Home loaded them already. A failure only hides genres from the rows. */
    private fun loadGenreNames(mediaType: MediaType) {
        viewModelScope.launch {
            startMviSuspend(
                onSuccess = { sendEvent(MediaListEvent.GenreNamesLoaded(it)) },
                block = { getGenreNamesUseCase(mediaType) },
            )
        }
    }

    private companion object {
        const val KEY_LAYOUT = "layout"
    }
}
