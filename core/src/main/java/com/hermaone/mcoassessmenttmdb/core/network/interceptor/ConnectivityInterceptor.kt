package com.hermaone.mcoassessmenttmdb.core.network.interceptor

import com.hermaone.mcoassessmenttmdb.core.network.helper.ConnectivityChecker
import okhttp3.Call
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException

/** Must stay an [IOException]: OkHttp crashes on anything else thrown from an interceptor. */
internal class NoConnectivityIOException(cause: IOException) : IOException(cause.message, cause)

/**
 * Must stay the outermost interceptor.
 *
 * A GET is silently repeated a few times, because the connection often drops only briefly, e.g.
 * when the app leaves the foreground. If it still fails without internet, the failure becomes a
 * [NoConnectivityIOException], which `safeApiCall` turns into a `ConnectionLostException` so the
 * screen can show an offline state. Other methods are never repeated, as they may already have
 * reached the server.
 */
class ConnectivityInterceptor internal constructor(
    private val connectivityChecker: ConnectivityChecker,
    private val retryDelaysMillis: List<Long>,
) : Interceptor {

    constructor(connectivityChecker: ConnectivityChecker) :
        this(connectivityChecker, RETRY_DELAYS_MILLIS)

    override fun intercept(chain: Interceptor.Chain): Response {
        val isRetryable = chain.request().method == METHOD_GET
        var retries = 0
        while (true) {
            try {
                return chain.proceed(chain.request())
            } catch (e: IOException) {
                // A canceled call is the caller leaving
                if (chain.call().isCanceled()) throw e

                if (isRetryable && retries < retryDelaysMillis.size && e.isWorthRetrying()) {
                    pause(chain.call(), retryDelaysMillis[retries++])
                    if (chain.call().isCanceled()) throw e
                    continue
                }
                // With internet it is a server/DNS failure, let the caller see it as is
                if (connectivityChecker.hasInternet()) throw e
                throw NoConnectivityIOException(e)
            }
        }
    }

    // Each attempt already took the full timeout, and a non-JSON page cannot heal by repeating
    private fun IOException.isWorthRetrying(): Boolean =
        this !is SocketTimeoutException && this !is NonJsonResponseIOException

    private fun pause(call: Call, millis: Long) {
        var waited = 0L
        while (waited < millis && !call.isCanceled()) {
            Thread.sleep(POLL_MILLIS)
            waited += POLL_MILLIS
        }
    }

    private companion object {
        const val METHOD_GET = "GET"
        const val POLL_MILLIS = 100L
        val RETRY_DELAYS_MILLIS = listOf(1_000L, 2_000L)
    }
}
