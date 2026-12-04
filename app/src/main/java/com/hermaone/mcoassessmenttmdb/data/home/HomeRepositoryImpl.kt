package com.hermaone.mcoassessmenttmdb.data.home

import com.hermaone.mcoassessmenttmdb.data.media.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType

class HomeRepositoryImpl(
    override val remoteDataSource: MediaRemoteDataSource,
) : HomeRepository {

    /** A rail only shows the first page. */
    override suspend fun getSection(mediaType: MediaType, section: HomeSection): List<MediaItem> =
        remoteDataSource.getSection(mediaType, section, page = 1).results.map { it.toDomain() }
}
