package com.hermaone.mcoassessmenttmdb.domain.detail

import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** Each part of the Detail screen has its own call, so each one shows as soon as it arrives. */
interface DetailRepository : BaseRepository {
    suspend fun getDetail(mediaType: MediaType, id: Int): MediaDetail

    /** YouTube videos only, in TMDB's order. */
    suspend fun getVideos(mediaType: MediaType, id: Int): List<Video>

    /** The first page of reviews. */
    suspend fun getReviews(mediaType: MediaType, id: Int): ReviewsPreview
}
