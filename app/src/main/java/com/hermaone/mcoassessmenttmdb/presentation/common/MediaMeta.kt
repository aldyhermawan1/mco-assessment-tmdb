package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** "Movies" or "TV shows". */
@StringRes
fun MediaType.labelRes(): Int = when (this) {
    MediaType.MOVIE -> R.string.media_type_movies
    MediaType.TV -> R.string.media_type_tv
}

/** The search hint for the media type. */
@StringRes
fun MediaType.searchHintRes(): Int = when (this) {
    MediaType.MOVIE -> R.string.media_search_movies
    MediaType.TV -> R.string.media_search_tv
}

/** The title of a Home section, as on its rail and its full list. */
@StringRes
fun HomeSection.titleRes(mediaType: MediaType): Int = when (this) {
    HomeSection.TRENDING -> R.string.home_trending
    HomeSection.TOP_RATED -> R.string.home_top_rated
    HomeSection.UPCOMING ->
        if (mediaType == MediaType.MOVIE) R.string.home_upcoming else R.string.home_premiering_soon
}

/**
 * The line under a title: the release date for an [upcoming] title, otherwise rating and year.
 * [releaseDate] is TMDB's `yyyy-MM-dd`.
 */
@Composable
fun mediaMeta(mediaType: MediaType, releaseDate: String?, rating: Double?, upcoming: Boolean = false): String {
    val date = releaseDate?.let(::parseDate)
    val tba = stringResource(R.string.media_date_tba)

    if (upcoming) {
        if (date == null) return tba
        // TMDB's upcoming movies can include ones released in the last few days
        val released = date.before(Date())
        val label = when {
            mediaType == MediaType.MOVIE && released -> R.string.home_released
            mediaType == MediaType.MOVIE -> R.string.home_releases
            released -> R.string.home_premiered
            else -> R.string.home_premieres
        }
        return stringResource(label, SimpleDateFormat("d MMM", Locale.US).format(date))
    }

    val year = date?.let { SimpleDateFormat("yyyy", Locale.US).format(it) } ?: tba
    return "${ratingLabel(rating)} · $year"
}

/** `★ 7.8`, or the not-rated label when nobody voted. */
@Composable
fun ratingLabel(rating: Double?): String =
    rating?.let { "★ " + String.format(Locale.US, "%.1f", it) } ?: stringResource(R.string.media_not_rated)

/** TMDB's `yyyy-MM-dd` as `12 Mar 2026`, or null when it cannot be read. */
fun formatDate(value: String?): String? =
    value?.let(::parseDate)?.let { SimpleDateFormat("d MMM yyyy", Locale.US).format(it) }

/** The year of TMDB's `yyyy-MM-dd`, or null when it cannot be read. */
fun yearOf(value: String?): String? =
    value?.let(::parseDate)?.let { SimpleDateFormat("yyyy", Locale.US).format(it) }

private fun parseDate(value: String): Date? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)
} catch (_: ParseException) {
    null
}
