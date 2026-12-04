package com.hermaone.mcoassessmenttmdb.presentation.search

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.SearchDestination
import com.hermaone.mcoassessmenttmdb.navigation.back

fun EntryProviderScope<AppNavKey>.searchNavigation(backStack: MutableList<AppNavKey>) {
    entry<SearchDestination> { destination ->
        val context = LocalContext.current
        SearchRoute(
            mediaType = destination.mediaType,
            onNavigateBack = { backStack.back() },
            // TODO: replace the toast with backStack.goTo(...) once the detail screen exists
            onNavigateToDetail = { type, id ->
                Toast.makeText(context, "$type $id", Toast.LENGTH_SHORT).show()
            },
        )
    }
}
