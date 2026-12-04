package com.hermaone.mcoassessmenttmdb.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer

@Composable
fun rememberAppNavBackStack(vararg elements: AppNavKey): NavBackStack<AppNavKey> =
    rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = NavKeySerializer()),
    ) {
        NavBackStack(*elements)
    }

fun slideInFromRight() = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(200, easing = FastOutSlowInEasing),
)

fun slideOutToLeft() = slideOutHorizontally(
    targetOffsetX = { -it },
    animationSpec = tween(200, easing = FastOutSlowInEasing),
)

fun slideInFromLeft() = slideInHorizontally(
    initialOffsetX = { -it },
    animationSpec = tween(200, easing = FastOutSlowInEasing),
)

fun slideOutToRight() = slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(200, easing = FastOutSlowInEasing),
)
