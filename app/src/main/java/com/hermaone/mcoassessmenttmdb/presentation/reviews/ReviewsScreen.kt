package com.hermaone.mcoassessmenttmdb.presentation.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.pagination.loadingPagingData
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.BackTopBar
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenError
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.ReviewCard
import com.hermaone.mcoassessmenttmdb.presentation.common.ReviewCardSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.pagingFooter
import com.hermaone.mcoassessmenttmdb.presentation.common.toScreenError
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private const val REVIEW_MAX_LINES = 6
private const val SKELETON_CARDS = 4
private val ListPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
private val ListSpacing = 12.dp

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun ReviewsRoute(
    mediaType: MediaType,
    id: Int,
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewsViewModel = koinViewModel { parametersOf(mediaType, id, title) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val reviews = viewModel.reviews.collectAsLazyPagingItems()
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ReviewsEffect.NavigateBack -> currentOnNavigateBack()
            }
        }
    }

    ReviewsScreen(state = state, reviews = reviews, onIntent = viewModel::onIntent, modifier = modifier)
}

/** Stateless UI: renders [state] and [reviews], reports user actions as [ReviewsIntent]. */
@Composable
fun ReviewsScreen(
    state: ReviewsState,
    reviews: LazyPagingItems<Review>,
    onIntent: (ReviewsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Held outside Render so the position survives leaving and coming back
    val listState = rememberLazyListState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            val count = state.total?.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.reviews_count, it, it) }
            BackTopBar(
                title = stringResource(R.string.detail_reviews),
                subtitle = listOfNotNull(state.title.takeIf { it.isNotBlank() }, count).joinToString(" · "),
                onBack = { onIntent(ReviewsIntent.ClickBack) },
            )
        },
    ) { innerPadding ->
        val content = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        reviews.Render(
            onLoading = { ReviewsSkeleton(content) },
            onError = { error -> FullScreenError(error.toScreenError(), reviews::retry, content) },
            onEmpty = {
                FullScreenMessage(
                    title = stringResource(R.string.detail_reviews_empty_title),
                    message = stringResource(R.string.detail_reviews_empty_message),
                    modifier = content,
                )
            },
            onSuccess = { ReviewsList(it, listState, content) },
        )
    }
}

@Composable
private fun ReviewsList(reviews: LazyPagingItems<Review>, listState: LazyListState, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(ListSpacing),
    ) {
        // No item key: a review can show up on two pages, and a duplicate key crashes the list
        items(count = reviews.itemCount) { index ->
            val review = reviews[index] ?: return@items
            ReviewCard(review = review, maxLines = REVIEW_MAX_LINES, expandable = true)
        }
        pagingFooter(reviews)
    }
}

@Composable
private fun ReviewsSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(ListSpacing),
        userScrollEnabled = false,
    ) {
        items(SKELETON_CARDS) { ReviewCardSkeleton(textLines = 3) }
    }
}

@Preview
@Composable
private fun ReviewsScreenLoadingPreview() {
    MCOAssessmentTMDBTheme {
        ReviewsScreen(
            state = ReviewsState(MediaType.MOVIE, 1, "Movie title"),
            reviews = flowOf(loadingPagingData<Review>()).collectAsLazyPagingItems(),
            onIntent = {},
        )
    }
}

@Preview
@Composable
private fun ReviewsScreenContentPreview() {
    val reviews = List(3) {
        Review("$it", "Reviewer name", null, if (it == 1) null else 8.0, "Review text.", "2026-02-28")
    }
    MCOAssessmentTMDBTheme {
        ReviewsScreen(
            state = ReviewsState(MediaType.MOVIE, 1, "Movie title", total = 42),
            reviews = flowOf(PagingData.from(reviews)).collectAsLazyPagingItems(),
            onIntent = {},
        )
    }
}
