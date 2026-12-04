package com.hermaone.mcoassessmenttmdb

import android.widget.Toast
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hermaone.mcoassessmenttmdb.navigation.SplashDestination
import com.hermaone.mcoassessmenttmdb.navigation.back
import com.hermaone.mcoassessmenttmdb.navigation.rememberAppNavBackStack
import com.hermaone.mcoassessmenttmdb.navigation.slideInFromLeft
import com.hermaone.mcoassessmenttmdb.navigation.slideInFromRight
import com.hermaone.mcoassessmenttmdb.navigation.slideOutToLeft
import com.hermaone.mcoassessmenttmdb.navigation.slideOutToRight
import com.hermaone.mcoassessmenttmdb.presentation.detail.detailNavigation
import com.hermaone.mcoassessmenttmdb.presentation.home.homeNavigation
import com.hermaone.mcoassessmenttmdb.presentation.list.mediaListNavigation
import com.hermaone.mcoassessmenttmdb.presentation.reviews.reviewsNavigation
import com.hermaone.mcoassessmenttmdb.presentation.search.searchNavigation
import com.hermaone.mcoassessmenttmdb.presentation.splash.splashNavigation

@Composable
fun App() {
    val backStack = rememberAppNavBackStack(SplashDestination)
    val context = LocalContext.current

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.back() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider(fallback = { key ->
            NavEntry(
                key = key,
                metadata = NavDisplay.transitionSpec { EnterTransition.None togetherWith ExitTransition.None } +
                    NavDisplay.popTransitionSpec { EnterTransition.None togetherWith ExitTransition.None },
            ) {
                LaunchedEffect(Unit) {
                    backStack.back()
                    if (BuildConfig.DEBUG) {
                        Toast.makeText(context, "$key doesn't exist", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }) {
            splashNavigation(backStack)
            homeNavigation(backStack)
            searchNavigation(backStack)
            mediaListNavigation(backStack)
            detailNavigation(backStack)
            reviewsNavigation(backStack)
        },
        transitionSpec = { slideInFromRight() togetherWith slideOutToLeft() },
        popTransitionSpec = { slideInFromLeft() togetherWith slideOutToRight() },
        predictivePopTransitionSpec = { slideInFromLeft() togetherWith slideOutToRight() },
    )
}
