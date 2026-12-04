package com.hermaone.mcoassessmenttmdb.core.di

import com.hermaone.mcoassessmenttmdb.core.utils.AppJson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.qualifier.named
import org.koin.dsl.module

enum class AppDispatcher { IO, DEFAULT, MAIN }

/** Qualifier for an app-wide [CoroutineScope] that outlives any screen. */
val ApplicationScope = named("ApplicationScope")

val coreModule = module {
    single<CoroutineDispatcher>(named(AppDispatcher.IO)) { Dispatchers.IO }
    single<CoroutineDispatcher>(named(AppDispatcher.DEFAULT)) { Dispatchers.Default }
    single<CoroutineDispatcher>(named(AppDispatcher.MAIN)) { Dispatchers.Main }

    single<CoroutineScope>(ApplicationScope) {
        CoroutineScope(SupervisorJob() + get<CoroutineDispatcher>(named(AppDispatcher.DEFAULT)))
    }

    single<Json> { AppJson }
}
