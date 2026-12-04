package com.hermaone.mcoassessmenttmdb.presentation.home.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

/** A loading placeholder with a highlight sweeping across it. Size it through [modifier]. */
@Composable
fun ShimmerBox(shape: Shape, modifier: Modifier = Modifier) {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.surfaceContainerLow
    val progress by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1_400, easing = LinearEasing)),
        label = "shimmerProgress",
    )
    Box(
        modifier = modifier
            .clip(shape)
            // Read while drawing, so the animation does not recompose
            .drawBehind {
                val end = size.width * progress
                drawRect(
                    Brush.linearGradient(
                        colors = listOf(base, highlight, base),
                        start = Offset(end - size.width, 0f),
                        end = Offset(end, 0f),
                    ),
                )
            },
    )
}

@PreviewLightDark
@Composable
private fun ShimmerBoxPreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            ShimmerBox(
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .size(width = 112.dp, height = 168.dp),
            )
        }
    }
}
