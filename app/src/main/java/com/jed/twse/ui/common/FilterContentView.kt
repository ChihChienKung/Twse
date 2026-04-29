package com.jed.twse.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jed.twse.ui.theme.TwseTheme

enum class SortOrder {
    ASCENDING, DESCENDING
}

@Composable
fun FilterContentView(
    currentSortOrder: SortOrder,
    onSortOrderChanged: (SortOrder) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FilterChip(
            modifier = Modifier.weight(1F),
            selected = currentSortOrder == SortOrder.ASCENDING,
            onClick = { onSortOrderChanged(SortOrder.ASCENDING) },
            label = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "ASCENDING")
                    Text("升序")
                }
            }
        )

        FilterChip(
            modifier = Modifier.weight(1F),
            selected = currentSortOrder == SortOrder.DESCENDING,
            onClick = { onSortOrderChanged(SortOrder.DESCENDING) },
            label = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "DESCENDING")
                    Text("降序")
                }
            }
        )
    }
}

@Preview()
@Composable
fun FilterContentViewPreview() {
    TwseTheme {
        FilterContentView(
            currentSortOrder = SortOrder.ASCENDING,
            onSortOrderChanged = {}
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun FilterContentViewNightPreview() {
    TwseTheme {
        FilterContentView(
            currentSortOrder = SortOrder.DESCENDING,
            onSortOrderChanged = {}
        )
    }
}