package com.hermaone.mcoassessmenttmdb.presentation.search

import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface SearchIntent {
    data class ChangeQuery(val query: String) : SearchIntent
    data object ClearQuery : SearchIntent
    data object SubmitQuery : SearchIntent
    data object ClickBack : SearchIntent
    data class ClickItem(val item: SearchResult) : SearchIntent
}

/** What happened. The only input of `reduce`. */
sealed interface SearchEvent {
    data class QueryChanged(val query: String) : SearchEvent
    data class QuerySettled(val query: String) : SearchEvent
}

const val MIN_QUERY_LENGTH = 3
const val SEARCH_DEBOUNCE_MILLIS = 400L

/** What the UI renders. */
data class SearchState(
    val mediaType: MediaType,
    /** Exactly what is in the field. */
    val query: String = "",
    /** The query being searched, null until the debounce of a long enough one has passed. */
    val searchedQuery: String? = null,
) {
    val isTooShort: Boolean
        get() = query.trim().length < MIN_QUERY_LENGTH

    /** Typed enough, but the debounce has not passed yet. */
    val isPending: Boolean
        get() = !isTooShort && searchedQuery == null
}

/** One-off actions the UI consumes once. */
sealed interface SearchEffect {
    data object NavigateBack : SearchEffect
    data class NavigateToDetail(val mediaType: MediaType, val id: Int) : SearchEffect
}
