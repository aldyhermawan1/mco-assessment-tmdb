package com.hermaone.mcoassessmenttmdb.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The envelope every paged TMDB endpoint answers with (discover, reviews, search, ...). */
@Serializable
data class PagedResponse<T>(
    @SerialName("page")
    val page: Int = 0,
    @SerialName("results")
    val results: List<T> = emptyList(),
    @SerialName("total_pages")
    val totalPages: Int = 0,
    @SerialName("total_results")
    val totalResults: Int = 0,
) {
    val isLastPage: Boolean
        get() = page >= totalPages
}
