package com.hermaone.mcoassessmenttmdb.presentation.list

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListItem
import com.hermaone.mcoassessmenttmdb.domain.list.model.MediaListSource
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetGenreNamesUseCase
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MediaListViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getList: GetMediaListUseCase = mockk()
    private val getGenreNames: GetGenreNamesUseCase = mockk()
    private val trending = MediaListSource.Section(HomeSection.TRENDING)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { getList(any(), any()) } returns emptyFlow()
        coEvery { getGenreNames(any()) } returns mapOf(28 to "Action")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(
        source: MediaListSource = trending,
        savedState: SavedStateHandle = SavedStateHandle(),
    ) = MediaListViewModel(MediaType.TV, source, savedState, getList, getGenreNames).also { runCurrent() }

    @Test
    fun `loads the list of the given media type and source`() = runTest(dispatcher) {
        val comedy = MediaListSource.ByGenre(Genre(35, "Comedy"))

        viewModel(source = comedy)

        verify(exactly = 1) { getList(MediaType.TV, comedy) }
    }

    @Test
    fun `starts as a grid and switches to rows`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(ListLayout.GRID, viewModel.state.value.layout)

        viewModel.onIntent(MediaListIntent.SelectLayout(ListLayout.ROW))

        assertEquals(ListLayout.ROW, viewModel.state.value.layout)
    }

    @Test
    fun `the chosen layout survives process death`() = runTest(dispatcher) {
        val savedState = SavedStateHandle()
        viewModel(savedState = savedState).onIntent(MediaListIntent.SelectLayout(ListLayout.ROW))

        val restored = viewModel(savedState = savedState)

        assertEquals(ListLayout.ROW, restored.state.value.layout)
    }

    @Test
    fun `genre names are loaded for the rows`() = runTest(dispatcher) {
        val viewModel = viewModel()

        assertEquals(mapOf(28 to "Action"), viewModel.state.value.genreNames)
    }

    @Test
    fun `failing to load genre names only leaves them out`() = runTest(dispatcher) {
        coEvery { getGenreNames(any()) } throws IOException()

        val viewModel = viewModel()

        assertTrue(viewModel.state.value.genreNames.isEmpty())
    }

    @Test
    fun `only Home sections are ranked`() = runTest(dispatcher) {
        assertTrue(viewModel().state.value.showsRank)
        assertFalse(viewModel(source = MediaListSource.ByGenre(Genre(35, "Comedy"))).state.value.showsRank)
    }

    @Test
    fun `clicks become navigation effects`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val item = MediaListItem(7, "Title", null, null, null, null, emptyList())

        viewModel.effect.test {
            viewModel.onIntent(MediaListIntent.ClickItem(item))
            assertEquals(MediaListEffect.NavigateToDetail(MediaType.TV, 7), awaitItem())
            viewModel.onIntent(MediaListIntent.ClickBack)
            assertEquals(MediaListEffect.NavigateBack, awaitItem())
        }
    }
}
