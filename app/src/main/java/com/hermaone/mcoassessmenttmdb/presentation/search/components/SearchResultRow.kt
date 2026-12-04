package com.hermaone.mcoassessmenttmdb.presentation.search.components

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.domain.search.model.SearchResult
import com.hermaone.mcoassessmenttmdb.presentation.common.ShimmerBox
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import java.util.Locale

private val PosterWidth = 56.dp
private val PosterHeight = 84.dp

@Composable
fun SearchResultRow(result: SearchResult, onClick: () -> Unit, modifier: Modifier = Modifier) {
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
                if (result.posterUrl == null) {
                    Icon(
                        painter = painterResource(R.drawable.ic_movie),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AsyncImage(
                    model = result.posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = result.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val year = result.releaseYear ?: stringResource(R.string.home_date_tba)
                val rating = result.rating
                    ?.let { "★ " + String.format(Locale.US, "%.1f", it) }
                    ?: stringResource(R.string.home_not_rated)
                Text(
                    text = "$year · $rating",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                result.overview?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun SearchResultRowSkeleton(titleFraction: Float, modifier: Modifier = Modifier) {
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
private fun SearchResultRowPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                SearchResultRow(
                    result = SearchResult(1, "Dune", null, "2021", 7.8, "Paul Atreides arrives on Arrakis."),
                    onClick = {},
                )
                SearchResultRow(result = SearchResult(2, "Untitled", null, null, null, null), onClick = {})
                SearchResultRowSkeleton(titleFraction = 0.72f)
            }
        }
    }
}
