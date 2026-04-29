package com.jed.twse.ui.page

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jed.twse.R
import com.jed.twse.data.api.model.StockInfo
import com.jed.twse.ui.alert.ValuationAlertDialog
import com.jed.twse.ui.common.FilterContentView
import com.jed.twse.ui.common.StockCard
import com.jed.twse.ui.common.UiState
import com.jed.twse.ui.theme.TwseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoPage(
    viewModel: InfoViewModel = hiltViewModel(),
) {
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var selectedStockName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedStockCode by rememberSaveable { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = {
                        showBottomSheet = true
                    }) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Sort")
                    }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is UiState.Success -> {
                val isPortrait =
                    LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
                if (showBottomSheet) {
                    ModalBottomSheet(
                        sheetState = sheetState,
                        onDismissRequest = { showBottomSheet = false }
                    ) {
                        FilterContentView(
                            currentSortOrder = viewModel.sortOrder.collectAsState().value,
                            onSortOrderChanged = viewModel::updateSortOrder
                        )
                    }
                }

                val content: LazyListScope.() -> Unit = {
                    items(state.data) { item ->
                        StockItem(
                            itemData = item,
                            isPortrait = isPortrait,
                            onClick = {
                                selectedStockName = item.Name
                                selectedStockCode = item.Code
                            })
                    }
                }
                if (isPortrait) {
                    LazyColumn(
                        modifier = modifier,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        content = content
                    )
                } else {
                    LazyRow(
                        modifier = modifier,
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = content
                    )
                }
                if (selectedStockName != null && selectedStockCode != null) {
                    ValuationAlertDialog(selectedStockName!!, selectedStockCode!!, onDismiss = {
                        selectedStockName = null
                        selectedStockCode = null
                    })
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "${stringResource(R.string.error)}: ${state.message.asString()}",
                        color = Color(0xFFFF0000)
                    )
                }
            }
        }
    }
}

@Composable
fun StockItem(itemData: StockInfo, isPortrait: Boolean = true, onClick: () -> Unit = {}) {
    StockCard(
        itemData.Name,
        itemData.Code,
        onClick
    ) {
        if (isPortrait) {
            PortraitStockItem(itemData)
        } else {
            LandscapeStockItem(itemData)
        }
    }
}

@Composable
private fun PortraitStockItem(itemData: StockInfo) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val closingPrice = itemData.ClosingPrice.toFloatOrNull()
            val monthlyAveragePrice = itemData.MonthlyAveragePrice.toFloatOrNull()

            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.openingPrice,
                value = itemData.OpeningPrice
            )
            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.closingPrice,
                value = itemData.ClosingPrice,
                color = if (closingPrice == null || monthlyAveragePrice == null) Color.Unspecified
                else if (closingPrice > monthlyAveragePrice) Color.Red
                else if (closingPrice < monthlyAveragePrice) Color.Green
                else Color.Unspecified
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.highestPrice,
                value = itemData.HighestPrice
            )
            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.lowestPrice,
                value = itemData.LowestPrice
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val change = itemData.Change.toFloatOrNull()

            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.change,
                value = itemData.Change,
                color = if (change == null) Color.Unspecified
                    else if (change > 0) Color.Red
                    else if (change < 0) Color.Green
                    else Color.Unspecified
            )
            IndicatorRowItem(
                modifier = modifier,
                stringId = R.string.monthlyAveragePrice,
                value = itemData.MonthlyAveragePrice
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.transaction,
                value = itemData.Transaction
            )
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.tradeVolume,
                value = itemData.TradeVolume
            )
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.tradeValue,
                value = itemData.TradeValue
            )
        }
    }
}

@Composable
private fun LandscapeStockItem(itemData: StockInfo) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max),
            verticalArrangement =  Arrangement.SpaceBetween
        ) {
            val change = itemData.Change.toFloatOrNull()

            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.openingPrice,
                value = itemData.OpeningPrice
            )
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.highestPrice,
                value = itemData.HighestPrice
            )
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.change,
                value = itemData.Change,
                color = if (change == null) Color.Unspecified
                    else if (change > 0) Color.Red
                    else if (change < 0) Color.Green
                    else Color.Unspecified
            )
        }
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max),
            verticalArrangement =  Arrangement.SpaceBetween
        ) {
            val closingPrice = itemData.ClosingPrice.toFloatOrNull()
            val monthlyAveragePrice = itemData.MonthlyAveragePrice.toFloatOrNull()

            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.closingPrice,
                value = itemData.ClosingPrice,
                color = if (closingPrice == null || monthlyAveragePrice == null) Color.Unspecified
                else if (closingPrice > monthlyAveragePrice) Color.Red
                else if (closingPrice < monthlyAveragePrice) Color.Green
                else Color.Unspecified
            )

            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.lowestPrice,
                value = itemData.LowestPrice)
            IndicatorColumnItem(
                modifier = modifier,
                stringId = R.string.monthlyAveragePrice,
                value = itemData.MonthlyAveragePrice
            )
        }
        VerticalDivider(modifier = Modifier.fillMaxHeight())
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(IntrinsicSize.Max),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            val modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
            IndicatorColumnItem(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                stringId = R.string.transaction,
                value = itemData.Transaction
            )
            IndicatorColumnItem(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                stringId = R.string.tradeVolume,
                value = itemData.TradeVolume
            )
            IndicatorColumnItem(
                modifier = modifier,
                horizontalAlignment = Alignment.End,
                stringId = R.string.tradeValue,
                value = itemData.TradeValue
            )
        }
    }
}

@Composable
private fun IndicatorRowItem(
    modifier: Modifier = Modifier,
    stringId: Int,
    value: String,
    color: Color = Color.Unspecified,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(stringId),
            style = MaterialTheme.typography.labelLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color
        )
    }
}

@Composable
private fun IndicatorColumnItem(
    modifier: Modifier = Modifier,
    stringId: Int,
    value: String,
    verticalArrangement: Arrangement.Vertical = Arrangement.Center,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    color: Color = Color.Unspecified,
) {
    Column(
        modifier = modifier,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment
    ) {
        Text(
            text = stringResource(stringId),
            style = MaterialTheme.typography.labelLarge
        )
        HorizontalDivider(modifier = Modifier.size(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PortraitStockItemPreview() {
    TwseTheme {
        StockItem(
            itemData = StockInfo(
                Code = "2330",
                Name = "台積電",
                Change = "123",
                MonthlyAveragePrice = "123",
                HighestPrice = "123",
                LowestPrice = "123",
                OpeningPrice = "123",
                ClosingPrice = "123",
                TradeValue = "123",
                TradeVolume = "123",
                Transaction = "123"
            ),
            isPortrait = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LandscapeStockItemPreview() {
    TwseTheme {
        StockItem(
            itemData = StockInfo(
                Code = "2330",
                Name = "台積電",
                Change = "123",
                MonthlyAveragePrice = "123",
                HighestPrice = "123",
                LowestPrice = "123",
                OpeningPrice = "123",
                ClosingPrice = "123",
                TradeValue = "123",
                TradeVolume = "123",
                Transaction = "123"
            ),
            isPortrait = false
        )
    }
}