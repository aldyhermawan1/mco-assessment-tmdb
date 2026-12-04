package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException

/** The first page of a paged list failed: offline, rejected token or anything else. */
@Composable
fun PagingFullScreenError(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error is ConnectionLostException || error is HostResolutionException
    val unauthorized = (error as? ApiException)?.httpStatusCode == HTTP_UNAUTHORIZED
    val [title, message] = when {
        offline -> R.string.home_offline_title to R.string.home_offline_message
        unauthorized -> R.string.home_unauthorized_title to R.string.error_unauthorized
        else -> R.string.home_error_title to R.string.home_error_message
    }
    FullScreenMessage(
        title = stringResource(title),
        message = stringResource(message),
        // Retrying cannot fix a rejected token
        onRetry = onRetry.takeUnless { unauthorized },
        modifier = modifier,
    )
}

/** A later page failed. Loaded items stay above it. */
@Composable
fun PagingAppendError(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    AppendError(
        message = stringResource(R.string.paging_append_error) + "\n" + error.toUserMessage(),
        onRetry = onRetry,
        modifier = modifier,
    )
}

/** The footer once the last page is loaded. */
@Composable
fun EndOfList(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.paging_end),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
    )
}

private const val HTTP_UNAUTHORIZED = 401
