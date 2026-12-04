package com.hermaone.mcoassessmenttmdb.navigation

import androidx.navigation3.runtime.NavKey
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.serialization.Serializable

/** Every screen the app can show. Keys are serializable so the back stack survives process death. */
sealed interface AppNavKey : NavKey

@Serializable
data object SplashDestination : AppNavKey

@Serializable
data object HomeDestination : AppNavKey

@Serializable
data class SearchDestination(val mediaType: MediaType) : AppNavKey

/** A full, paged list: every page of a Home section, or the titles of one genre. */
@Serializable
data class MediaListDestination(val mediaType: MediaType, val source: Source) : AppNavKey {

    @Serializable
    sealed interface Source {
        @Serializable
        data class Section(val section: HomeSection) : Source

        /** The name rides along so the title shows before anything loads. */
        @Serializable
        data class Genre(val id: Int, val name: String) : Source
    }
}

/** One movie or TV show. */
@Serializable
data class DetailDestination(val mediaType: MediaType, val id: Int) : AppNavKey

/** Every review of one title. The title rides along for the top bar. */
@Serializable
data class ReviewsDestination(val mediaType: MediaType, val id: Int, val title: String) : AppNavKey
