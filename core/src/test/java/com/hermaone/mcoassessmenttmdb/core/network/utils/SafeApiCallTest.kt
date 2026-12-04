package com.hermaone.mcoassessmenttmdb.core.network.utils

import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import com.hermaone.mcoassessmenttmdb.core.exceptions.TimeoutException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class SafeApiCallTest {

    @Test
    fun `returns the body on a successful response`() = runTest {
        val result = safeApiCall { Response.success("movies") }

        assertEquals("movies", result)
    }

    @Test
    fun `maps a TMDB error body to ApiException`() = runTest {
        val errorBody = """{"status_code":7,"status_message":"Invalid API key","success":false}"""
            .toResponseBody("application/json".toMediaType())

        val error = expectThrows<ApiException> { safeApiCall { Response.error<String>(401, errorBody) } }

        assertEquals(401, error.httpStatusCode)
        assertEquals(7, error.code)
        assertEquals("Invalid API key", error.message)
    }

    @Test
    fun `maps an unknown host to HostResolutionException`() = runTest {
        expectThrows<HostResolutionException> {
            safeApiCall<String> { throw UnknownHostException("api.themoviedb.org") }
        }
    }

    @Test
    fun `maps a socket timeout to TimeoutException`() = runTest {
        expectThrows<TimeoutException> {
            safeApiCall<String> { throw SocketTimeoutException("timeout") }
        }
    }

    private suspend inline fun <reified E : Throwable> expectThrows(block: suspend () -> Any?): E {
        val error = runCatching { block() }.exceptionOrNull()
        assertTrue("Expected ${E::class.simpleName} but got $error", error is E)
        return error as E
    }
}
