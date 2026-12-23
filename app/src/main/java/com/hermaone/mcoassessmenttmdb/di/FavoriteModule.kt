package com.hermaone.mcoassessmenttmdb.di

import androidx.room.Room
import com.hermaone.mcoassessmenttmdb.data.favorite.FavoriteRepositoryImpl
import com.hermaone.mcoassessmenttmdb.data.favorite.local.AppDatabase
import com.hermaone.mcoassessmenttmdb.domain.favorite.FavoriteRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val favoriteModule = module {
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "tmdb.db").build() }
    single { get<AppDatabase>().favoriteDao() }
    singleOf(::FavoriteRepositoryImpl) { bind<FavoriteRepository>() }
}
