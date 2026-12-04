package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.core.extensions.isOffline
import com.hermaone.mcoassessmenttmdb.core.extensions.isUnauthorized

/** What a failure means to the user, which decides the full-screen message and whether Retry shows. */
enum class ScreenError { OFFLINE, UNAUTHORIZED, GENERIC }

fun Throwable.toScreenError(): ScreenError = when {
    isOffline() -> ScreenError.OFFLINE
    isUnauthorized() -> ScreenError.UNAUTHORIZED
    else -> ScreenError.GENERIC
}

/** Null for a part that loaded or is loading. */
fun ScreenState<*>.toScreenError(): ScreenError? = when (this) {
    ScreenState.Offline -> ScreenError.OFFLINE
    is ScreenState.Error -> throwable.toScreenError()
    else -> null
}

/** Replaces a whole screen's content when nothing could be loaded. */
@Composable
fun FullScreenError(error: ScreenError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val [title, message] = when (error) {
        ScreenError.OFFLINE -> R.string.error_offline_title to R.string.error_offline_message
        ScreenError.UNAUTHORIZED -> R.string.error_unauthorized_title to R.string.error_unauthorized
        ScreenError.GENERIC -> R.string.error_generic_title to R.string.error_generic_message
    }
    FullScreenMessage(
        title = stringResource(title),
        message = stringResource(message),
        // Retrying cannot fix a rejected token
        onRetry = onRetry.takeUnless { error == ScreenError.UNAUTHORIZED },
        modifier = modifier,
    )
}
