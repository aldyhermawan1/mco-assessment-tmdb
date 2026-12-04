package com.hermaone.mcoassessmenttmdb.core.network.client

import okhttp3.Dispatcher
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

object OkHttpClientFactory {

    private const val DEFAULT_MAX_REQUEST = 10

    fun create(
        interceptors: List<Interceptor> = emptyList(),
        networkInterceptors: List<Interceptor> = emptyList(),
        readTimeOut: Long = 30,
        connectTimeOut: Long = 30,
        showDebugLog: Boolean,
        maxRequest: Int = DEFAULT_MAX_REQUEST,
    ): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(readTimeOut, TimeUnit.SECONDS)
        .connectTimeout(connectTimeOut, TimeUnit.SECONDS)
        .retryOnConnectionFailure(false)
        .apply {
            interceptors.forEach(::addInterceptor)
            networkInterceptors.forEach(::addNetworkInterceptor)
            if (showDebugLog) {
                addInterceptor(
                    HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
                )
            }
            dispatcher(
                Dispatcher().apply {
                    maxRequests = maxRequest
                    maxRequestsPerHost = maxRequest
                }
            )
        }.build()
}
