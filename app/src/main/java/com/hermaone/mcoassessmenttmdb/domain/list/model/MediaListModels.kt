package com.hermaone.mcoassessmenttmdb.domain.list.model

import com.hermaone.mcoassessmenttmdb.domain.home.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection

/** What a full list shows: every page of a Home section, or the titles of one genre. */
sealed interface MediaListSource {
    data class Section(val section: HomeSection) : MediaListSource
    data class ByGenre(val genre: Genre) : MediaListSource
}

data class MediaListItem(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val rating: Double?,
    val overview: String?,
    val genreIds: List<Int>,
)
