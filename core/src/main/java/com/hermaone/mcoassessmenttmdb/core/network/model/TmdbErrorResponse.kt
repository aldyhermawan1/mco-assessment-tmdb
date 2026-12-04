package com.hermaone.mcoassessmenttmdb.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** TMDB's error body, e.g. `{"status_code":7,"status_message":"Invalid API key","success":false}`. */
@Serializable
data class TmdbErrorResponse(
    @SerialName("status_code")
    val statusCode: Int? = null,
    @SerialName("status_message")
    val statusMessage: String? = null,
    @SerialName("success")
    val success: Boolean? = null,
)
