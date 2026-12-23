package com.hermaone.mcoassessmenttmdb.presentation.detail

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenError
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.DetailFacts
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.DetailGenres
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.DetailHeader
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.DetailHero
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.DetailOverview
import com.hermaone.mcoassessmenttmdb.presentation.detail.components.ReviewsSection
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbDarkBlue
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import timber.log.Timber

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun DetailRoute(
    mediaType: MediaType,
    id: Int,
    onNavigateBack: () -> Unit,
    onNavigateToGenre: (MediaType, Genre) -> Unit,
    onNavigateToReviews: (MediaType, id: Int, title: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = koinViewModel { parametersOf(mediaType, id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)
    val currentOnNavigateToGenre by rememberUpdatedState(onNavigateToGenre)
    val currentOnNavigateToReviews by rememberUpdatedState(onNavigateToReviews)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                DetailEffect.NavigateBack -> currentOnNavigateBack()
                is DetailEffect.NavigateToGenre -> currentOnNavigateToGenre(effect.mediaType, effect.genre)
                is DetailEffect.NavigateToReviews ->
                    currentOnNavigateToReviews(effect.mediaType, effect.id, effect.title)

                // No app or browser can open it: nothing else to offer
                is DetailEffect.OpenUrl -> runCatching { uriHandler.openUri(effect.url) }
                    .onFailure { Timber.w(it, "Couldn't open ${effect.url}") }
            }
        }
    }

    DetailScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

/** Stateless UI: renders [state], reports user actions as [DetailIntent]. */
@Composable
fun DetailScreen(
    state: DetailState,
    onIntent: (DetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = state.fullScreenError
    // The hero is dark, so the status bar icons go light while it shows
    LightStatusBarIcons(enabled = error == null)

    Surface(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (error != null) {
                FullScreenError(
                    error = error,
                    onRetry = { onIntent(DetailIntent.Retry) },
                    modifier = Modifier.systemBarsPadding(),
                )
            } else {
                DetailContent(state, onIntent)
                // Keeps scrolled content from showing under the status bar icons
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsTopHeight(WindowInsets.statusBars)
                        .background(TmdbDarkBlue),
                )
            }
            // Over everything, so back works before anything has loaded
            BackButton(
                onClick = { onIntent(DetailIntent.ClickBack) },
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(8.dp),
            )
            // Only once loaded, since it saves the title and poster
            if (state.detail is ScreenState.Success && error == null) {
                FavoriteButton(
                    isFavorite = state.isFavorite,
                    onClick = { onIntent(DetailIntent.ToggleFavorite) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.4f),
        contentColor = if (isFavorite) Color.Red else Color.White,
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_favorite),
                contentDescription = stringResource(
                    if (isFavorite) R.string.detail_favorite_remove else R.string.detail_favorite_add,
                ),
            )
        }
    }
}

@Composable
private fun DetailContent(state: DetailState, onIntent: (DetailIntent) -> Unit) {
    // A plain scrolling column rather than a lazy one: the page is short, and the player must not
    // be released when it scrolls out of view
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TmdbDarkBlue)
                .statusBarsPadding(),
        ) {
            DetailHero(
                trailer = state.trailer,
                detail = state.detail,
                playback = state.playback,
                onPlay = { onIntent(DetailIntent.PlayTrailer) },
                onPlaybackError = { onIntent(DetailIntent.TrailerFailed) },
                onWatchOnYouTube = { onIntent(DetailIntent.WatchOnYouTube) },
            )
        }
        DetailHeader(state.mediaType, state.detail)
        DetailGenres(state.detail, onClick = { onIntent(DetailIntent.ClickGenre(it)) })
        DetailOverview(state.detail)
        DetailFacts(state.mediaType, state.detail)
        ReviewsSection(
            reviews = state.reviews,
            onSeeAll = { onIntent(DetailIntent.ClickSeeAllReviews) },
            onRetry = { onIntent(DetailIntent.RetryReviews) },
        )
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White,
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.action_back),
            )
        }
    }
}

/** Light status bar icons while on screen, restoring the previous look when it leaves. */
@Composable
private fun LightStatusBarIcons(enabled: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view, enabled) {
        val window = view.context.findActivity()?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)
        val previous = controller.isAppearanceLightStatusBars
        if (enabled) controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = previous }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Preview
@Composable
private fun DetailScreenLoadingPreview() {
    MCOAssessmentTMDBTheme {
        DetailScreen(state = DetailState(MediaType.MOVIE, id = 1), onIntent = {})
    }
}

@Preview(heightDp = 1400)
@Composable
private fun DetailScreenContentPreview() {
    val detail = MediaDetail(
        id = 1,
        title = "Movie title",
        tagline = "Tagline goes here",
        overview = "The movie's overview text from TMDB, shown in full.",
        posterUrl = null,
        backdropUrl = null,
        releaseDate = "2026-03-12",
        runtimeMinutes = 146,
        status = "Released",
        rating = 7.8,
        voteCount = 12345,
        genres = listOf(Genre(28, "Action"), Genre(878, "Science Fiction")),
        originalLanguage = "en",
        budget = 190_000_000,
    )
    val review = Review("1", "Reviewer name", null, 8.0, "Review text, four lines max.", "2026-03-02")
    MCOAssessmentTMDBTheme {
        DetailScreen(
            state = DetailState(
                mediaType = MediaType.MOVIE,
                id = 1,
                detail = ScreenState.Success(detail),
                // No trailer: the backdrop shows instead
                trailer = ScreenState.Success(null),
                reviews = ScreenState.Success(ReviewsPreview(42, listOf(review))),
            ),
            onIntent = {},
        )
    }
}
