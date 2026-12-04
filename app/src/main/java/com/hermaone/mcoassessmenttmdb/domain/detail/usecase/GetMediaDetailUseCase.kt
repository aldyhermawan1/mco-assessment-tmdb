package com.hermaone.mcoassessmenttmdb.domain.detail.usecase

import com.hermaone.mcoassessmenttmdb.domain.detail.DetailRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

interface GetMediaDetailUseCase {
    suspend operator fun invoke(mediaType: MediaType, id: Int): MediaDetail
}

class GetMediaDetailUseCaseImpl(
    private val repository: DetailRepository,
) : GetMediaDetailUseCase {

    override suspend fun invoke(mediaType: MediaType, id: Int): MediaDetail = repository.getDetail(mediaType, id)
}
