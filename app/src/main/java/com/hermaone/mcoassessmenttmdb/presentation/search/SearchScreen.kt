package com.hermaone.mcoassessmenttmdb.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.renderAppend
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import com.hermaone.mcoassessmenttmdb.presentation.common.AppendError
import com.hermaone.mcoassessmenttmdb.presentation.common.AppendLoading
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.toUserMessage
import com.hermaone.mcoassessmenttmdb.presentation.search.components.SearchField
import com.hermaone.mcoassessmenttmdb.presentation.search.components.SearchResultRow
import com.hermaone.mcoassessmenttmdb.presentation.search.components.SearchResultRowSkeleton
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun SearchRoute(
    mediaType: MediaType,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (MediaType, id: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel { parametersOf(mediaType) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val results = viewModel.results.collectAsLazyPagingItems()
    val focusManager = LocalFocusManager.current
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            // Close the keyboard before leaving, so it does not linger over the next screen
            focusManager.clearFocus()
            when (effect) {
                SearchEffect.NavigateBack -> currentOnNavigateBack()
                is SearchEffect.NavigateToDetail -> currentOnNavigateToDetail(effect.mediaType, effect.id)
            }
        }
    }

    SearchScreen(state = state, results = results, onIntent = viewModel::onIntent, modifier = modifier)
}

/** Stateless UI: renders [state] and [results], reports user actions as [SearchIntent]. */
@Composable
fun SearchScreen(
    state: SearchState,
    results: LazyPagingItems<SearchResult>,
    onIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                SearchField(
                    query = state.query,
                    hint = stringResource(
                        if (state.mediaType == MediaType.MOVIE) {
                            R.string.home_search_movies
                        } else {
                            R.string.home_search_tv
                        },
                    ),
                    onQueryChange = { onIntent(SearchIntent.ChangeQuery(it)) },
                    onClear = { onIntent(SearchIntent.ClearQuery) },
                    onSubmit = { onIntent(SearchIntent.SubmitQuery) },
                    onBack = { onIntent(SearchIntent.ClickBack) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .imePadding()
        when {
            state.isTooShort -> SearchIdle(state, content)
            state.isPending -> SearchSkeleton(content)
            // A new query starts at the top
            else -> key(state.searchedQuery) {
                SearchResults(state, results, onIntent, content)
            }
        }
    }
}

@Composable
private fun SearchResults(
    state: SearchState,
    results: LazyPagingItems<SearchResult>,
    onIntent: (SearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Held outside Render so the position survives coming back from a result
    val listState = rememberLazyListState()
    results.Render(
        onLoading = { SearchSkeleton(modifier) },
        onError = { error -> SearchError(error, results::retry, modifier) },
        onEmpty = {
            SearchMessage(
                title = stringResource(R.string.search_empty_title, state.searchedQuery.orEmpty()),
                message = stringResource(R.string.search_empty_message),
                modifier = modifier,
            )
        },
        onSuccess = { items ->
            LazyColumn(modifier = modifier, state = listState) {
                // No item key: TMDB can return the same title on two pages,
                // and a duplicate key crashes LazyColumn
                items(count = items.itemCount) { index ->
                    items[index]?.let { result ->
                        SearchResultRow(result = result, onClick = { onIntent(SearchIntent.ClickItem(result)) })
                    }
                }
                renderAppend(
                    items = items,
                    onLoading = { AppendLoading() },
                    onError = { error ->
                        AppendError(
                            message = stringResource(R.string.search_append_error) + "\n" + error.toUserMessage(),
                            onRetry = items::retry,
                        )
                    },
                )
                val append = items.loadState.append
                if (append is LoadState.NotLoading && append.endOfPaginationReached) {
                    item(key = "end") { EndOfResults() }
                }
            }
        },
    )
}

@Composable
private fun EndOfResults() {
    Text(
        text = stringResource(R.string.search_end),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    )
}

@Composable
private fun SearchIdle(state: SearchState, modifier: Modifier = Modifier) {
    val length = state.query.trim().length
    val remaining = MIN_QUERY_LENGTH - length
    SearchMessage(
        title = stringResource(
            when {
                length > 0 -> R.string.search_keep_typing
                state.mediaType == MediaType.MOVIE -> R.string.search_idle_title_movies
                else -> R.string.search_idle_title_tv
            },
        ),
        message = if (length > 0) {
            pluralStringResource(R.plurals.search_more_characters, remaining, remaining)
        } else {
            stringResource(R.string.search_idle_message, MIN_QUERY_LENGTH)
        },
        showIcon = true,
        modifier = modifier,
    )
}

/** Idle and empty states. Sits near the top so the keyboard does not cover it. */
@Composable
private fun SearchMessage(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    showIcon: Boolean = false,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showIcon) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SearchError(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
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

@Composable
private fun SearchSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.verticalScroll(rememberScrollState(), enabled = false)) {
        listOf(0.72f, 0.58f, 0.8f, 0.64f, 0.76f, 0.52f, 0.68f).forEach { SearchResultRowSkeleton(it) }
    }
}

private const val HTTP_UNAUTHORIZED = 401

@Preview
@Composable
private fun SearchScreenIdlePreview() {
    MCOAssessmentTMDBTheme {
        SearchScreen(
            state = SearchState(MediaType.MOVIE, query = "du"),
            results = flowOf(PagingData.empty<SearchResult>()).collectAsLazyPagingItems(),
            onIntent = {},
        )
    }
}
