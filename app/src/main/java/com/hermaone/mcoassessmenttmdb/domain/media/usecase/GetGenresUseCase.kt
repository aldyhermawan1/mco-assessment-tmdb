package com.hermaone.mcoassessmenttmdb.domain.media.usecase

import com.hermaone.mcoassessmenttmdb.domain.media.GenreRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

interface GetGenresUseCase {
    suspend operator fun invoke(mediaType: MediaType): List<Genre>
}

class GetGenresUseCaseImpl(
    private val repository: GenreRepository,
) : GetGenresUseCase {

    override suspend fun invoke(mediaType: MediaType): List<Genre> = repository.getGenres(mediaType)
}
