package com.hermaone.mcoassessmenttmdb.core.network.interceptor

import com.hermaone.mcoassessmenttmdb.core.network.utils.HeaderKeys
import okhttp3.Interceptor
import okhttp3.Response

/** Signs every API request with the v4 API Read Access Token. */
class AuthInterceptor(
    private val accessToken: String,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header(HeaderKeys.AUTHORIZATION, "Bearer $accessToken")
            .header(HeaderKeys.ACCEPT, "application/json")
            .build()
        return chain.proceed(request)
    }
}
