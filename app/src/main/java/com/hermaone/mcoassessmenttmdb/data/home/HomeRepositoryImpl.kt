package com.hermaone.mcoassessmenttmdb.data.home

import com.hermaone.mcoassessmenttmdb.data.home.local.GenreCache
import com.hermaone.mcoassessmenttmdb.data.home.mapper.toDomain
import com.hermaone.mcoassessmenttmdb.data.home.remote.HomeRemoteDataSource
import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeRepositoryImpl(
    override val remoteDataSource: HomeRemoteDataSource,
    private val genreCache: GenreCache,
) : HomeRepository {

    override suspend fun getGenres(mediaType: MediaType): List<Genre> =
        remoteDataSource.getGenres(mediaType.path)
            .map { it.toDomain() }
            .also { genreCache[mediaType] = it }

    override suspend fun getCachedGenres(mediaType: MediaType): List<Genre> =
        genreCache[mediaType] ?: getGenres(mediaType)

    override suspend fun getSection(mediaType: MediaType, section: HomeSection): List<MediaItem> =
        when (section) {
            HomeSection.TRENDING -> remoteDataSource.getTrending(mediaType.path)
            HomeSection.TOP_RATED -> remoteDataSource.getTopRated(mediaType.path)
            HomeSection.UPCOMING -> when (mediaType) {
                MediaType.MOVIE -> remoteDataSource.getUpcomingMovies()
                MediaType.TV -> remoteDataSource.getUpcomingTv(fromDate = today())
            }
        }.map { it.toDomain() }

    private val MediaType.path: String
        get() = when (this) {
            MediaType.MOVIE -> "movie"
            MediaType.TV -> "tv"
        }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
