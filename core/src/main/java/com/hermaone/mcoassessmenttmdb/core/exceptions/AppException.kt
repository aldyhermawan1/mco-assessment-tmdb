package com.hermaone.mcoassessmenttmdb.core.exceptions

open class AppException(
    cause: Throwable? = null,
    message: String? = null,
) : Exception(message, cause)
