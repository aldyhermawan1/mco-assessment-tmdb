package com.hermaone.mcoassessmenttmdb.presentation.list

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.MediaListDestination
import com.hermaone.mcoassessmenttmdb.navigation.back

fun EntryProviderScope<AppNavKey>.mediaListNavigation(backStack: MutableList<AppNavKey>) {
    entry<MediaListDestination> { destination ->
        val context = LocalContext.current
        MediaListRoute(
            mediaType = destination.mediaType,
            source = destination.source.toDomain(),
            onNavigateBack = { backStack.back() },
            // TODO: replace the toast with backStack.goTo(...) once the detail screen exists
            onNavigateToDetail = { type, id ->
                Toast.makeText(context, "$type $id", Toast.LENGTH_SHORT).show()
            },
        )
    }
}

private fun MediaListDestination.Source.toDomain(): MediaListSource = when (this) {
    is MediaListDestination.Source.Section -> MediaListSource.Section(section)
    is MediaListDestination.Source.Genre -> MediaListSource.ByGenre(Genre(id, name))
}
