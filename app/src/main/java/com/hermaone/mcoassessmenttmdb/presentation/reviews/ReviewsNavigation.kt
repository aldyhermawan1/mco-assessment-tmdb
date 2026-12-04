package com.hermaone.mcoassessmenttmdb.presentation.reviews

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.ReviewsDestination
import com.hermaone.mcoassessmenttmdb.navigation.back

fun EntryProviderScope<AppNavKey>.reviewsNavigation(backStack: MutableList<AppNavKey>) {
    entry<ReviewsDestination> { destination ->
        ReviewsRoute(
            mediaType = destination.mediaType,
            id = destination.id,
            title = destination.title,
            onNavigateBack = { backStack.back() },
        )
    }
}
