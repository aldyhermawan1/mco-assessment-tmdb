package com.hermaone.mcoassessmenttmdb.presentation.home

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.HomeDestination
import com.hermaone.mcoassessmenttmdb.navigation.SearchDestination
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.homeNavigation(backStack: MutableList<AppNavKey>) {
    entry<HomeDestination> {
        val context = LocalContext.current
        // TODO: replace each toast with backStack.goTo(...) once that screen exists
        fun placeholder(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        HomeRoute(
            onNavigateToSearch = { type -> backStack.goTo(SearchDestination(type)) },
            onNavigateToGenre = { type, genre -> placeholder("${genre.name} $type") },
            onNavigateToList = { type, section -> placeholder("See all $section $type") },
            onNavigateToDetail = { type, id -> placeholder("$type $id") },
        )
    }
}
