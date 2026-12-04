package com.hermaone.mcoassessmenttmdb.domain.movie.model

data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseYear: String,
    val rating: Double,
    val genreIds: List<Int>,
)
