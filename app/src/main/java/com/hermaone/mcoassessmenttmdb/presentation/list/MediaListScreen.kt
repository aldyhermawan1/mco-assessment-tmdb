package com.hermaone.mcoassessmenttmdb.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.renderAppend
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.presentation.common.AppendLoading
import com.hermaone.mcoassessmenttmdb.presentation.common.EndOfList
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCard
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCardSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaRow
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaRowSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.PagingAppendError
import com.hermaone.mcoassessmenttmdb.presentation.common.PagingFullScreenError
import com.hermaone.mcoassessmenttmdb.presentation.common.mediaMeta
import com.hermaone.mcoassessmenttmdb.presentation.common.titleRes
import com.hermaone.mcoassessmenttmdb.presentation.list.components.ListLayoutToggle
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun MediaListRoute(
    mediaType: MediaType,
    source: MediaListSource,
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (MediaType, id: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MediaListViewModel = koinViewModel { parametersOf(mediaType, source) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val items = viewModel.items.collectAsLazyPagingItems()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                MediaListEffect.NavigateBack -> currentOnNavigateBack()
                is MediaListEffect.NavigateToDetail -> currentOnNavigateToDetail(effect.mediaType, effect.id)
            }
        }
    }

    MediaListScreen(state = state, items = items, onIntent = viewModel::onIntent, modifier = modifier)
}

/** Stateless UI: renders [state] and [items], reports user actions as [MediaListIntent]. */
@Composable
fun MediaListScreen(
    state: MediaListState,
    items: LazyPagingItems<MediaListItem>,
    onIntent: (MediaListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Held outside Render so the position survives coming back from a title, and switching layout
    val gridState = rememberLazyGridState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            MediaListTopBar(
                state = state,
                onBack = { onIntent(MediaListIntent.ClickBack) },
                onSelectLayout = { onIntent(MediaListIntent.SelectLayout(it)) },
            )
        },
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        // The title is in the top bar from the start, so only the content waits for the first page
        items.Render(
            onLoading = { MediaListSkeleton(state.layout, content) },
            onError = { error -> PagingFullScreenError(error, items::retry, content) },
            onEmpty = {
                FullScreenMessage(
                    title = stringResource(R.string.list_empty_title),
                    message = stringResource(R.string.list_empty_message),
                    modifier = content,
                )
            },
            onSuccess = { MediaListContent(state, it, gridState, onIntent, content) },
        )
    }
}

@Composable
private fun MediaListTopBar(
    state: MediaListState,
    onBack: () -> Unit,
    onSelectLayout: (ListLayout) -> Unit,
) {
    val title = when (val source = state.source) {
        is MediaListSource.Section -> stringResource(source.section.titleRes(state.mediaType))
        is MediaListSource.ByGenre -> source.genre.name
    }
    val subtitle = stringResource(
        if (state.mediaType == MediaType.MOVIE) R.string.home_tab_movies else R.string.home_tab_tv,
    )
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.list_back),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ListLayoutToggle(selected = state.layout, onSelect = onSelectLayout)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun MediaListContent(
    state: MediaListState,
    items: LazyPagingItems<MediaListItem>,
    gridState: LazyGridState,
    onIntent: (MediaListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val upcoming = (state.source as? MediaListSource.Section)?.section == HomeSection.UPCOMING
    LazyVerticalGrid(
        columns = state.layout.columns,
        modifier = modifier,
        state = gridState,
        contentPadding = state.layout.contentPadding,
        horizontalArrangement = Arrangement.spacedBy(state.layout.columnGap),
        verticalArrangement = Arrangement.spacedBy(state.layout.rowGap),
    ) {
        // No item key: TMDB can return the same title on two pages,
        // and a duplicate key crashes the grid
        items(count = items.itemCount, contentType = { state.layout }) { index ->
            val item = items[index] ?: return@items
            val rank = (index + 1).takeIf { state.showsRank }
            val meta = mediaMeta(state.mediaType, item.releaseDate, item.rating, upcoming)
            val onClick = { onIntent(MediaListIntent.ClickItem(item)) }
            when (state.layout) {
                ListLayout.GRID -> MediaCard(
                    title = item.title,
                    posterUrl = item.posterUrl,
                    meta = meta,
                    rank = rank,
                    onClick = onClick,
                )

                ListLayout.ROW -> MediaRow(
                    title = rank?.let { stringResource(R.string.list_title_rank, it, item.title) } ?: item.title,
                    posterUrl = item.posterUrl,
                    meta = listOfNotNull(meta, genreLine(item, state.genreNames)).joinToString(" · "),
                    overview = item.overview,
                    overviewMaxLines = 3,
                    onClick = onClick,
                )
            }
        }
        renderAppend(
            items = items,
            onLoading = { AppendLoading() },
            onError = { error -> PagingAppendError(error = error, onRetry = items::retry) },
        )
        val append = items.loadState.append
        if (append is LoadState.NotLoading && append.endOfPaginationReached) {
            item(key = "end", span = { GridItemSpan(maxLineSpan) }) { EndOfList() }
        }
    }
}

/** Up to [MAX_GENRES] genre names, or null when none are known. */
private fun genreLine(item: MediaListItem, names: Map<Int, String>): String? =
    item.genreIds
        .mapNotNull(names::get)
        .take(MAX_GENRES)
        .takeIf { it.isNotEmpty() }
        ?.joinToString(", ")

/** First-page placeholder. It follows the chosen layout, so the content does not jump when it arrives. */
@Composable
private fun MediaListSkeleton(layout: ListLayout, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = layout.columns,
        modifier = modifier,
        contentPadding = layout.contentPadding,
        horizontalArrangement = Arrangement.spacedBy(layout.columnGap),
        verticalArrangement = Arrangement.spacedBy(layout.rowGap),
        userScrollEnabled = false,
    ) {
        when (layout) {
            ListLayout.GRID -> items(SKELETON_CARDS) { MediaCardSkeleton() }
            ListLayout.ROW -> items(SKELETON_ROW_WIDTHS.size) { MediaRowSkeleton(SKELETON_ROW_WIDTHS[it]) }
        }
    }
}

// Grid: three columns on a phone, more on wider screens.
// Rows: one column on a phone, two or more side by side on a tablet.
private val ListLayout.columns: GridCells
    get() = when (this) {
        ListLayout.GRID -> GridCells.Adaptive(minSize = 104.dp)
        ListLayout.ROW -> GridCells.Adaptive(minSize = 360.dp)
    }

private val ListLayout.contentPadding: PaddingValues
    get() = when (this) {
        ListLayout.GRID -> PaddingValues(16.dp)
        ListLayout.ROW -> PaddingValues(0.dp)
    }

private val ListLayout.columnGap
    get() = if (this == ListLayout.GRID) 12.dp else 0.dp

private val ListLayout.rowGap
    get() = if (this == ListLayout.GRID) 16.dp else 0.dp

private const val MAX_GENRES = 3
private const val SKELETON_CARDS = 12
private val SKELETON_ROW_WIDTHS = listOf(0.72f, 0.58f, 0.8f, 0.64f, 0.76f, 0.52f, 0.68f)

@Preview
@Composable
private fun MediaListScreenLoadingPreview() {
    val loading = PagingData.empty<MediaListItem>(
        sourceLoadStates = LoadStates(
            refresh = LoadState.Loading,
            prepend = LoadState.NotLoading(endOfPaginationReached = false),
            append = LoadState.NotLoading(endOfPaginationReached = false),
        ),
    )
    MCOAssessmentTMDBTheme {
        MediaListScreen(
            state = MediaListState(MediaType.MOVIE, MediaListSource.Section(HomeSection.TRENDING)),
            items = flowOf(loading).collectAsLazyPagingItems(),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun MediaListScreenRowPreview() {
    val items = List(6) {
        MediaListItem(it, "Movie title", null, "2026-01-12", 8.4, "Overview, three lines max.", listOf(28, 18))
    }
    MCOAssessmentTMDBTheme {
        MediaListScreen(
            state = MediaListState(
                mediaType = MediaType.MOVIE,
                source = MediaListSource.ByGenre(Genre(35, "Comedy")),
                layout = ListLayout.ROW,
                genreNames = mapOf(28 to "Action", 18 to "Drama"),
            ),
            items = flowOf(PagingData.from(items)).collectAsLazyPagingItems(),
            onIntent = {},
        )
    }
}
