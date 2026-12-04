package com.hermaone.mcoassessmenttmdb.presentation.home

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DetailDestination
import com.hermaone.mcoassessmenttmdb.navigation.HomeDestination
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.SearchDestination
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.homeNavigation(backStack: MutableList<AppNavKey>) {
    entry<HomeDestination> {
        HomeRoute(
            onNavigateToSearch = { type -> backStack.goTo(SearchDestination(type)) },
            onNavigateToGenre = { type, genre ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Genre(genre.id, genre.name)))
            },
            onNavigateToList = { type, section ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Section(section)))
            },
            onNavigateToDetail = { type, id -> backStack.goTo(DetailDestination(type, id)) },
        )
    }
}
