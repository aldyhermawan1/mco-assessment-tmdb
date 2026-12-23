package com.hermaone.mcoassessmenttmdb.presentation.detail

import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetMediaDetailUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetReviewsPreviewUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetTrailerUseCase
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.ScreenError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getDetail: GetMediaDetailUseCase = mockk()
    private val getTrailer: GetTrailerUseCase = mockk()
    private val getReviews: GetReviewsPreviewUseCase = mockk()
    private val favorites: FavoriteRepository = mockk(relaxed = true)
    private val isFavorite = MutableStateFlow(false)

    private val detail = MediaDetail(
        id = 7, title = "Dune", tagline = null, overview = null, posterUrl = null, backdropUrl = null,
        releaseDate = null, runtimeMinutes = null, status = null, rating = null, voteCount = 0,
        genres = emptyList(), originalLanguage = null,
    )
    private val trailer = Video("abc", "Trailer", VideoKind.TRAILER, official = true)
    private val reviews = ReviewsPreview(totalResults = 0, reviews = emptyList())

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        coEvery { getDetail(any(), any()) } returns detail
        coEvery { getTrailer(any(), any()) } returns trailer
        coEvery { getReviews(any(), any()) } returns reviews
        every { favorites.observeIsFavorite(any(), any()) } returns isFavorite
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.viewModel() =
        DetailViewModel(MediaType.MOVIE, 7, getDetail, getTrailer, getReviews, favorites).also { runCurrent() }

    @Test
    fun `the favorite button adds, then removes`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onIntent(DetailIntent.ToggleFavorite)
        runCurrent()
        coVerify { favorites.add(MediaType.MOVIE, match { it.id == 7 && it.title == "Dune" }) }

        isFavorite.value = true
        runCurrent()
        assertTrue(viewModel.state.value.isFavorite)
        viewModel.onIntent(DetailIntent.ToggleFavorite)
        runCurrent()
        coVerify { favorites.remove(MediaType.MOVIE, 7) }
    }

    @Test
    fun `loads every part of the given title`() = runTest(dispatcher) {
        val state = viewModel().state.value

        assertEquals(ScreenState.Success(detail), state.detail)
        assertEquals(ScreenState.Success(trailer), state.trailer)
        assertEquals(ScreenState.Success(reviews), state.reviews)
        coVerify(exactly = 1) { getDetail(MediaType.MOVIE, 7) }
        coVerify(exactly = 1) { getTrailer(MediaType.MOVIE, 7) }
        coVerify(exactly = 1) { getReviews(MediaType.MOVIE, 7) }
    }

    @Test
    fun `each part shows as soon as it arrives, without waiting for the others`() = runTest(dispatcher) {
        val pendingDetail = CompletableDeferred<MediaDetail>()
        coEvery { getDetail(any(), any()) } coAnswers { pendingDetail.await() }

        val viewModel = viewModel()

        assertEquals(ScreenState.Loading, viewModel.state.value.detail)
        assertEquals(ScreenState.Success(trailer), viewModel.state.value.trailer)
        assertEquals(ScreenState.Success(reviews), viewModel.state.value.reviews)

        pendingDetail.complete(detail)
        runCurrent()
        assertEquals(ScreenState.Success(detail), viewModel.state.value.detail)
    }

    @Test
    fun `a failed detail call replaces the screen with an error`() = runTest(dispatcher) {
        coEvery { getDetail(any(), any()) } throws ConnectionLostException(IOException())

        assertEquals(ScreenError.OFFLINE, viewModel().state.value.fullScreenError)
    }

    @Test
    fun `failed reviews or trailer only affect their own part`() = runTest(dispatcher) {
        coEvery { getTrailer(any(), any()) } throws IOException()
        coEvery { getReviews(any(), any()) } throws IOException()

        val state = viewModel().state.value

        assertNull(state.fullScreenError)
        assertTrue(state.reviews is ScreenState.Error)
    }

    @Test
    fun `a rejected token is a full-screen error whichever call it comes from`() = runTest(dispatcher) {
        coEvery { getReviews(any(), any()) } throws ApiException(httpStatusCode = 401, message = "Invalid API key")

        assertEquals(ScreenError.UNAUTHORIZED, viewModel().state.value.fullScreenError)
    }

    @Test
    fun `retry reloads only the parts that failed`() = runTest(dispatcher) {
        coEvery { getDetail(any(), any()) } throws IOException()
        val viewModel = viewModel()
        coEvery { getDetail(any(), any()) } returns detail

        viewModel.onIntent(DetailIntent.Retry)
        runCurrent()

        assertEquals(ScreenState.Success(detail), viewModel.state.value.detail)
        coVerify(exactly = 2) { getDetail(any(), any()) }
        coVerify(exactly = 1) { getTrailer(any(), any()) }
        coVerify(exactly = 1) { getReviews(any(), any()) }
    }

    @Test
    fun `retrying reviews reloads them`() = runTest(dispatcher) {
        coEvery { getReviews(any(), any()) } throws IOException()
        val viewModel = viewModel()
        coEvery { getReviews(any(), any()) } returns reviews

        viewModel.onIntent(DetailIntent.RetryReviews)
        runCurrent()

        assertEquals(ScreenState.Success(reviews), viewModel.state.value.reviews)
    }

    @Test
    fun `the trailer only plays once asked, and a failure offers YouTube`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(TrailerPlayback.IDLE, viewModel.state.value.playback)

        viewModel.onIntent(DetailIntent.PlayTrailer)
        assertEquals(TrailerPlayback.PLAYING, viewModel.state.value.playback)

        viewModel.onIntent(DetailIntent.TrailerFailed)
        assertEquals(TrailerPlayback.FAILED, viewModel.state.value.playback)

        viewModel.effect.test {
            viewModel.onIntent(DetailIntent.WatchOnYouTube)
            assertEquals(DetailEffect.OpenUrl("https://www.youtube.com/watch?v=abc"), awaitItem())
        }
    }

    @Test
    fun `clicks become navigation effects`() = runTest(dispatcher) {
        val viewModel = viewModel()
        val comedy = Genre(35, "Comedy")

        viewModel.effect.test {
            viewModel.onIntent(DetailIntent.ClickGenre(comedy))
            assertEquals(DetailEffect.NavigateToGenre(MediaType.MOVIE, comedy), awaitItem())
            viewModel.onIntent(DetailIntent.ClickSeeAllReviews)
            assertEquals(DetailEffect.NavigateToReviews(MediaType.MOVIE, 7, "Dune"), awaitItem())
            viewModel.onIntent(DetailIntent.ClickBack)
            assertEquals(DetailEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `leaving for another screen stops the trailer`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(DetailIntent.PlayTrailer)

        viewModel.onIntent(DetailIntent.ClickSeeAllReviews)

        assertEquals(TrailerPlayback.IDLE, viewModel.state.value.playback)
    }
}
