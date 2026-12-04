package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

/** Widths of the [GenreChipSkeleton]s that stand in for a row of genres, so the chips do not look cloned. */
val GenreChipSkeletonWidths = listOf(72.dp, 96.dp, 88.dp, 76.dp, 104.dp)

/** A genre that opens the titles of that genre. */
@Composable
fun GenreChip(name: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    SuggestionChip(
        onClick = onClick,
        label = { Text(name) },
        shape = CircleShape,
        modifier = modifier,
    )
}

@Composable
fun GenreChipSkeleton(width: Dp, modifier: Modifier = Modifier) {
    ShimmerBox(
        shape = CircleShape,
        modifier = modifier
            .width(width)
            .height(32.dp),
    )
}

@PreviewLightDark
@Composable
private fun GenreChipPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GenreChip(name = "Action", onClick = {})
                GenreChipSkeleton(width = 88.dp)
            }
        }
    }
}
