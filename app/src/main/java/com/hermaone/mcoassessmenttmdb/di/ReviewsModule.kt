package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.data.reviews.ReviewsRepositoryImpl
import com.hermaone.mcoassessmenttmdb.domain.reviews.ReviewsRepository
import com.hermaone.mcoassessmenttmdb.domain.reviews.usecase.GetReviewsUseCase
import com.hermaone.mcoassessmenttmdb.domain.reviews.usecase.GetReviewsUseCaseImpl
import com.hermaone.mcoassessmenttmdb.presentation.reviews.ReviewsViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val reviewsModule = module {
    // Data
    singleOf(::ReviewsRepositoryImpl) { bind<ReviewsRepository>() }

    // Domain
    factoryOf(::GetReviewsUseCaseImpl) { bind<GetReviewsUseCase>() }

    // Presentation. The media type, id and title come from the destination, through parametersOf
    viewModelOf(::ReviewsViewModel)
}
