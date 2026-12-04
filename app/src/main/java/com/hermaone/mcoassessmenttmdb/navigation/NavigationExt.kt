package com.hermaone.mcoassessmenttmdb.navigation

import androidx.annotation.MainThread

@MainThread
fun MutableList<AppNavKey>.goTo(key: AppNavKey) {
    add(key)
}

@MainThread
fun MutableList<AppNavKey>.back(onExit: () -> Unit = {}) {
    if (size > 1) removeLastOrNull() else onExit()
}

@MainThread
fun MutableList<AppNavKey>.backToRoot() {
    if (size > 1) subList(1, size).clear()
}

@MainThread
fun MutableList<AppNavKey>.backTo(destination: AppNavKey) {
    val index = lastIndexOf(destination)
    if (index in 0..<lastIndex) subList(index + 1, size).clear()
}

@MainThread
fun MutableList<AppNavKey>.replaceLast(key: AppNavKey) {
    if (isNotEmpty()) set(lastIndex, key)
}

/** Replaces the whole back stack with [key], e.g. leaving the splash so back exits the app. */
@MainThread
fun MutableList<AppNavKey>.clearAndGoTo(key: AppNavKey) {
    if (isEmpty()) {
        add(key)
        return
    }
    set(0, key)
    subList(1, size).clear()
}
