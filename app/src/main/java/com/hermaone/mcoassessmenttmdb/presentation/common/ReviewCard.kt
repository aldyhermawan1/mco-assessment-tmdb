package com.hermaone.mcoassessmenttmdb.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.hermaone.mcoassessmenttmdb.domain.detail.model.Review
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme
import java.util.Locale

private val CardShape = RoundedCornerShape(12.dp)
private val LineShape = RoundedCornerShape(4.dp)

/**
 * One review. The text is cut at [maxLines]; when [expandable], a longer one offers "Read more",
 * which opens it in place.
 */
@Composable
fun ReviewCard(
    review: Review,
    modifier: Modifier = Modifier,
    maxLines: Int = 4,
    expandable: Boolean = false,
) {
    var expanded by rememberSaveable(review.id) { mutableStateOf(false) }
    var overflows by rememberSaveable(review.id) { mutableStateOf(false) }
    val content = remember(review.content) { review.content.toPlainText() }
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
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else maxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
        )
        if (expandable && overflows) {
            // No side padding, so the label lines up with the review text
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                Text(stringResource(if (expanded) R.string.detail_less else R.string.review_read_more))
            }
        }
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

/** Stands in for a [ReviewCard] with [textLines] lines of text. */
@Composable
fun ReviewCardSkeleton(modifier: Modifier = Modifier, textLines: Int = 2) {
    Column(
        modifier = modifier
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
        repeat(textLines) { line ->
            // The last line stops short, as text does
            val width = if (line == textLines - 1) 0.7f else 1f
            ShimmerBox(LineShape, Modifier.fillMaxWidth(width).height(12.dp))
        }
    }
}

/** `8` for 8.0, `7.5` otherwise. */
private fun formatScore(score: Double): String =
    if (score % 1.0 == 0.0) score.toInt().toString() else String.format(Locale.US, "%.1f", score)

private val HtmlTag = Regex("<[^>]+>")
private val HeadingMarker = Regex("""(?m)^#{1,6}\s*""")
private val Emphasis = Regex("""(?<!\w)([*_])(?=\S)(.+?)(?<=\S)\1(?!\w)""")
private val ExtraBlankLines = Regex("\n{3,}")

/** Reviews come as Markdown-ish text: drop the markup so it reads as plain text. */
private fun String.toPlainText(): String = this
    .replace("\r", "")
    .replace(HtmlTag, "")
    .replace("**", "")
    .replace("__", "")
    .replace(HeadingMarker, "")
    // *italic* and _italic_ keep their words
    .replace(Emphasis, "$2")
    .replace(ExtraBlankLines, "\n\n")
    .trim()

@PreviewLightDark
@Composable
private fun ReviewCardPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ReviewCard(Review("1", "Reviewer name", null, 8.0, "Review text.", "2026-03-02"))
                ReviewCardSkeleton(textLines = 3)
            }
        }
    }
}
