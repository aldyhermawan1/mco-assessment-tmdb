package com.hermaone.mcoassessmenttmdb.navigation

import androidx.navigation3.runtime.NavKey
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import kotlinx.serialization.Serializable

/** Every screen the app can show. Keys are serializable so the back stack survives process death. */
sealed interface AppNavKey : NavKey

@Serializable
data object SplashDestination : AppNavKey

@Serializable
data object DiscoverMovieDestination : AppNavKey

@Serializable
data object HomeDestination : AppNavKey

@Serializable
data class SearchDestination(val mediaType: MediaType) : AppNavKey
