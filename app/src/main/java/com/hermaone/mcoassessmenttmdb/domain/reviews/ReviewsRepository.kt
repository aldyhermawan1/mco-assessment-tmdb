package com.hermaone.mcoassessmenttmdb.domain.reviews

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import kotlinx.coroutines.flow.Flow

interface ReviewsRepository : BaseRepository {
    /** Every review of a title, in TMDB's order. [onTotal] gets the count TMDB sends with each page. */
    fun getReviews(mediaType: MediaType, id: Int, onTotal: (Int) -> Unit): Flow<PagingData<Review>>
}
