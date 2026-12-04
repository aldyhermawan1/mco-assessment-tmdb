package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.list.MediaListRepositoryImpl
import com.hermaone.mcoassessmenttmdb.domain.list.MediaListRepository
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCase
import com.hermaone.mcoassessmenttmdb.domain.list.usecase.GetMediaListUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.list.MediaListViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val mediaListModule = module {
    // Data
    singleOf(::MediaListRepositoryImpl) { bind<MediaListRepository>() }

    // Domain
    factoryOf(::GetMediaListUseCaseImpl) { bind<GetMediaListUseCase>() }

    // Presentation. The media type and source come from the destination, through parametersOf
    viewModelOf(::MediaListViewModel)
}
