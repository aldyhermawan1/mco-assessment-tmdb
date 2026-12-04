package com.hermaone.mcoassessmenttmdb.presentation.discover

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DiscoverMovieDestination

@Suppress("UNUSED_PARAMETER") // backStack is used once the detail screen exists
fun EntryProviderScope<AppNavKey>.discoverMovieNavigation(backStack: MutableList<AppNavKey>) {
    entry<DiscoverMovieDestination> {
        val context = LocalContext.current
        DiscoverMovieRoute(
            // TODO: backStack.goTo(MovieDetailDestination(movieId)) once the detail screen exists
            onNavigateToDetail = { movieId ->
                Toast.makeText(context, "Movie $movieId", Toast.LENGTH_SHORT).show()
            },
        )
    }
}
