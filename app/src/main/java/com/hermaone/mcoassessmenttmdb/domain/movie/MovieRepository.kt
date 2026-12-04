package com.hermaone.mcoassessmenttmdb.domain.movie

import androidx.paging.PagingData
import com.hermaone.mcoassessmenttmdb.core.base.BaseRepository
import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository : BaseRepository {
    fun discoverMovies(genreId: Int? = null): Flow<PagingData<Movie>>
}
