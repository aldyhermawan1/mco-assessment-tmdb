package com.hermaone.mcoassessmenttmdb.core.network.di

import com.chuckerteam.chucker.api.ChuckerCollector
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.hermaone.mcoassessmenttmdb.core.BuildConfig
import com.hermaone.mcoassessmenttmdb.core.network.client.OkHttpClientFactory
import com.hermaone.mcoassessmenttmdb.core.network.helper.ConnectivityChecker
import com.hermaone.mcoassessmenttmdb.core.network.helper.ConnectivityCheckerImpl
import com.hermaone.mcoassessmenttmdb.core.network.interceptor.AuthInterceptor
import com.hermaone.mcoassessmenttmdb.core.network.interceptor.ConnectivityInterceptor
import com.hermaone.mcoassessmenttmdb.core.network.interceptor.NonJsonResponseInterceptor
import com.hermaone.mcoassessmenttmdb.core.network.utils.TokenDecoder
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val CHUCKER_MAX_CONTENT_LENGTH = 250_000L

val networkModule = module {
    single<ConnectivityChecker> { ConnectivityCheckerImpl(androidContext()) }

    single { ConnectivityInterceptor(get()) }
    single { NonJsonResponseInterceptor() }
    single { AuthInterceptor(TokenDecoder.decode(BuildConfig.TMDB_TOKEN_DATA, BuildConfig.TMDB_TOKEN_KEY)) }
    single {
        ChuckerInterceptor.Builder(androidContext())
            .collector(ChuckerCollector(androidContext()))
            .maxContentLength(CHUCKER_MAX_CONTENT_LENGTH)
            .redactHeaders("Authorization")
            .alwaysReadResponseBody(false)
            .build()
    }

    single<OkHttpClient> {
        OkHttpClientFactory.create(
            // Order matters: ConnectivityInterceptor must stay the outermost one
            interceptors = listOf(
                get<ConnectivityInterceptor>(),
                get<NonJsonResponseInterceptor>(),
                get<AuthInterceptor>(),
                get<ChuckerInterceptor>(),
            ),
            showDebugLog = BuildConfig.DEBUG,
        )
    }

    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .client(get())
            .build()
    }
}
