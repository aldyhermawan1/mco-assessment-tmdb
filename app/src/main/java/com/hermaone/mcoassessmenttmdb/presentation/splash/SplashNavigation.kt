package com.hermaone.mcoassessmenttmdb.presentation.splash

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.DiscoverMovieDestination
import com.hermaone.mcoassessmenttmdb.navigation.SplashDestination
import com.hermaone.mcoassessmenttmdb.navigation.clearAndGoTo

fun EntryProviderScope<AppNavKey>.splashNavigation(backStack: MutableList<AppNavKey>) {
    entry<SplashDestination> {
        SplashScreen(
            // Splash leaves the back stack, so back from Discover exits the app
            onFinished = { backStack.clearAndGoTo(DiscoverMovieDestination) },
        )
    }
}
