package com.hermaone.mcoassessmenttmdb.data.detail

import com.hermaone.mcoassessmenttmdb.data.detail.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.detail.mapper.toDomainOrNull
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.AuthorDetailsResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.MediaDetailResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.NetworkResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.ReviewResponse
import com.hermaone.mcoassessmenttmdb.data.detail.model.response.VideoResponse
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DetailMapperTest {

    @Test
    fun `movies use title, release date and runtime`() {
        val detail = MediaDetailResponse(id = 1, title = "Dune", releaseDate = "2021-10-22", runtime = 155).toDomain()

        assertEquals("Dune", detail.title)
        assertEquals("2021-10-22", detail.releaseDate)
        assertEquals(155, detail.runtimeMinutes)
    }

    @Test
    fun `tv shows use name, first air date and episode runtime`() {
        val detail = MediaDetailResponse(
            id = 1,
            name = "Severance",
            firstAirDate = "2022-02-18",
            episodeRunTime = listOf(55, 40),
            numberOfSeasons = 2,
            networks = listOf(NetworkResponse("Apple TV+"), NetworkResponse(" ")),
        ).toDomain()

        assertEquals("Severance", detail.title)
        assertEquals("2022-02-18", detail.releaseDate)
        assertEquals(55, detail.runtimeMinutes)
        assertEquals(2, detail.seasons)
        assertEquals(listOf("Apple TV+"), detail.networks)
    }

    @Test
    fun `unknown figures become null`() {
        val detail = MediaDetailResponse(
            id = 1, tagline = "", runtime = 0, budget = 0, revenue = 0, voteAverage = 0.0, voteCount = 0,
        ).toDomain()

        assertNull(detail.tagline)
        assertNull(detail.runtimeMinutes)
        assertNull(detail.budget)
        assertNull(detail.revenue)
        assertNull(detail.rating)
        assertNull(detail.backdropUrl)
    }

    @Test
    fun `only YouTube videos can be played`() {
        assertNull(VideoResponse(key = "abc", site = "Vimeo", type = "Trailer").toDomainOrNull())
        assertNull(VideoResponse(key = "", site = "YouTube", type = "Trailer").toDomainOrNull())
        assertEquals(
            VideoKind.TEASER,
            VideoResponse(key = "abc", site = "YouTube", type = "Teaser").toDomainOrNull()?.kind,
        )
    }

    @Test
    fun `a review prefers the author's name and keeps only the date`() {
        val review = ReviewResponse(
            id = "r1",
            author = "jdoe",
            authorDetails = AuthorDetailsResponse(name = "Jane Doe", rating = 8.0),
            content = "  Great.  ",
            createdAt = "2023-02-27T12:34:56.789Z",
        ).toDomain()

        assertEquals("Jane Doe", review.author)
        assertEquals("Great.", review.content)
        assertEquals("2023-02-27", review.createdAt)
        assertEquals(8.0, review.rating)
    }

    @Test
    fun `gravatar avatars lose their leading slash`() {
        val review = ReviewResponse(
            id = "r1",
            authorDetails = AuthorDetailsResponse(avatarPath = "/https://secure.gravatar.com/avatar/x.jpg"),
        ).toDomain()

        assertEquals("https://secure.gravatar.com/avatar/x.jpg", review.avatarUrl)
    }
}
