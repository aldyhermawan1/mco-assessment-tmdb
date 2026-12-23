package com.hermaone.mcoassessmenttmdb.presentation.home

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.presentation.common.ScreenError
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenresUseCase
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val item = MediaItem(550, "Fight Club", null, "1999-10-15", 8.4)
    private val getGenres: GetGenresUseCase = mockk()
    private val getSection: GetHomeSectionUseCase = mockk()
    private val favorites: FavoriteRepository = mockk(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { getGenres(any()) } returns emptyList()
        coEvery { getSection(any(), any()) } returns listOf(item)
        every { favorites.observeFavorites(any()) } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        HomeViewModel(savedState, getGenres, getSection, favorites)

    @Test
    fun `favorites show in the tab of their media type`() {
        every { favorites.observeFavorites(MediaType.TV) } returns flowOf(listOf(item))

        val state = viewModel().state.value

        assertEquals(listOf(item), state.tvShows.favorites)
        assertEquals(emptyList<MediaItem>(), state.movies.favorites)
    }

    @Test
    fun `the TV tab loads when first selected, and only once`() {
        val viewModel = viewModel()
        coVerify(exactly = 0) { getGenres(MediaType.TV) }

        viewModel.onIntent(HomeIntent.SelectTab(MediaType.TV))
        viewModel.onIntent(HomeIntent.SelectTab(MediaType.MOVIE))
        viewModel.onIntent(HomeIntent.SelectTab(MediaType.TV))

        coVerify(exactly = 1) { getGenres(MediaType.TV) }
    }

    @Test
    fun `the selected tab survives process death`() {
        val savedState = SavedStateHandle()
        viewModel(savedState).onIntent(HomeIntent.SelectTab(MediaType.TV))

        val restored = viewModel(savedState)

        assertEquals(MediaType.TV, restored.state.value.selectedTab)
        assertEquals(ScreenState.Success(listOf(item)), restored.state.value.tvShows.sections[HomeSection.TRENDING])
    }

    @Test
    fun `one failed section leaves the others and can be retried`() {
        coEvery { getSection(any(), HomeSection.TOP_RATED) } throws RuntimeException()
        val viewModel = viewModel()

        val tab = viewModel.state.value.movies
        assertNull(tab.fullScreenError)
        assertTrue(tab.sections[HomeSection.TOP_RATED] is ScreenState.Error)
        assertEquals(ScreenState.Success(listOf(item)), tab.sections[HomeSection.TRENDING])

        coEvery { getSection(any(), HomeSection.TOP_RATED) } returns listOf(item)
        viewModel.onIntent(HomeIntent.RetrySection(HomeSection.TOP_RATED))

        assertEquals(
            ScreenState.Success(listOf(item)),
            viewModel.state.value.movies.sections[HomeSection.TOP_RATED],
        )
    }

    @Test
    fun `everything failing offline shows the offline screen`() {
        coEvery { getGenres(any()) } throws ConnectionLostException(null)
        coEvery { getSection(any(), any()) } throws ConnectionLostException(null)

        assertEquals(ScreenError.OFFLINE, viewModel().state.value.movies.fullScreenError)
    }

    @Test
    fun `a rejected token takes over the whole tab`() {
        coEvery { getGenres(any()) } throws ApiException(httpStatusCode = 401)

        assertEquals(ScreenError.UNAUTHORIZED, viewModel().state.value.movies.fullScreenError)
    }

    @Test
    fun `a failed refresh keeps the content and says so`() = runTest {
        val viewModel = viewModel()
        coEvery { getSection(any(), any()) } throws RuntimeException()

        viewModel.effect.test {
            viewModel.onIntent(HomeIntent.Refresh)

            assertEquals(HomeEffect.ShowRefreshFailed, awaitItem())
        }
        val tab = viewModel.state.value.movies
        assertEquals(ScreenState.Success(listOf(item)), tab.sections[HomeSection.TRENDING])
        assertEquals(false, tab.isRefreshing)
    }

    @Test
    fun `ClickItem navigates with the selected tab`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(HomeIntent.SelectTab(MediaType.TV))

        viewModel.effect.test {
            viewModel.onIntent(HomeIntent.ClickItem(item))

            assertEquals(HomeEffect.NavigateToDetail(MediaType.TV, 550), awaitItem())
        }
    }
}
