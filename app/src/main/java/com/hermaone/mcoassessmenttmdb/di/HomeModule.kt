package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.home.HomeRepositoryImpl
import com.hermaone.mcoassessmenttmdb.data.home.local.GenreCache
import com.hermaone.mcoassessmenttmdb.data.home.remote.HomeApiClient
import com.hermaone.mcoassessmenttmdb.data.home.remote.HomeRemoteDataSource
import com.hermaone.mcoassessmenttmdb.data.home.remote.HomeRemoteDataSourceImpl
import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetGenresUseCase
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetGenresUseCaseImpl
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCase
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.home.HomeViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val homeModule = module {
    // Data
    single<HomeApiClient> { get<Retrofit>().create(HomeApiClient::class.java) }
    singleOf(::GenreCache)
    singleOf(::HomeRemoteDataSourceImpl) { bind<HomeRemoteDataSource>() }
    singleOf(::HomeRepositoryImpl) { bind<HomeRepository>() }

    // Domain
    factoryOf(::GetGenresUseCaseImpl) { bind<GetGenresUseCase>() }
    factoryOf(::GetHomeSectionUseCaseImpl) { bind<GetHomeSectionUseCase>() }

    // Presentation
    viewModelOf(::HomeViewModel)
}
