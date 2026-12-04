package com.hermaone.mcoassessmenttmdb.presentation.detail

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DetailDestination
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.back
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.detailNavigation(backStack: MutableList<AppNavKey>) {
    entry<DetailDestination> { destination ->
        val context = LocalContext.current
        DetailRoute(
            mediaType = destination.mediaType,
            id = destination.id,
            onNavigateBack = { backStack.back() },
            onNavigateToGenre = { type, genre ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Genre(genre.id, genre.name)))
            },
            // TODO: replace the toast with backStack.goTo(...) once the reviews screen exists
            onNavigateToReviews = { type, id, title ->
                Toast.makeText(context, "$title: $type $id reviews", Toast.LENGTH_SHORT).show()
            },
        )
    }
}
