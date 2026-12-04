package com.hermaone.mcoassessmenttmdb.core.extensions

import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import kotlin.coroutines.cancellation.CancellationException

/**
 * [runCatching] for suspend calls. Cancellation is rethrown, so a cancelled coroutine never ends
 * up as a failed [Result] whose message is shown to the user.
 */
inline fun <T> suspendRunCatching(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (error: Throwable) {
        if (error.isCancellation()) throw error
        Result.failure(error)
    }

fun Throwable.isCancellation(): Boolean = this is CancellationException

fun Throwable.isConnectionLost(): Boolean = this is ConnectionLostException

/** No network, or the TMDB host could not be resolved: both fixed by the user's connection. */
fun Throwable.isOffline(): Boolean = this is ConnectionLostException || this is HostResolutionException

/** TMDB rejected the access token. Retrying cannot fix it. */
fun Throwable.isUnauthorized(): Boolean = (this as? ApiException)?.httpStatusCode == HTTP_UNAUTHORIZED

private const val HTTP_UNAUTHORIZED = 401
