package com.hermaone.mcoassessmenttmdb.core.network.utils

import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import com.hermaone.mcoassessmenttmdb.core.exceptions.MalformedResponseException
import com.hermaone.mcoassessmenttmdb.core.exceptions.NetworkException
import com.hermaone.mcoassessmenttmdb.core.exceptions.NonJsonResponseException
import com.hermaone.mcoassessmenttmdb.core.exceptions.SecureConnectionException
import com.hermaone.mcoassessmenttmdb.core.exceptions.TimeoutException
import com.hermaone.mcoassessmenttmdb.core.utils.AppJson
import com.hermaone.mcoassessmenttmdb.core.network.interceptor.NoConnectivityIOException
import com.hermaone.mcoassessmenttmdb.core.network.interceptor.NonJsonResponseIOException
import com.hermaone.mcoassessmenttmdb.core.network.model.TmdbErrorResponse
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a Retrofit call and returns its body, or throws one of the typed exceptions in
 * `core.exceptions`, so the layers above never see Retrofit, OkHttp or IO types.
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<T>): T {
    return try {
        val response = block()
        if (!response.isSuccessful) {
            val parsedError = response.errorBody()?.string()?.let {
                runCatching { AppJson.decodeFromString<TmdbErrorResponse>(it) }.getOrNull()
            }
            throw ApiException(
                httpStatusCode = response.code(),
                code = parsedError?.statusCode,
                message = parsedError?.statusMessage ?: response.message(),
            )
        }
        response.body() ?: throw ApiException(
            httpStatusCode = response.code(),
            message = "Response body is null",
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        throw e
    } catch (e: IOException) {
        throw e.toNetworkException()
    } catch (e: SerializationException) {
        throw MalformedResponseException(e, e.message)
    }
}

// Subclasses go before their parents
private fun IOException.toNetworkException(): NetworkException = when (this) {
    is NoConnectivityIOException -> ConnectionLostException(this)
    is NonJsonResponseIOException -> NonJsonResponseException(this, httpStatusCode)
    is UnknownHostException -> HostResolutionException(this, message)
    is SocketTimeoutException -> TimeoutException(this, message)
    is SSLException -> SecureConnectionException(this, message)
    else -> NetworkException(this, message)
}
