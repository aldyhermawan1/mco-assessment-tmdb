package com.hermaone.mcoassessmenttmdb.presentation.discover

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.renderAppend
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import com.hermaone.mcoassessmenttmdb.presentation.common.AppendError
import com.hermaone.mcoassessmenttmdb.presentation.common.AppendLoading
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenLoading
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.toUserMessage
import com.hermaone.mcoassessmenttmdb.presentation.discover.components.MovieItemRow
import org.koin.androidx.compose.koinViewModel

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun DiscoverMovieRoute(
    onNavigateToDetail: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverMovieViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val movies = viewModel.movies.collectAsLazyPagingItems()
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DiscoverMovieEffect.NavigateToDetail -> currentOnNavigateToDetail(effect.movieId)
            }
        }
    }

    DiscoverMovieScreen(
        state = state,
        movies = movies,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

/** Stateless UI: renders [state] and [movies], reports user actions as [DiscoverMovieIntent]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverMovieScreen(
    state: DiscoverMovieState,
    movies: LazyPagingItems<Movie>,
    onIntent: (DiscoverMovieIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(state.genreName.ifBlank { stringResource(R.string.discover_title) }) },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = movies.loadState.refresh is LoadState.Loading && movies.itemCount > 0,
            onRefresh = { onIntent(DiscoverMovieIntent.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            movies.Render(
                onLoading = { FullScreenLoading() },
                onError = { error ->
                    // Paging keeps the failed page, so retry() repeats only that request
                    FullScreenMessage(message = error.toUserMessage(), onRetry = movies::retry)
                },
                onEmpty = { FullScreenMessage(message = stringResource(R.string.discover_empty)) },
                onSuccess = { items ->
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // No item key: TMDB's discover can return the same movie on two pages,
                        // and a duplicate key crashes LazyColumn
                        items(count = items.itemCount) { index ->
                            items[index]?.let { movie ->
                                MovieItemRow(
                                    movie = movie,
                                    onClick = { onIntent(DiscoverMovieIntent.ClickMovie(it)) },
                                )
                            }
                        }
                        renderAppend(
                            items = items,
                            onLoading = { AppendLoading() },
                            onError = { error ->
                                AppendError(message = error.toUserMessage(), onRetry = items::retry)
                            },
                        )
                    }
                },
            )
        }
    }
}
