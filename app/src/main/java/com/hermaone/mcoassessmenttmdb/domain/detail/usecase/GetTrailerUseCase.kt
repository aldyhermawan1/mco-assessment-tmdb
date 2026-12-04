package com.hermaone.mcoassessmenttmdb.domain.detail.usecase

import com.hermaone.mcoassessmenttmdb.domain.detail.DetailRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Video
import com.hermaone.mcoassessmenttmdb.domain.detail.model.VideoKind
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

/** The video to play at the top of the Detail screen, or null when the title has none. */
interface GetTrailerUseCase {
    suspend operator fun invoke(mediaType: MediaType, id: Int): Video?
}

class GetTrailerUseCaseImpl(
    private val repository: DetailRepository,
) : GetTrailerUseCase {

    override suspend fun invoke(mediaType: MediaType, id: Int): Video? =
        pickTrailer(repository.getVideos(mediaType, id))
}

/** A trailer before a teaser, an official video before a fan upload. Any other kind of video is not used. */
internal fun pickTrailer(videos: List<Video>): Video? =
    listOf(VideoKind.TRAILER, VideoKind.TEASER).firstNotNullOfOrNull { kind ->
        val ofKind = videos.filter { it.kind == kind }
        ofKind.firstOrNull { it.official } ?: ofKind.firstOrNull()
    }
