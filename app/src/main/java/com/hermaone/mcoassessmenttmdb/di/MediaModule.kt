package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.media.GenreRepositoryImpl
import com.hermaone.mcoassessmenttmdb.data.media.local.GenreCache
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaApiClient
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSource
import com.hermaone.mcoassessmenttmdb.data.media.remote.MediaRemoteDataSourceImpl
import com.hermaone.mcoassessmenttmdb.domain.media.GenreRepository
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenreNamesUseCase
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenreNamesUseCaseImpl
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenresUseCase
import com.hermaone.mcoassessmenttmdb.domain.media.usecase.GetGenresUseCaseImpl
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import retrofit2.Retrofit

/** The TMDB media API and genres, shared by Home, List and Search. */
val mediaModule = module {
    // Data
    single<MediaApiClient> { get<Retrofit>().create(MediaApiClient::class.java) }
    singleOf(::MediaRemoteDataSourceImpl) { bind<MediaRemoteDataSource>() }
    singleOf(::GenreCache)
    singleOf(::GenreRepositoryImpl) { bind<GenreRepository>() }

    // Domain
    factoryOf(::GetGenresUseCaseImpl) { bind<GetGenresUseCase>() }
    factoryOf(::GetGenreNamesUseCaseImpl) { bind<GetGenreNamesUseCase>() }
}
