package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import com.hermaone.mcoassessmenttmdb.core.exceptions.TimeoutException

/** Maps the typed exceptions from the data layer to a message the user can act on. */
@Composable
fun Throwable.toUserMessage(): String = when (this) {
    is ConnectionLostException, is HostResolutionException -> stringResource(R.string.error_no_connection)
    is TimeoutException -> stringResource(R.string.error_timeout)
    is ApiException -> if (httpStatusCode == HTTP_UNAUTHORIZED) {
        stringResource(R.string.error_unauthorized)
    } else {
        message ?: stringResource(R.string.error_generic)
    }
    else -> stringResource(R.string.error_generic)
}

private const val HTTP_UNAUTHORIZED = 401
