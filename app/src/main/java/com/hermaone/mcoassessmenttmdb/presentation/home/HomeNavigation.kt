package com.hermaone.mcoassessmenttmdb.presentation.home

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.HomeDestination
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.SearchDestination
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.homeNavigation(backStack: MutableList<AppNavKey>) {
    entry<HomeDestination> {
        val context = LocalContext.current
        HomeRoute(
            onNavigateToSearch = { type -> backStack.goTo(SearchDestination(type)) },
            onNavigateToGenre = { type, genre ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Genre(genre.id, genre.name)))
            },
            onNavigateToList = { type, section ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Section(section)))
            },
            // TODO: replace the toast with backStack.goTo(...) once the detail screen exists
            onNavigateToDetail = { type, id -> Toast.makeText(context, "$type $id", Toast.LENGTH_SHORT).show() },
        )
    }
}
