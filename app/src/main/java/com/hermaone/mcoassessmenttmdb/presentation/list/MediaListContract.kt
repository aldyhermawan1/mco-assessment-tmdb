package com.hermaone.mcoassessmenttmdb.presentation.list

import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface MediaListIntent {
    data object ClickBack : MediaListIntent
    data class SelectLayout(val layout: ListLayout) : MediaListIntent
    data class ClickItem(val item: MediaListItem) : MediaListIntent
}

/** What happened. The only input of `reduce`. */
sealed interface MediaListEvent {
    data class LayoutChanged(val layout: ListLayout) : MediaListEvent
    data class GenreNamesLoaded(val names: Map<Int, String>) : MediaListEvent
}

/** Posters in a grid, or rows with the overview. */
enum class ListLayout { GRID, ROW }

/** What the UI renders. The items themselves come as paging data, beside the state. */
data class MediaListState(
    val mediaType: MediaType,
    val source: MediaListSource,
    val layout: ListLayout = ListLayout.GRID,
    /** Empty until loaded, and when loading failed: rows then leave genres out. */
    val genreNames: Map<Int, String> = emptyMap(),
) {
    /** Ranks mean something for a Home section, not for a genre sorted by popularity. */
    val showsRank: Boolean
        get() = source is MediaListSource.Section
}

/** One-off actions the UI consumes once. */
sealed interface MediaListEffect {
    data object NavigateBack : MediaListEffect
    data class NavigateToDetail(val mediaType: MediaType, val id: Int) : MediaListEffect
}
