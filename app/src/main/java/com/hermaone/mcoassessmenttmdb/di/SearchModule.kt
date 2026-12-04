package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.search.SearchRepositoryImpl
import com.hermaone.mcoassessmenttmdb.domain.search.SearchRepository
import com.hermaone.mcoassessmenttmdb.domain.search.usecase.SearchMediaUseCase
import com.hermaone.mcoassessmenttmdb.domain.search.usecase.SearchMediaUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.search.SearchViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val searchModule = module {
    // Data
    singleOf(::SearchRepositoryImpl) { bind<SearchRepository>() }

    // Domain
    factoryOf(::SearchMediaUseCaseImpl) { bind<SearchMediaUseCase>() }

    // Presentation. The media type comes from the destination, through parametersOf
    viewModelOf(::SearchViewModel)
}
