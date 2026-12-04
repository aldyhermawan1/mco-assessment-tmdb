package com.hermaone.mcoassessmenttmdb.domain.detail

import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.pickTrailer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PickTrailerTest {

    private fun video(key: String, kind: VideoKind, official: Boolean = false) = Video(key, key, kind, official)

    @Test
    fun `an official trailer comes first`() {
        val videos = listOf(
            video("teaser", VideoKind.TEASER, official = true),
            video("fan", VideoKind.TRAILER),
            video("official", VideoKind.TRAILER, official = true),
        )

        assertEquals("official", pickTrailer(videos)?.key)
    }

    @Test
    fun `any trailer comes before a teaser`() {
        val videos = listOf(video("teaser", VideoKind.TEASER, official = true), video("fan", VideoKind.TRAILER))

        assertEquals("fan", pickTrailer(videos)?.key)
    }

    @Test
    fun `a teaser is used when there is no trailer`() {
        val videos = listOf(video("clip", VideoKind.OTHER, official = true), video("teaser", VideoKind.TEASER))

        assertEquals("teaser", pickTrailer(videos)?.key)
    }

    @Test
    fun `no trailer or teaser means no trailer`() {
        assertNull(pickTrailer(listOf(video("clip", VideoKind.OTHER, official = true))))
        assertNull(pickTrailer(emptyList()))
    }
}
