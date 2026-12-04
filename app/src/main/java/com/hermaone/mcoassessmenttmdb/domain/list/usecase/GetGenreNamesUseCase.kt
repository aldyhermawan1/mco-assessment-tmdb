package com.hermaone.mcoassessmenttmdb.domain.list.usecase

import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType

/** Genre names by id, reusing the genres Home already loaded. */
interface GetGenreNamesUseCase {
    suspend operator fun invoke(mediaType: MediaType): Map<Int, String>
}

class GetGenreNamesUseCaseImpl(
    private val repository: HomeRepository,
) : GetGenreNamesUseCase {

    override suspend fun invoke(mediaType: MediaType): Map<Int, String> =
        repository.getCachedGenres(mediaType)
            .filter { it.name.isNotBlank() }
            .associate { it.id to it.name }
}
