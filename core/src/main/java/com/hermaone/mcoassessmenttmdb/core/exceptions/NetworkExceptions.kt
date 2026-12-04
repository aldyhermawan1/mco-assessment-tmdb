package com.hermaone.mcoassessmenttmdb.core.exceptions

open class NetworkException(
    cause: Throwable? = null,
    message: String? = null,
) : AppException(
    message = message ?: "Network operation failed",
    cause = cause,
)

/** The server answered with a non-2xx status. [code] is API's own `status_code`, when sent. */
class ApiException(
    cause: Throwable? = null,
    val httpStatusCode: Int,
    val code: Int? = null,
    message: String? = null,
) : NetworkException(
    message = message ?: "An API error occurred",
    cause = cause,
)

class HostResolutionException(
    cause: Throwable?,
    message: String? = null,
) : NetworkException(
    message = message ?: "Unable to resolve host",
    cause = cause,
)

class TimeoutException(
    cause: Throwable?,
    message: String? = null,
) : NetworkException(
    message = message ?: "Network operation timed out",
    cause = cause,
)

/** The device has no working internet connection. */
class ConnectionLostException(
    cause: Throwable?,
    message: String? = null,
) : NetworkException(
    message = message ?: "No internet connection",
    cause = cause,
)

/** The TLS handshake failed, e.g. an expired or untrusted server certificate. */
class SecureConnectionException(
    cause: Throwable?,
    message: String? = null,
) : NetworkException(
    message = message ?: "Secure connection failed",
    cause = cause,
)

/** The server answered a success with something other than JSON, e.g. a captive portal page. */
class NonJsonResponseException(
    cause: Throwable? = null,
    val httpStatusCode: Int,
    message: String? = null,
) : NetworkException(
    message = message ?: "Unexpected non-JSON response",
    cause = cause,
)

/** The response body could not be parsed into the expected model. */
class MalformedResponseException(
    cause: Throwable?,
    message: String? = null,
) : NetworkException(
    message = message ?: "Unable to read the server response",
    cause = cause,
)
