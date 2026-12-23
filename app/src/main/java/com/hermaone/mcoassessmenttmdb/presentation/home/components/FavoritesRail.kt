package com.hermaone.mcoassessmenttmdb.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaItem
import com.hermaone.mcoassessmenttmdb.domain.media.model.MediaType
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCard
import com.hermaone.mcoassessmenttmdb.presentation.common.MediaCardRailWidth
import com.hermaone.mcoassessmenttmdb.presentation.common.mediaMeta

/** The user's saved titles of one media type. Hidden by the caller while there are none. */
@Composable
fun FavoritesRail(
    mediaType: MediaType,
    items: List<MediaItem>,
    onItemClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = 24.dp)) {
        Text(
            text = stringResource(R.string.home_favorites),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.id }) { item ->
                MediaCard(
                    title = item.title,
                    posterUrl = item.posterUrl,
                    meta = mediaMeta(mediaType, item.releaseDate, item.rating),
                    onClick = { onItemClick(item) },
                    modifier = Modifier.width(MediaCardRailWidth),
                )
            }
        }
    }
}
