package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.movie.MovieRepositoryImpl
import com.hermaone.mcoassessmenttmdb.data.movie.remote.MovieApiClient
import com.hermaone.mcoassessmenttmdb.data.movie.remote.MovieRemoteDataSource
import com.hermaone.mcoassessmenttmdb.data.movie.remote.MovieRemoteDataSourceImpl
import com.hermaone.mcoassessmenttmdb.domain.movie.MovieRepository
import com.hermaone.mcoassessmenttmdb.domain.movie.usecase.GetDiscoverMoviesUseCase
import com.hermaone.mcoassessmenttmdb.domain.movie.usecase.GetDiscoverMoviesUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.discover.DiscoverMovieViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit

val movieModule = module {
    // Data
    single<MovieApiClient> { get<Retrofit>().create(MovieApiClient::class.java) }
    singleOf(::MovieRemoteDataSourceImpl) { bind<MovieRemoteDataSource>() }
    singleOf(::MovieRepositoryImpl) { bind<MovieRepository>() }

    // Domain
    factoryOf(::GetDiscoverMoviesUseCaseImpl) { bind<GetDiscoverMoviesUseCase>() }

    // Presentation
    viewModelOf(::DiscoverMovieViewModel)
}
