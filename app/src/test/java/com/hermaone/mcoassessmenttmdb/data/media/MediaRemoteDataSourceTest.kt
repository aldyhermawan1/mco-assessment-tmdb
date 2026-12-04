package com.hermaone.mcoassessmenttmdb.data.media

import com.hermaone.mcoassessmenttmdb.core.network.model.PagedResponse
import com.hermaone.mcoassessmenttmdb.data.media.model.response.MediaItemResponse
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaApiClient
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSourceImpl
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class MediaRemoteDataSourceTest {

    private val api: MediaApiClient = mockk()
    private val dataSource = MediaRemoteDataSourceImpl(api)
    private val empty = Response.success(PagedResponse<MediaItemResponse>())

    @Before
    fun setUp() {
        coEvery { api.getTrending(any(), any()) } returns empty
        coEvery { api.getTopRated(any(), any()) } returns empty
        coEvery { api.getUpcomingMovies(any()) } returns empty
        coEvery { api.discover(any(), any(), any(), any(), any(), any()) } returns empty
    }

    @Test
    fun `trending and top rated use the media type's path`() = runTest {
        dataSource.getSection(MediaType.TV, HomeSection.TRENDING, page = 2)
        dataSource.getSection(MediaType.MOVIE, HomeSection.TOP_RATED, page = 3)

        coVerify { api.getTrending("tv", 2) }
        coVerify { api.getTopRated("movie", 3) }
    }

    @Test
    fun `upcoming movies use movie upcoming`() = runTest {
        dataSource.getSection(MediaType.MOVIE, HomeSection.UPCOMING, page = 1)

        coVerify { api.getUpcomingMovies(1) }
    }

    @Test
    fun `upcoming tv discovers shows first airing from today`() = runTest {
        dataSource.getSection(MediaType.TV, HomeSection.UPCOMING, page = 4)

        coVerify { api.discover("tv", 4, null, todayIso(), any(), any()) }
    }

    @Test
    fun `a genre discovers by genre id`() = runTest {
        dataSource.getByGenre(MediaType.MOVIE, genreId = 35, page = 1)

        coVerify { api.discover("movie", 1, 35, null, any(), any()) }
    }
}
