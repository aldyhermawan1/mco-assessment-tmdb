package com.hermaone.mcoassessmenttmdb.presentation.search

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DetailDestination
import com.hermaone.mcoassessmenttmdb.navigation.SearchDestination
import com.hermaone.mcoassessmenttmdb.navigation.back
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.searchNavigation(backStack: MutableList<AppNavKey>) {
    entry<SearchDestination> { destination ->
        SearchRoute(
            mediaType = destination.mediaType,
            onNavigateBack = { backStack.back() },
            onNavigateToDetail = { type, id -> backStack.goTo(DetailDestination(type, id)) },
        )
    }
}
