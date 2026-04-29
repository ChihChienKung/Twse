package com.jed.twse.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jed.twse.ui.theme.TwseTheme

@Composable
fun StockCard(
    name: String,
    code: String,
    onClick: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Card(
        modifier = if (isLandscape) Modifier.fillMaxHeight() else Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)

        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge
                )
                VerticalDivider(modifier = Modifier.size(4.dp))
                Text(
                    text = "(${code})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StockCardPreview() {
    TwseTheme {
        StockCard(
            "name", "code"
        ) {
            Text("content")
        }
    }
}