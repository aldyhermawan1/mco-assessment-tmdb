package com.hermaone.mcoassessmenttmdb.presentation.home.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.presentation.common.InlineMessage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.home.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.home.model.MediaType
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One titled, horizontally scrolling Home section in any of its states. */
@Composable
fun MediaRail(
    mediaType: MediaType,
    section: HomeSection,
    items: ScreenState<List<MediaItem>>,
    onItemClick: (MediaItem) -> Unit,
    onSeeAll: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(
        when (section) {
            HomeSection.TRENDING -> R.string.home_trending
            HomeSection.TOP_RATED -> R.string.home_top_rated
            HomeSection.UPCOMING ->
                if (mediaType == MediaType.MOVIE) R.string.home_upcoming else R.string.home_premiering_soon
        },
    )
    val error: @Composable () -> Unit = {
        InlineMessage(message = stringResource(R.string.home_section_error, title), onRetry = onRetry)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (items is ScreenState.Success && items.data.isNotEmpty()) {
                TextButton(onClick = onSeeAll) { Text(stringResource(R.string.home_see_all)) }
            }
        }
        items.Render(
            onLoading = { RailSkeleton() },
            onError = { _, _ -> error() },
            onOffline = { error() },
            onSuccess = { list ->
                if (list.isEmpty()) {
                    InlineMessage(message = stringResource(R.string.home_section_empty))
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(list, key = { _, item -> item.id }) { index, item ->
                            MediaCard(
                                item = item,
                                rank = index + 1,
                                meta = mediaMeta(mediaType, section, item),
                                onClick = { onItemClick(item) },
                            )
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun RailSkeleton() {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(4) { MediaCardSkeleton() }
    }
}

@PreviewLightDark
@Composable
private fun MediaRailPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            val items = List(4) { MediaItem(it, "Movie title", null, "2026-01-12", 7.8) }
            Column {
                listOf(
                    ScreenState.Success(items),
                    ScreenState.Loading,
                    ScreenState.Offline,
                    ScreenState.Success(emptyList()),
                ).forEach { state ->
                    MediaRail(
                        mediaType = MediaType.MOVIE,
                        section = HomeSection.TRENDING,
                        items = state,
                        onItemClick = {},
                        onSeeAll = {},
                        onRetry = {},
                    )
                }
            }
        }
    }
}

/** The line under a card title: the date for upcoming titles, otherwise rating and year. */
@Composable
fun mediaMeta(mediaType: MediaType, section: HomeSection, item: MediaItem): String {
    val date = item.releaseDate?.let(::parseDate)
    val tba = stringResource(R.string.home_date_tba)

    if (section == HomeSection.UPCOMING) {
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

    val rating = item.rating
        ?.let { "★ " + String.format(Locale.US, "%.1f", it) }
        ?: stringResource(R.string.home_not_rated)
    val year = date?.let { SimpleDateFormat("yyyy", Locale.US).format(it) } ?: tba
    return "$rating · $year"
}

private fun parseDate(value: String): Date? = try {
    SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)
} catch (_: ParseException) {
    null
}
