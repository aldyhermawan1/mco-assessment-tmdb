package com.hermaone.mcoassessmenttmdb.domain.home.usecase

import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType

interface GetGenresUseCase {
    suspend operator fun invoke(mediaType: MediaType): List<Genre>
}

class GetGenresUseCaseImpl(
    private val repository: HomeRepository,
) : GetGenresUseCase {

    override suspend fun invoke(mediaType: MediaType): List<Genre> = repository.getGenres(mediaType)
}
