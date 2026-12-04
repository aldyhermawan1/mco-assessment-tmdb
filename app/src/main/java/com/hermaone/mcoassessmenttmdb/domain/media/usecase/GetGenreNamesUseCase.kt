package com.hermaone.mcoassessmenttmdb.domain.media.usecase

import com.hermaone.mcoassessmenttmdb.domain.media.GenreRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** Genre names by id, reusing the genres Home already loaded. */
interface GetGenreNamesUseCase {
    suspend operator fun invoke(mediaType: MediaType): Map<Int, String>
}

class GetGenreNamesUseCaseImpl(
    private val repository: GenreRepository,
) : GetGenreNamesUseCase {

    override suspend fun invoke(mediaType: MediaType): Map<Int, String> =
        repository.getCachedGenres(mediaType)
            .filter { it.name.isNotBlank() }
            .associate { it.id to it.name }
}
