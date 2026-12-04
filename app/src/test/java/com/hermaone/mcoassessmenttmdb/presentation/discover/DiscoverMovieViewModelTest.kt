package com.hermaone.mcoassessmenttmdb.presentation.discover

import androidx.paging.PagingData
import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import com.hermaone.mcoassessmenttmdb.domain.movie.usecase.GetDiscoverMoviesUseCase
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverMovieViewModelTest {

    private val getDiscoverMoviesUseCase: GetDiscoverMoviesUseCase = mockk {
        every { this@mockk.invoke(any()) } returns flowOf(PagingData.empty())
    }
    private lateinit var viewModel: DiscoverMovieViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = DiscoverMovieViewModel(getDiscoverMoviesUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `SelectGenre updates the selected genre`() {
        viewModel.onIntent(DiscoverMovieIntent.SelectGenre(genreId = 28, genreName = "Action"))

        assertEquals(28, viewModel.state.value.genreId)
        assertEquals("Action", viewModel.state.value.genreName)
    }

    @Test
    fun `Refresh bumps the refresh signal`() {
        viewModel.onIntent(DiscoverMovieIntent.Refresh)

        assertEquals(1, viewModel.state.value.refreshSignal)
    }

    @Test
    fun `ClickMovie sends a navigate effect with the movie id`() = runTest {
        viewModel.effect.test {
            viewModel.onIntent(DiscoverMovieIntent.ClickMovie(movie(id = 550)))

            assertEquals(DiscoverMovieEffect.NavigateToDetail(550), awaitItem())
        }
    }

    private fun movie(id: Int) = Movie(
        id = id,
        title = "Fight Club",
        overview = "",
        posterUrl = null,
        backdropUrl = null,
        releaseYear = "1999",
        rating = 8.4,
        genreIds = emptyList(),
    )
}
