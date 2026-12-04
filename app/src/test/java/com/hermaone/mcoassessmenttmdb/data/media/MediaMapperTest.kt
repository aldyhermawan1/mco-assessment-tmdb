package com.hermaone.mcoassessmenttmdb.data.media

import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.model.response.MediaItemResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaMapperTest {

    @Test
    fun `movies use title and release date`() {
        val item = MediaItemResponse(id = 1, title = "Dune", releaseDate = "2021-10-22").toDomain()

        assertEquals("Dune", item.title)
        assertEquals("2021-10-22", item.releaseDate)
    }

    @Test
    fun `tv shows use name and first air date`() {
        val item = MediaItemResponse(id = 1, name = "Severance", firstAirDate = "2022-02-18").toDomain()

        assertEquals("Severance", item.title)
        assertEquals("2022-02-18", item.releaseDate)
    }

    @Test
    fun `a rating without votes is not a rating`() {
        assertNull(MediaItemResponse(id = 1, voteAverage = 0.0, voteCount = 0).toDomain().rating)
        assertEquals(7.8, MediaItemResponse(id = 1, voteAverage = 7.8, voteCount = 12).toDomain().rating)
    }

    @Test
    fun `blank values become null`() {
        val item = MediaItemResponse(id = 1, posterPath = "", releaseDate = "", overview = " ").toDomain()

        assertNull(item.posterUrl)
        assertNull(item.releaseDate)
        assertNull(item.overview)
    }
}
