package com.hermaone.mcoassessmenttmdb.presentation.list

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DetailDestination
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.back
import com.hermaone.mcoassessmenttmdb.navigation.goTo

fun EntryProviderScope<AppNavKey>.mediaListNavigation(backStack: MutableList<AppNavKey>) {
    entry<MediaListDestination> { destination ->
        MediaListRoute(
            mediaType = destination.mediaType,
            source = destination.source.toDomain(),
            onNavigateBack = { backStack.back() },
            onNavigateToDetail = { type, id -> backStack.goTo(DetailDestination(type, id)) },
        )
    }
}

private fun MediaListDestination.Source.toDomain(): MediaListSource = when (this) {
    is MediaListDestination.Source.Section -> MediaListSource.Section(section)
    is MediaListDestination.Source.Genre -> MediaListSource.ByGenre(Genre(id, name))
}
