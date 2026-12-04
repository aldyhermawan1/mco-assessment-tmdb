package com.hermaone.mcoassessmenttmdb.data.media

import com.hermaone.mcoassessmenttmdb.data.media.local.GenreCache
import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.media.GenreRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

class GenreRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
    private val genreCache: GenreCache,
) : GenreRepository {

    override suspend fun getGenres(mediaType: MediaType): List<Genre> =
        remoteDataSource.getGenres(mediaType)
            .map { it.toDomain() }
            .also { genreCache[mediaType] = it }

    override suspend fun getCachedGenres(mediaType: MediaType): List<Genre> =
        genreCache[mediaType] ?: getGenres(mediaType)
}
