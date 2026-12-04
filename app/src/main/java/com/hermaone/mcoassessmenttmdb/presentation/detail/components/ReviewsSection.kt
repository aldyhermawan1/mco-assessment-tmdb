package com.hermaone.mcoassessmenttmdb.presentation.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.core.state.Render
import com.hermaone.mcoassessmenttmdb.core.state.ScreenState
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.domain.detail.model.ReviewsPreview
import com.hermaone.mcoassessmenttmdb.presentation.common.InlineMessage
import com.hermaone.mcoassessmenttmdb.presentation.common.ShimmerBox
import com.hermaone.mcoassessmenttmdb.presentation.common.formatDate
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import java.text.NumberFormat
import java.util.Locale

private const val REVIEW_MAX_LINES = 4
private const val SKELETON_CARDS = 3
private val CardShape = RoundedCornerShape(12.dp)
private val LineShape = RoundedCornerShape(4.dp)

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

@Composable
private fun ReviewCard(review: Review, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(review)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = review.author,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                formatDate(review.createdAt)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = review.rating?.let { stringResource(R.string.detail_review_rating, formatScore(it)) }
                    ?: stringResource(R.string.detail_review_no_rating),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Text(
            text = review.content.toPlainText(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = REVIEW_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The author's picture, or their initial when they have none. */
@Composable
private fun Avatar(review: Review) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = review.author.firstOrNull()?.uppercase().orEmpty(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        AsyncImage(
            model = review.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun ReviewCardSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShimmerBox(CircleShape, Modifier.size(36.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBox(LineShape, Modifier.fillMaxWidth(0.5f).height(13.dp))
                ShimmerBox(LineShape, Modifier.fillMaxWidth(0.3f).height(11.dp))
            }
            ShimmerBox(RoundedCornerShape(6.dp), Modifier.width(52.dp).height(22.dp))
        }
        ShimmerBox(LineShape, Modifier.fillMaxWidth().height(12.dp))
        ShimmerBox(LineShape, Modifier.fillMaxWidth(0.85f).height(12.dp))
    }
}

/** `8` for 8.0, `7.5` otherwise. */
private fun formatScore(score: Double): String =
    if (score % 1.0 == 0.0) score.toInt().toString() else String.format(Locale.US, "%.1f", score)

private val HtmlTag = Regex("<[^>]+>")
private val ExtraBlankLines = Regex("\n{3,}")

/** Reviews come as Markdown-ish text: drop the markup so it reads as plain text. */
private fun String.toPlainText(): String = this
    .replace("\r", "")
    .replace(HtmlTag, "")
    .replace("**", "")
    .replace("__", "")
    .replace(ExtraBlankLines, "\n\n")
    .trim()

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
