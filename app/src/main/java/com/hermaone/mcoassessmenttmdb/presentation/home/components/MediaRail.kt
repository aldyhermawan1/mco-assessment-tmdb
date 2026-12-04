package com.hermaone.mcoassessmenttmdb.presentation.home.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCard
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCardRailWidth
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCardSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.mediaMeta
import com.hermaone.mcoassessmenttmdb.presentation.common.titleRes
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.media.model.HomeSection
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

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
    val title = stringResource(section.titleRes(mediaType))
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
                                title = item.title,
                                posterUrl = item.posterUrl,
                                rank = index + 1,
                                meta = mediaMeta(
                                    mediaType = mediaType,
                                    releaseDate = item.releaseDate,
                                    rating = item.rating,
                                    upcoming = section == HomeSection.UPCOMING,
                                ),
                                onClick = { onItemClick(item) },
                                modifier = Modifier.width(MediaCardRailWidth),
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
        repeat(4) { MediaCardSkeleton(Modifier.width(MediaCardRailWidth)) }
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
