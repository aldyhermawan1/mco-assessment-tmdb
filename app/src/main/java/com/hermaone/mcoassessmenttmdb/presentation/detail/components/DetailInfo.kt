package com.hermaone.mcoassessmenttmdb.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.MediaDetail
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.GenreChip
import com.hermaone.mcoassessmenttmdb.presentation.common.GenreChipSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.ShimmerBox
import com.hermaone.mcoassessmenttmdb.presentation.common.formatDate
import com.hermaone.mcoassessmenttmdb.presentation.common.ratingLabel
import com.hermaone.mcoassessmenttmdb.presentation.common.yearOf
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbDarkBlue
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbLightGreen
import java.text.NumberFormat
import java.util.Locale

private const val OVERVIEW_COLLAPSED_LINES = 5
private val LineShape = RoundedCornerShape(4.dp)

/*
 * The parts of the Detail screen filled by the detail call. Each has its own skeleton, shown
 * until that call answers; its failure is a full-screen error, so only loading and success show here.
 */

/** Poster, title, tagline, year · runtime · status and the rating. */
@Composable
fun DetailHeader(mediaType: MediaType, detail: ScreenState<MediaDetail>, modifier: Modifier = Modifier) {
    detail.Render(
        onLoading = { DetailHeaderSkeleton(modifier) },
        onSuccess = { DetailHeaderContent(mediaType, it, modifier) },
    )
}

@Composable
private fun DetailHeaderContent(mediaType: MediaType, detail: MediaDetail, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 96.dp, height = 144.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (detail.posterUrl == null) {
                Icon(
                    painter = painterResource(R.drawable.ic_movie),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AsyncImage(
                model = detail.posterUrl,
                contentDescription = stringResource(R.string.detail_poster, detail.title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = detail.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            detail.tagline?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = headerMeta(mediaType, detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            RatingLine(detail, Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun RatingLine(detail: MediaDetail, modifier: Modifier = Modifier) {
    if (detail.rating == null) {
        Text(
            text = stringResource(R.string.detail_not_rated),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier,
        )
        return
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // TMDB's dark blue badge, lifted off the background where that background is the same dark blue
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else TmdbDarkBlue,
            contentColor = TmdbLightGreen,
        ) {
            Text(
                text = ratingLabel(detail.rating),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Text(
            text = stringResource(R.string.detail_rating_votes, NumberFormat.getIntegerInstance(Locale.US).format(detail.voteCount)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** `2026 · 2h 26m · Released` for a movie, `2024 · 3 seasons · Returning Series` for a show. */
@Composable
private fun headerMeta(mediaType: MediaType, detail: MediaDetail): String {
    val length = when (mediaType) {
        MediaType.MOVIE -> detail.runtimeMinutes?.let { runtimeLabel(it) }
        MediaType.TV -> detail.seasons?.let { pluralStringResource(R.plurals.detail_seasons, it, it) }
    }
    return listOfNotNull(
        yearOf(detail.releaseDate) ?: stringResource(R.string.media_date_tba),
        length,
        detail.status,
    ).joinToString(" · ")
}

@Composable
private fun runtimeLabel(minutes: Int): String =
    if (minutes < 60) {
        stringResource(R.string.detail_runtime_minutes, minutes)
    } else {
        stringResource(R.string.detail_runtime_hours, minutes / 60, minutes % 60)
    }

@Composable
private fun DetailHeaderSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ShimmerBox(RoundedCornerShape(8.dp), Modifier.size(width = 96.dp, height = 144.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ShimmerBox(RoundedCornerShape(6.dp), Modifier.fillMaxWidth(0.9f).height(22.dp))
            ShimmerBox(RoundedCornerShape(6.dp), Modifier.fillMaxWidth(0.6f).height(22.dp))
            ShimmerBox(LineShape, Modifier.fillMaxWidth(0.75f).height(14.dp))
            ShimmerBox(LineShape, Modifier.fillMaxWidth(0.55f).height(12.dp))
            ShimmerBox(RoundedCornerShape(6.dp), Modifier.width(120.dp).height(28.dp))
        }
    }
}

/** The genres of the title; each opens the list of that genre. Hidden when TMDB lists none. */
@Composable
fun DetailGenres(detail: ScreenState<MediaDetail>, onClick: (Genre) -> Unit, modifier: Modifier = Modifier) {
    val rowModifier = modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
    detail.Render(
        onLoading = {
            Row(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(72.dp, 120.dp, 92.dp).forEach { GenreChipSkeleton(it) }
            }
        },
        onSuccess = { data ->
            if (data.genres.isNotEmpty()) {
                FlowRow(modifier = rowModifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.genres.forEach { genre -> GenreChip(name = genre.name, onClick = { onClick(genre) }) }
                }
            }
        },
    )
}

/** The overview in full, collapsed to a few lines with a More toggle when it runs long. */
@Composable
fun DetailOverview(detail: ScreenState<MediaDetail>, modifier: Modifier = Modifier) {
    val sectionModifier = modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
    detail.Render(
        onLoading = { OverviewSkeleton(sectionModifier) },
        onSuccess = { data ->
            Column(modifier = sectionModifier) {
                SectionTitle(stringResource(R.string.detail_overview), Modifier.padding(bottom = 8.dp))
                val overview = data.overview
                if (overview == null) {
                    Text(
                        text = stringResource(R.string.detail_overview_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    ExpandableText(overview)
                }
            }
        },
    )
}

@Composable
private fun ExpandableText(text: String) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var overflows by rememberSaveable { mutableStateOf(false) }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = if (expanded) Int.MAX_VALUE else OVERVIEW_COLLAPSED_LINES,
        onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
    )
    if (overflows) {
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(if (expanded) R.string.detail_less else R.string.detail_more))
        }
    }
}

@Composable
private fun OverviewSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ShimmerBox(RoundedCornerShape(6.dp), Modifier.width(88.dp).height(18.dp))
        listOf(1f, 0.96f, 0.98f, 0.9f, 0.6f).forEach { width ->
            ShimmerBox(LineShape, Modifier.fillMaxWidth(width).height(13.dp))
        }
    }
}

/** Release date, runtime, language, status and the figures that only movies or only shows have. */
@Composable
fun DetailFacts(mediaType: MediaType, detail: ScreenState<MediaDetail>, modifier: Modifier = Modifier) {
    val cardModifier = modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        .padding(horizontal = 16.dp, vertical = 4.dp)
    detail.Render(
        onLoading = {
            Column(modifier = cardModifier) {
                listOf(90.dp, 70.dp, 64.dp, 110.dp, 120.dp, 96.dp).forEachIndexed { index, width ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ShimmerBox(LineShape, Modifier.width(96.dp).height(13.dp))
                        ShimmerBox(LineShape, Modifier.width(width).height(13.dp))
                    }
                }
            }
        },
        onSuccess = { data ->
            val facts = facts(mediaType, data)
            if (facts.isNotEmpty()) {
                Column(modifier = cardModifier) {
                    facts.forEachIndexed { index, (label, value) ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        FactRow(label, value)
                    }
                }
            }
        },
    )
}

@Composable
private fun FactRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Label to value, leaving out what TMDB does not know. */
@Composable
private fun facts(mediaType: MediaType, detail: MediaDetail): List<Pair<String, String>> {
    val money = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
    val count = NumberFormat.getIntegerInstance(Locale.US)
    val language = detail.originalLanguage?.let { code ->
        Locale.forLanguageTag(code).getDisplayLanguage(Locale.US).ifBlank { code }
    }
    val runtime = detail.runtimeMinutes?.let { stringResource(R.string.detail_runtime_minutes, it) }
    val common = listOf(
        stringResource(if (mediaType == MediaType.MOVIE) R.string.detail_release_date else R.string.detail_first_air_date) to
            formatDate(detail.releaseDate),
        stringResource(if (mediaType == MediaType.MOVIE) R.string.detail_runtime else R.string.detail_episode_runtime) to
            runtime,
        stringResource(R.string.detail_original_language) to language,
        stringResource(R.string.detail_status) to detail.status,
    )
    val specific = when (mediaType) {
        MediaType.MOVIE -> listOf(
            stringResource(R.string.detail_budget) to detail.budget?.let(money::format),
            stringResource(R.string.detail_revenue) to detail.revenue?.let(money::format),
        )

        MediaType.TV -> listOf(
            stringResource(R.string.detail_seasons_label) to detail.seasons?.let(count::format),
            stringResource(R.string.detail_episodes_label) to detail.episodes?.let(count::format),
            stringResource(R.string.detail_networks) to detail.networks.takeIf { it.isNotEmpty() }?.joinToString(", "),
        )
    }
    return (common + specific).mapNotNull { (label, value) -> value?.let { label to it } }
}

@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.semantics { heading() },
    )
}

@PreviewLightDark
@Composable
private fun DetailInfoPreview() {
    val detail = ScreenState.Success(
        MediaDetail(
            id = 1,
            title = "Movie title",
            tagline = "Tagline goes here",
            overview = "The movie's overview text from TMDB, shown in full.",
            posterUrl = null,
            backdropUrl = null,
            releaseDate = "2026-03-12",
            runtimeMinutes = 146,
            status = "Released",
            rating = 7.8,
            voteCount = 12345,
            genres = listOf(Genre(28, "Action"), Genre(878, "Science Fiction"), Genre(12, "Adventure")),
            originalLanguage = "en",
            budget = 190_000_000,
            revenue = 711_844_358,
        ),
    )
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                DetailHeader(MediaType.MOVIE, detail)
                DetailGenres(detail, onClick = {})
                DetailOverview(detail)
                DetailFacts(MediaType.MOVIE, detail)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DetailInfoLoadingPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                DetailHeader(MediaType.MOVIE, ScreenState.Loading)
                DetailGenres(ScreenState.Loading, onClick = {})
                DetailOverview(ScreenState.Loading)
                DetailFacts(MediaType.MOVIE, ScreenState.Loading)
            }
        }
    }
}
