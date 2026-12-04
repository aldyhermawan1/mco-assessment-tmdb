package com.hermaone.mcoassessmenttmdb.data.media

import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** TMDB's path segment for the media type. */
val MediaType.path: String
    get() = when (this) {
        MediaType.MOVIE -> "movie"
        MediaType.TV -> "tv"
    }

/** Today in TMDB's date format, `yyyy-MM-dd`. */
fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
