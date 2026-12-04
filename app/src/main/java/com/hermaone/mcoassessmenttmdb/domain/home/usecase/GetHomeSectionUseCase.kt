package com.hermaone.mcoassessmenttmdb.domain.home.usecase

import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

interface GetHomeSectionUseCase {
    suspend operator fun invoke(mediaType: MediaType, section: HomeSection): List<MediaItem>
}

class GetHomeSectionUseCaseImpl(
    private val repository: HomeRepository,
) : GetHomeSectionUseCase {

    override suspend fun invoke(mediaType: MediaType, section: HomeSection): List<MediaItem> =
        repository.getSection(mediaType, section)
            // TMDB can repeat a title within a list, which would break the ranking
            .distinctBy { it.id }
            .take(RAIL_SIZE)

    private companion object {
        const val RAIL_SIZE = 10
    }
}
