package com.hermaone.mcoassessmenttmdb.domain.search.model

data class SearchResult(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val releaseYear: String?,
    val rating: Double?,
    val overview: String?,
)
