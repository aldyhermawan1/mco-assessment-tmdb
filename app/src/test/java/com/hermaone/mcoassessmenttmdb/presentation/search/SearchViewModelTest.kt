package com.hermaone.mcoassessmenttmdb.presentation.search

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import com.hermaone.mcoassessmenttmdb.domain.search.usecase.SearchMediaUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val search: SearchMediaUseCase = mockk()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { search(any(), any()) } returns emptyFlow()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        SearchViewModel(MediaType.TV, savedState, search).also {
            it.results.launchIn(backgroundScope)
            runCurrent()
        }

    private fun TestScope.type(viewModel: SearchViewModel, query: String, waitMillis: Long) {
        viewModel.onIntent(SearchIntent.ChangeQuery(query))
        advanceTimeBy(waitMillis.milliseconds)
        runCurrent()
    }

    @Test
    fun `fewer than 3 characters never search`() = runTest(dispatcher) {
        val viewModel = viewModel()

        type(viewModel, "du", 1_000)
        type(viewModel, "  du  ", 1_000)

        assertNull(viewModel.state.value.searchedQuery)
        verify(exactly = 0) { search(any(), any()) }
    }

    @Test
    fun `only the query left after the debounce is searched`() = runTest(dispatcher) {
        val viewModel = viewModel()

        type(viewModel, "dun", SEARCH_DEBOUNCE_MILLIS - 1)
        type(viewModel, "dune", SEARCH_DEBOUNCE_MILLIS - 1)
        verify(exactly = 0) { search(any(), any()) }
        advanceTimeBy(1)
        runCurrent()

        assertEquals("dune", viewModel.state.value.searchedQuery)
        verify(exactly = 1) { search(MediaType.TV, "dune") }
        verify(exactly = 0) { search(any(), "dun") }
    }

    @Test
    fun `a trailing space does not search again`() = runTest(dispatcher) {
        val viewModel = viewModel()
        type(viewModel, "dune", SEARCH_DEBOUNCE_MILLIS)

        type(viewModel, "dune ", SEARCH_DEBOUNCE_MILLIS)

        verify(exactly = 1) { search(any(), any()) }
    }

    @Test
    fun `the keyboard search button skips the debounce`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onIntent(SearchIntent.ChangeQuery("dune"))
        viewModel.onIntent(SearchIntent.SubmitQuery)
        runCurrent()

        verify(exactly = 1) { search(MediaType.TV, "dune") }
    }

    @Test
    fun `shortening the query drops the search`() = runTest(dispatcher) {
        val viewModel = viewModel()
        type(viewModel, "dune", SEARCH_DEBOUNCE_MILLIS)

        type(viewModel, "du", 0)

        assertNull(viewModel.state.value.searchedQuery)
    }

    @Test
    fun `a saved query is searched again`() = runTest(dispatcher) {
        val viewModel = viewModel(SavedStateHandle(mapOf("query" to "dune")))

        advanceTimeBy(SEARCH_DEBOUNCE_MILLIS)
        runCurrent()

        assertEquals("dune", viewModel.state.value.query)
        verify(exactly = 1) { search(MediaType.TV, "dune") }
    }

    @Test
    fun `ClickItem navigates with the media type`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.effect.test {
            viewModel.onIntent(SearchIntent.ClickItem(SearchResult(7, "Dune", null, null, null, null)))

            assertEquals(SearchEffect.NavigateToDetail(MediaType.TV, 7), awaitItem())
        }
    }
}
