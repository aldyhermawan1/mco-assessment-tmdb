package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

private val PosterWidth = 56.dp
private val PosterHeight = 84.dp

/** Title widths of the [MediaRowSkeleton]s that stand in for a first page, so the rows do not look cloned. */
val MediaRowSkeletonWidths = listOf(0.72f, 0.58f, 0.8f, 0.64f, 0.76f, 0.52f, 0.68f)

/** A small poster beside the title, one [meta] line and the [overview]. */
@Composable
fun MediaRow(
    title: String,
    posterUrl: String?,
    meta: String,
    overview: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    overviewMaxLines: Int = 2,
) {
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = PosterWidth, height = PosterHeight)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                if (posterUrl == null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_movie),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AsyncImage(
                    model = posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                overview?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = overviewMaxLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun MediaRowSkeleton(titleFraction: Float, modifier: Modifier = Modifier) {
    val line = RoundedCornerShape(4.dp)
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShimmerBox(RoundedCornerShape(6.dp), Modifier.size(width = PosterWidth, height = PosterHeight))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ShimmerBox(line, Modifier.fillMaxWidth(titleFraction).height(15.dp))
                ShimmerBox(line, Modifier.fillMaxWidth(0.38f).height(12.dp))
                ShimmerBox(line, Modifier.fillMaxWidth(0.92f).height(12.dp))
                ShimmerBox(line, Modifier.fillMaxWidth(0.7f).height(12.dp))
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@PreviewLightDark
@Composable
private fun MediaRowPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                MediaRow(
                    title = "Dune",
                    posterUrl = null,
                    meta = "2021 · ★ 7.8",
                    overview = "Paul Atreides arrives on Arrakis.",
                    onClick = {},
                )
                MediaRow(
                    title = "Untitled",
                    posterUrl = null,
                    meta = "Release date TBA · N/A",
                    overview = null,
                    onClick = {},
                )
                MediaRowSkeleton(titleFraction = 0.72f)
            }
        }
    }
}
