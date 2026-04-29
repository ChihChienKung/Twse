package com.jed.twse.ui.alert

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.jed.twse.R
import com.jed.twse.data.api.model.BwibbuAllResponse
import com.jed.twse.ui.common.UiState

@Composable
fun ValuationAlertDialog(
    name: String,
    code: String,
    onDismiss: () -> Unit = {},
    viewModel: ValuationViewModel = hiltViewModel()
) {
    LaunchedEffect(code) {
        viewModel.setStockCode(code)
    }
    val uiState by viewModel.uiState.collectAsState()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {
            Text(text = "$name($code)", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier, contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Success -> {
                    ValuationItem(state.data)
                }

                is UiState.Error -> {
                    Box(modifier = Modifier, contentAlignment = Alignment.Center) {
                        Text(
                            text = "${stringResource(R.string.error)}: ${state.message.asString()}",
                            color = Color(0xFFFF0000)
                        )
                    }
                }
            }
        },
    )
}

@Composable
fun ValuationItem(itemData: BwibbuAllResponse) {
    var animState by remember { mutableStateOf(ValuationAnimState()) }

    LaunchedEffect(itemData) {
        animState = ValuationAnimState(
            dividendYield = itemData.DividendYield.toFloatOrNull() ?: 0f,
            pbRatio = itemData.PBratio.toFloatOrNull() ?: 0f,
            peRatio = itemData.PEratio.toFloatOrNull() ?: 0f
        )
    }

    val transitionData = updateValuationTransition(animState)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.dividendYield),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "%.2f%%".format(transitionData.dividendYield),
                style = MaterialTheme.typography.titleLarge
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            IndicatorItem(R.string.PB, "%.2f".format(transitionData.pbRatio))
            IndicatorItem(R.string.PE, "%.2f".format(transitionData.peRatio))
        }
    }
}

data class ValuationAnimState(
    val dividendYield: Float = 0f,
    val pbRatio: Float = 0f,
    val peRatio: Float = 0f
)

class ValuationTransitionData(
    dividendYield: State<Float>,
    pbRatio: State<Float>,
    peRatio: State<Float>
) {
    val dividendYield by dividendYield
    val pbRatio by pbRatio
    val peRatio by peRatio
}

@Composable
fun updateValuationTransition(animState: ValuationAnimState): ValuationTransitionData {
    val transition = updateTransition(animState, label = "valuationTransition")
    val durationMillis = 600
    val easing = EaseOutCubic
    val dividendYield = transition.animateFloat(
        transitionSpec = { tween(durationMillis = durationMillis, easing = easing) },
        label = "dividendYield"
    ) { state -> state.dividendYield }

    val pbRatio = transition.animateFloat(
        transitionSpec = { tween(durationMillis = durationMillis, easing = easing) },
        label = "pbRatio"
    ) { state -> state.pbRatio }

    val peRatio = transition.animateFloat(
        transitionSpec = { tween(durationMillis = durationMillis, easing = easing) },
        label = "peRatio"
    ) { state -> state.peRatio }

    return remember(transition) { ValuationTransitionData(dividendYield, pbRatio, peRatio) }
}

@Composable
private fun ColumnScope.IndicatorItem(stringId: Int, value: String) {
    Text(
        modifier = Modifier.weight(1f),
        text = "${stringResource(stringId)} $value",
        style = MaterialTheme.typography.bodyMedium
    )
}