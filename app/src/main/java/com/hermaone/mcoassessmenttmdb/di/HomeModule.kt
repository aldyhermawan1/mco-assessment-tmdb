package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.home.HomeRepositoryImpl
import com.hermaone.mcoassessmenttmdb.domain.home.HomeRepository
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCase
import com.hermaone.mcoassessmenttmdb.domain.home.usecase.GetHomeSectionUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.home.HomeViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeModule = module {
    // Data
    singleOf(::HomeRepositoryImpl) { bind<HomeRepository>() }

    // Domain
    factoryOf(::GetHomeSectionUseCaseImpl) { bind<GetHomeSectionUseCase>() }

    // Presentation
    viewModelOf(::HomeViewModel)
}
