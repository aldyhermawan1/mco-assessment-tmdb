package com.hermaone.mcoassessmenttmdb.presentation.detail

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DetailDestination
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.ReviewsDestination
import com.hermaone.mcoassessmenttmdb.navigation.back
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.detailNavigation(backStack: MutableList<AppNavKey>) {
    entry<DetailDestination> { destination ->
        DetailRoute(
            mediaType = destination.mediaType,
            id = destination.id,
            onNavigateBack = { backStack.back() },
            onNavigateToGenre = { type, genre ->
                backStack.goTo(MediaListDestination(type, MediaListDestination.Source.Genre(genre.id, genre.name)))
            },
            onNavigateToReviews = { type, id, title -> backStack.goTo(ReviewsDestination(type, id, title)) },
        )
    }
}
