package com.hermaone.mcoassessmenttmdb.presentation.list.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.hermaone.mcoassessmenttmdb.R
import com.hermaone.mcoassessmenttmdb.presentation.list.ListLayout
import com.hermaone.mcoassessmenttmdb.ui.theme.MCOAssessmentTMDBTheme

/** Two joined icon buttons, grid and list, one of them always selected. */
@Composable
fun ListLayoutToggle(selected: ListLayout, onSelect: (ListLayout) -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.list_layout)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .height(44.dp)
                .selectableGroup()
                .semantics { contentDescription = label },
        ) {
            ListLayout.entries.forEachIndexed { index, layout ->
                if (index > 0) VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LayoutOption(layout = layout, selected = layout == selected, onClick = { onSelect(layout) })
            }
        }
    }
}

@Composable
private fun LayoutOption(layout: ListLayout, selected: Boolean, onClick: () -> Unit) {
    // TMDB dark blue on light, TMDB green on dark
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .width(44.dp)
            .fillMaxHeight()
            .background(if (selected) colors.secondary else Color.Transparent)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(
                when (layout) {
                    ListLayout.GRID -> R.drawable.ic_grid
                    ListLayout.ROW -> R.drawable.ic_view_list
                },
            ),
            contentDescription = stringResource(
                when (layout) {
                    ListLayout.GRID -> R.string.list_layout_grid
                    ListLayout.ROW -> R.string.list_layout_row
                },
            ),
            tint = if (selected) colors.onSecondary else colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ListLayoutTogglePreview() {
    MCOAssessmentTMDBTheme {
        Surface {
            ListLayoutToggle(selected = ListLayout.GRID, onSelect = {}, modifier = Modifier.padding(16.dp))
        }
    }
}
