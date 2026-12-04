package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbDarkBlue
import com.hermaone.mcoassessmenttmdb.ui.theme.TmdbLightGreen

/** The width of a card in a horizontal rail. In a grid, size it through the modifier instead. */
val MediaCardRailWidth = 112.dp

private const val POSTER_RATIO = 2f / 3f

/** A poster with the title and one line of [meta] under it. Its width comes from [modifier]. */
@Composable
fun MediaCard(
    title: String,
    posterUrl: String?,
    meta: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rank: Int? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(POSTER_RATIO)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            // Only when there is no poster; a transparent loading image would show it otherwise
            if (posterUrl == null) {
                Icon(
                    painter = painterResource(R.drawable.ic_movie),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(32.dp),
                )
            }
            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (rank != null) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TmdbLightGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(6.dp)
                        .defaultMinSize(minWidth = 22.dp)
                        .background(TmdbDarkBlue, CircleShape)
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            // Fixed line count keeps every card in a row the same height
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = meta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MediaCardSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        ShimmerBox(
            RoundedCornerShape(8.dp),
            Modifier
                .fillMaxWidth()
                .aspectRatio(POSTER_RATIO),
        )
        ShimmerBox(
            RoundedCornerShape(4.dp),
            Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(0.85f)
                .height(13.dp),
        )
        ShimmerBox(
            RoundedCornerShape(4.dp),
            Modifier
                .padding(top = 8.dp)
                .fillMaxWidth(0.55f)
                .height(11.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun MediaCardPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MediaCard(
                    title = "Movie title",
                    posterUrl = null,
                    meta = "★ 7.8 · 2026",
                    onClick = {},
                    rank = 1,
                    modifier = Modifier.width(MediaCardRailWidth),
                )
                MediaCardSkeleton(Modifier.width(MediaCardRailWidth))
            }
        }
    }
}
