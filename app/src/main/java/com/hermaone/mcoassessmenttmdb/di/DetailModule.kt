package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.detail.DetailRepositoryImpl
import com.hermaone.mcoassessmenttmdb.domain.detail.DetailRepository
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetMediaDetailUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetMediaDetailUseCaseImpl
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetReviewsPreviewUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetReviewsPreviewUseCaseImpl
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetTrailerUseCase
import com.hermaone.mcoassessmenttmdb.domain.detail.usecase.GetTrailerUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.detail.DetailViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val detailModule = module {
    // Data
    singleOf(::DetailRepositoryImpl) { bind<DetailRepository>() }

    // Domain
    factoryOf(::GetMediaDetailUseCaseImpl) { bind<GetMediaDetailUseCase>() }
    factoryOf(::GetTrailerUseCaseImpl) { bind<GetTrailerUseCase>() }
    factoryOf(::GetReviewsPreviewUseCaseImpl) { bind<GetReviewsPreviewUseCase>() }

    // Presentation. The media type and id come from the destination, through parametersOf
    viewModelOf(::DetailViewModel)
}
