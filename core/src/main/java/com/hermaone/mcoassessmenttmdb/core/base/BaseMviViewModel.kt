package com.hermaone.mcoassessmenttmdb.core.base

import androidx.lifecycle.ViewModel
import com.hermaone.mcoassessmenttmdb.core.extensions.isCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber

/**
 * MVI base:
 * - [Intent]: what the user did, sent by the UI through [onIntent].
 * - [Event]: what happened as a result, the only input of [reduce].
 * - [State]: what the UI renders, only ever changed by [reduce].
 * - [Effect]: one-off actions such as navigation or a snackbar, consumed once by the UI.
 */
abstract class BaseMviViewModel<Intent : Any, Event : Any, State : Any, Effect : Any>(
    initialState: State,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effect: Flow<Effect> = effectChannel.receiveAsFlow()

    abstract fun onIntent(intent: Intent)

    abstract fun reduce(currentState: State, event: Event): State

    protected fun sendEvent(event: Event) {
        _state.update { currentState -> reduce(currentState, event) }
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }

    protected suspend fun <T> Flow<T>.startMviFlow(
        onLoading: () -> Unit = {},
        onError: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit,
    ) = this
        .onStart { onLoading() }
        .catchMviException(onError)
        .collect { onSuccess(it) }

    protected suspend fun <T> startMviSuspend(
        onLoading: () -> Unit = {},
        onError: (Throwable) -> Unit = {},
        onSuccess: (T) -> Unit = {},
        block: suspend () -> T,
    ) {
        onLoading()
        try {
            onSuccess(block())
        } catch (error: Throwable) {
            if (error.isCancellation()) throw error
            handleError(error, onError)
        }
    }

    protected fun <T> Flow<T>.catchMviException(
        onError: (Throwable) -> Unit,
    ): Flow<T> = catch { error ->
        if (error.isCancellation()) throw error
        handleError(error, onError)
    }

    private fun handleError(error: Throwable, onError: (Throwable) -> Unit) {
        Timber.tag("exception").e(error)
        onError(error)
    }
}
