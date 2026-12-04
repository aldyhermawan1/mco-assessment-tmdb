package com.hermaone.mcoassessmenttmdb.presentation.splash

import androidx.navigation3.runtime.EntryProviderScope
import com.hermaone.mcoassessmenttmdb.navigation.AppNavKey
import com.hermaone.mcoassessmenttmdb.navigation.HomeDestination
import com.hermaone.mcoassessmenttmdb.navigation.SplashDestination
import com.hermaone.mcoassessmenttmdb.navigation.clearAndGoTo

fun EntryProviderScope<AppNavKey>.splashNavigation(backStack: MutableList<AppNavKey>) {
    entry<SplashDestination> {
        SplashScreen(
            onFinished = { backStack.clearAndGoTo(HomeDestination) },
        )
    }
}
