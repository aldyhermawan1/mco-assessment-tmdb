package com.hermaone.mcoassessmenttmdb.presentation.home

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.FullScreenError
import com.hermaone.mcoassessmenttmdb.presentation.common.labelRes
import com.hermaone.mcoassessmenttmdb.presentation.common.searchHintRes
import com.hermaone.mcoassessmenttmdb.presentation.home.components.FavoritesRail
import com.hermaone.mcoassessmenttmdb.presentation.home.components.GenreSection
import com.hermaone.mcoassessmenttmdb.presentation.home.components.MediaRail
import com.hermaone.mcoassessmenttmdb.presentation.home.components.SearchBarButton
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import org.koin.androidx.compose.koinViewModel

/** Stateful entry point: owns the ViewModel, collects state/effects and forwards intents. */
@Composable
fun HomeRoute(
    onNavigateToSearch: (MediaType) -> Unit,
    onNavigateToGenre: (MediaType, Genre) -> Unit,
    onNavigateToList: (MediaType, HomeSection) -> Unit,
    onNavigateToDetail: (MediaType, id: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val refreshFailed = stringResource(R.string.home_refresh_failed)
    val currentOnNavigateToSearch by rememberUpdatedState(onNavigateToSearch)
    val currentOnNavigateToGenre by rememberUpdatedState(onNavigateToGenre)
    val currentOnNavigateToList by rememberUpdatedState(onNavigateToList)
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToSearch -> currentOnNavigateToSearch(effect.mediaType)
                is HomeEffect.NavigateToGenre -> currentOnNavigateToGenre(effect.mediaType, effect.genre)
                is HomeEffect.NavigateToList -> currentOnNavigateToList(effect.mediaType, effect.section)
                is HomeEffect.NavigateToDetail -> currentOnNavigateToDetail(effect.mediaType, effect.id)
                HomeEffect.ShowRefreshFailed ->
                    Toast.makeText(context, refreshFailed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    HomeScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

/** Stateless UI: renders [state], reports user actions as [HomeIntent]. */
@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mediaType = state.selectedTab
    // Keeps each tab's scroll position while the other one is shown
    val tabStateHolder = rememberSaveableStateHolder()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            HomeBottomBar(selected = mediaType, onSelect = { onIntent(HomeIntent.SelectTab(it)) })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            HomeHeader(mediaType)
            SearchBarButton(
                hint = stringResource(mediaType.searchHintRes()),
                onClick = { onIntent(HomeIntent.ClickSearch) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            key(mediaType) {
                tabStateHolder.SaveableStateProvider(mediaType.name) {
                    HomeTabContent(mediaType = mediaType, tab = state.tab(mediaType), onIntent = onIntent)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabContent(
    mediaType: MediaType,
    tab: HomeTabState,
    onIntent: (HomeIntent) -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = tab.isRefreshing,
        onRefresh = { onIntent(HomeIntent.Refresh) },
        modifier = Modifier.fillMaxSize(),
    ) {
        val error = tab.fullScreenError
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp),
        ) {
            if (error != null) {
                // Inside the list so pull to refresh still works
                item(key = "error") {
                    FullScreenError(
                        error = error,
                        onRetry = { onIntent(HomeIntent.RetryAll) },
                        modifier = Modifier.fillParentMaxSize(),
                    )
                }
            } else {
                item(key = "genres") {
                    GenreSection(
                        genres = tab.genres,
                        onClick = { onIntent(HomeIntent.ClickGenre(it)) },
                        onRetry = { onIntent(HomeIntent.RetryGenres) },
                    )
                }
                if (tab.favorites.isNotEmpty()) {
                    item(key = "favorites") {
                        FavoritesRail(
                            mediaType = mediaType,
                            items = tab.favorites,
                            onItemClick = { onIntent(HomeIntent.ClickItem(it)) },
                        )
                    }
                }
                HomeSection.entries.forEach { section ->
                    item(key = section.name) {
                        MediaRail(
                            mediaType = mediaType,
                            section = section,
                            items = tab.sections.getValue(section),
                            onItemClick = { onIntent(HomeIntent.ClickItem(it)) },
                            onSeeAll = { onIntent(HomeIntent.ClickSeeAll(section)) },
                            onRetry = { onIntent(HomeIntent.RetrySection(section)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(mediaType: MediaType) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(mediaType.labelRes()),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Image(
            painter = painterResource(R.drawable.tmdb_logo),
            contentDescription = stringResource(R.string.splash_logo),
            modifier = Modifier.width(64.dp),
        )
    }
}

@Composable
private fun HomeBottomBar(selected: MediaType, onSelect: (MediaType) -> Unit) {
    NavigationBar {
        MediaType.entries.forEach { type ->
            NavigationBarItem(
                selected = type == selected,
                onClick = { onSelect(type) },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (type == MediaType.MOVIE) R.drawable.ic_movie else R.drawable.ic_tv,
                        ),
                        contentDescription = null,
                    )
                },
                label = { Text(stringResource(type.labelRes())) },
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenLoadingPreview() {
    MCOAssessmentTMDBTheme { HomeScreen(state = HomeState(), onIntent = {}) }
}

@Preview
@Composable
private fun HomeScreenContentPreview() {
    val items = List(4) { MediaItem(it, "Movie title", null, "2026-01-12", if (it == 1) null else 7.8) }
    MCOAssessmentTMDBTheme {
        HomeScreen(
            state = HomeState(
                movies = HomeTabState(
                    genres = ScreenState.Success(listOf(Genre(1, "Action"), Genre(2, "Adventure"))),
                    sections = mapOf(
                        HomeSection.TRENDING to ScreenState.Success(items),
                        HomeSection.TOP_RATED to ScreenState.Offline,
                        HomeSection.UPCOMING to ScreenState.Success(emptyList()),
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
