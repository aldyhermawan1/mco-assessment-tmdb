package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.list.MediaListRepositoryImpl
import com.hermaone.mcoassessmenttmdb.data.list.remote.MediaListApiClient
import com.hermaone.mcoassessmenttmdb.data.list.remote.MediaListRemoteDataSource
import com.hermaone.mcoassessmenttmdb.data.list.remote.MediaListRemoteDataSourceImpl
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetGenreNamesUseCase
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetGenreNamesUseCaseImpl
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCase
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.list.MediaListViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val mediaListModule = module {
    // Data
    single<MediaListApiClient> { get<Retrofit>().create(MediaListApiClient::class.java) }
    singleOf(::MediaListRemoteDataSourceImpl) { bind<MediaListRemoteDataSource>() }
    singleOf(::MediaListRepositoryImpl) { bind<MediaListRepository>() }

    // Domain. Genre names come from homeModule's repository and its cache
    factoryOf(::GetMediaListUseCaseImpl) { bind<GetMediaListUseCase>() }
    factoryOf(::GetGenreNamesUseCaseImpl) { bind<GetGenreNamesUseCase>() }

    // Presentation. The media type and source come from the destination, through parametersOf
    viewModelOf(::MediaListViewModel)
}
