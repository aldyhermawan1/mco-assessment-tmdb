package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.TimeoutException
import com.hermaone.mcoassessmenttmdb.core.extensions.isOffline
import com.hermaone.mcoassessmenttmdb.core.extensions.isUnauthorized

/** Maps the typed exceptions from the data layer to a message the user can act on. */
@Composable
fun Throwable.toUserMessage(): String = when {
    isOffline() -> stringResource(R.string.error_no_connection)
    this is TimeoutException -> stringResource(R.string.error_timeout)
    isUnauthorized() -> stringResource(R.string.error_unauthorized)
    this is ApiException -> message ?: stringResource(R.string.error_generic)
    else -> stringResource(R.string.error_generic)
}
