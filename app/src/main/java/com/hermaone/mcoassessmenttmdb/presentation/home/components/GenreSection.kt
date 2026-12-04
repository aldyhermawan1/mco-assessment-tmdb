package com.hermaone.mcoassessmenttmdb.presentation.home.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.presentation.common.GenreChip
import com.hermaone.mcoassessmenttmdb.presentation.common.GenreChipSkeleton
import com.hermaone.mcoassessmenttmdb.presentation.common.GenreChipSkeletonWidths
import com.hermaone.mcoassessmenttmdb.presentation.common.InlineMessage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.media.model.Genre
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

@Composable
fun GenreSection(
    genres: ScreenState<List<Genre>>,
    onClick: (Genre) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (genres is ScreenState.Success && genres.data.isEmpty()) return

    val error: @Composable () -> Unit = {
        InlineMessage(message = stringResource(R.string.home_genres_error), onRetry = onRetry)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.home_genres),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        genres.Render(
            onLoading = { GenreSkeleton() },
            onError = { _, _ -> error() },
            onOffline = { error() },
            onSuccess = { list ->
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(list, key = { it.id }) { genre ->
                        GenreChip(name = genre.name, onClick = { onClick(genre) })
                    }
                }
            },
        )
    }
}

@Composable
private fun GenreSkeleton() {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState(), enabled = false)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GenreChipSkeletonWidths.forEach { GenreChipSkeleton(it) }
    }
}

@PreviewLightDark
@Composable
private fun GenreSectionPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                listOf(
                    ScreenState.Success(listOf(Genre(1, "Action"), Genre(2, "Adventure"), Genre(3, "Comedy"))),
                    ScreenState.Loading,
                    ScreenState.Offline,
                ).forEach { genres ->
                    GenreSection(genres = genres, onClick = {}, onRetry = {})
                }
            }
        }
    }
}
