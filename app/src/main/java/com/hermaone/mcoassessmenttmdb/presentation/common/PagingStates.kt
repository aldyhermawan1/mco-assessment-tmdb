package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.renderAppend

/** The footer of a paged list: a spinner for the next page, its error with Retry, or the end of the list. */
fun <T : Any> LazyListScope.pagingFooter(items: LazyPagingItems<T>) {
    renderAppend(
        items = items,
        onLoading = { AppendLoading() },
        onError = { error -> PagingAppendError(error = error, onRetry = items::retry) },
    )
    if (items.isEndReached) item(key = "end") { EndOfList() }
}

/** Grid version of the [LazyListScope] footer: every part spans the whole row. */
fun <T : Any> LazyGridScope.pagingFooter(items: LazyPagingItems<T>) {
    renderAppend(
        items = items,
        onLoading = { AppendLoading() },
        onError = { error -> PagingAppendError(error = error, onRetry = items::retry) },
    )
    if (items.isEndReached) item(key = "end", span = { GridItemSpan(maxLineSpan) }) { EndOfList() }
}

private val LazyPagingItems<*>.isEndReached: Boolean
    get() = (loadState.append as? LoadState.NotLoading)?.endOfPaginationReached == true

/** A later page failed. Loaded items stay above it. */
@Composable
private fun PagingAppendError(error: Throwable, onRetry: () -> Unit) {
    AppendError(
        message = stringResource(R.string.paging_append_error) + "\n" + error.toUserMessage(),
        onRetry = onRetry,
    )
}

/** The footer once the last page is loaded. */
@Composable
private fun EndOfList() {
    Text(
        text = stringResource(R.string.paging_end),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    )
}
