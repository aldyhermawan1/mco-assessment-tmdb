package com.hermaone.mcoassessmenttmdb.presentation.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.presentation.common.InlineMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.ReviewCard
import com.hermaone.mcoassessmenttmdb.presentation.common.ReviewCardSkeleton
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import java.text.NumberFormat
import java.util.Locale

private const val SKELETON_CARDS = 3

/** The first reviews, with their own loading and error states, so the rest of the page never waits on them. */
@Composable
fun ReviewsSection(
    reviews: ScreenState<ReviewsPreview>,
    onSeeAll: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = (reviews as? ScreenState.Success)?.data?.totalResults
    val error: @Composable () -> Unit = {
        InlineMessage(message = stringResource(R.string.detail_reviews_error), onRetry = onRetry)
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(stringResource(R.string.detail_reviews))
                if (total != null && total > 0) {
                    Text(
                        text = " " + stringResource(
                            R.string.detail_reviews_count,
                            NumberFormat.getIntegerInstance(Locale.US).format(total),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // Hidden when there is nothing more to see
            if (total != null && total > 0) {
                TextButton(onClick = onSeeAll) { Text(stringResource(R.string.home_see_all)) }
            }
        }
        reviews.Render(
            onLoading = {
                ReviewList { repeat(SKELETON_CARDS) { ReviewCardSkeleton() } }
            },
            onError = { _, _ -> error() },
            onOffline = { error() },
            onSuccess = { preview ->
                if (preview.reviews.isEmpty()) {
                    InlineMessage(
                        title = stringResource(R.string.detail_reviews_empty_title),
                        message = stringResource(R.string.detail_reviews_empty_message),
                    )
                } else {
                    ReviewList { preview.reviews.forEach { ReviewCard(it) } }
                }
            },
        )
    }
}

@Composable
private fun ReviewList(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content()
    }
}

@PreviewLightDark
@Composable
private fun ReviewsSectionPreview() {
    val reviews = List(3) {
        Review("$it", "Reviewer name", null, if (it == 2) null else 8.0, "Review text, four lines max.", "2026-03-02")
    }
    MCOAssessmentTMDBTheme {
        Surface {
            Column {
                ReviewsSection(ScreenState.Success(ReviewsPreview(42, reviews)), onSeeAll = {}, onRetry = {})
                ReviewsSection(ScreenState.Success(ReviewsPreview(0, emptyList())), onSeeAll = {}, onRetry = {})
                ReviewsSection(ScreenState.Loading, onSeeAll = {}, onRetry = {})
            }
        }
    }
}
