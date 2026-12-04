package com.hermaone.mcoassessmenttmdb.core.state

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState.Default
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState.Error
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState.Loading
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState.Offline
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState.Success
import kotlinx.coroutines.CoroutineScope

/** Renders the composable that matches the current [ScreenState]. */
@Composable
inline fun <T> ScreenState<T>.Render(
    onLoading: @Composable () -> Unit = {},
    onSuccess: @Composable (T) -> Unit = {},
    onError: @Composable (throwable: Throwable, message: String) -> Unit = { _, _ -> },
    onOffline: @Composable () -> Unit = {},
    onDefault: @Composable () -> Unit = {},
) {
    when (this) {
        is Default -> onDefault()
        is Error -> onError(throwable, message)
        is Loading -> onLoading()
        is Success -> onSuccess(data)
        is Offline -> onOffline()
    }
}

/** Runs a one-off side effect each time the [ScreenState] changes. */
@Composable
fun <T> ScreenState<T>.ObserveSideEffect(
    onSuccess: suspend CoroutineScope.(T) -> Unit = {},
    onLoading: suspend CoroutineScope.() -> Unit = {},
    onError: suspend CoroutineScope.(throwable: Throwable, message: String) -> Unit = { _, _ -> },
    onOffline: suspend CoroutineScope.() -> Unit = {},
    onDefault: suspend CoroutineScope.() -> Unit = {},
) {
    LaunchedEffect(this) {
        when (val state = this@ObserveSideEffect) {
            is Default -> onDefault()
            is Error -> onError(state.throwable, state.message)
            is Loading -> onLoading()
            is Success -> onSuccess(state.data)
            is Offline -> onOffline()
        }
    }
}

fun <T> ScreenState<T>.isLoading() = this is Loading

fun <T> ScreenState<T>.isSuccess() = this is Success

fun <T> ScreenState<T>.isError() = this is Error

fun <T> ScreenState<T>.isDefault() = this is Default

fun <T> ScreenState<T>.isOffline() = this is Offline

/** Renders the first-page state of a paged list: loading, error, empty or the list itself. */
@Composable
inline fun <T : Any> LazyPagingItems<T>.Render(
    onLoading: @Composable () -> Unit = {},
    onError: @Composable (throwable: Throwable) -> Unit = {},
    onEmpty: @Composable () -> Unit = {},
    onSuccess: @Composable (LazyPagingItems<T>) -> Unit = {},
) {
    val refresh = loadState.refresh
    when {
        itemCount == 0 && refresh is LoadState.Loading -> onLoading()
        itemCount == 0 && refresh is LoadState.Error -> onError(refresh.error)
        itemCount == 0 && refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached -> onEmpty()
        else -> onSuccess(this)
    }
}

/** Appends a footer for the next-page state of a paged list: a loader or an error with retry. */
fun <T : Any> LazyListScope.renderAppend(
    items: LazyPagingItems<T>,
    onLoading: @Composable () -> Unit = {},
    onError: @Composable (throwable: Throwable) -> Unit = {},
) {
    when (val append = items.loadState.append) {
        is LoadState.Loading -> item(key = "append_loading") { onLoading() }
        is LoadState.Error -> item(key = "append_error") { onError(append.error) }
        is LoadState.NotLoading -> Unit
    }
}

/** Grid version of [renderAppend]: the footer spans the whole row. */
fun <T : Any> LazyGridScope.renderAppend(
    items: LazyPagingItems<T>,
    onLoading: @Composable () -> Unit = {},
    onError: @Composable (throwable: Throwable) -> Unit = {},
) {
    when (val append = items.loadState.append) {
        is LoadState.Loading -> item(key = "append_loading", span = { GridItemSpan(maxLineSpan) }) { onLoading() }
        is LoadState.Error -> item(key = "append_error", span = { GridItemSpan(maxLineSpan) }) { onError(append.error) }
        is LoadState.NotLoading -> Unit
    }
}
