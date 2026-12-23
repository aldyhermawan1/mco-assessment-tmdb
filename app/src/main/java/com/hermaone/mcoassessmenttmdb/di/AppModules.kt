package com.hermaone.mcoassessmenttmdb.di

import com.hermaone.mcoassessmenttmdb.core.di.coreModule
import com.hermaone.mcoassessmenttmdb.core.network.di.networkModule

/** Every Koin module the app starts with. Add one entry per feature. */
val appModules = listOf(
    coreModule,
    networkModule,
    mediaModule,
    favoriteModule,
    homeModule,
    searchModule,
    mediaListModule,
    detailModule,
    reviewsModule,
)
