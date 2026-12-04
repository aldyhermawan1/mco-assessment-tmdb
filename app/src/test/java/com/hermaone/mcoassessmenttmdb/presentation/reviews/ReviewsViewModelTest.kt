package com.hermaone.mcoassessmenttmdb.presentation.reviews

import app.cash.turbine.test
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.domain.reviews.usecase.GetReviewsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val getReviews: GetReviewsUseCase = mockk()
    private val onTotal = slot<(Int) -> Unit>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { getReviews(any(), any(), capture(onTotal)) } returns emptyFlow()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = ReviewsViewModel(MediaType.TV, 7, "Severance", getReviews)

    @Test
    fun `loads the reviews of the given title`() = runTest(dispatcher) {
        viewModel()

        verify(exactly = 1) { getReviews(MediaType.TV, 7, any()) }
    }

    @Test
    fun `the review count fills in once a page arrives`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertNull(viewModel.state.value.total)

        onTotal.captured(42)

        assertEquals(42, viewModel.state.value.total)
    }

    @Test
    fun `back navigates back`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.effect.test {
            viewModel.onIntent(ReviewsIntent.ClickBack)
            assertEquals(ReviewsEffect.NavigateBack, awaitItem())
        }
    }
}
