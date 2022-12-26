package com.intermarche.moninter.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter

@Composable
fun PricingDetailRow(
    state: PricingDetailRowUiState,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier
    ) {
        TextContentMR(labelResData = state.label)
        DashedDivider(Modifier.weight(1f).padding(bottom = 2.dp))
        TextContentMSB(
            labelResData = state.amount,
            color = state.amountColor
        )
    }
}

data class PricingDetailRowUiState(
    val label: LabelHolder,
    val amount: LabelHolder,
    val amountColor: Color
) {
    companion object {
        fun computeOfferableAmountColor(amount: Double): Color {
            return when {
                amount <= 0.0 -> ItmColors.positiveColor
                else -> ItmColors.defaultTextColor
            }
        }

        fun computeAmountColor(amount: Double): Color {
            return when {
                amount < 0.0 -> ItmColors.positiveColor
                amount == 0.0 -> ItmColors.grey300
                else -> ItmColors.defaultTextColor
            }
        }

        fun buildOfferableAmount(amount: Double): LabelHolder {
            return if (amount <= 0.0) stringRes(R.string.given_fee)
            else LabelHolder.StringData(PriceFormatter.format(price = amount))
        }
    }
}

@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.height(1.dp)) {
        drawLine(
            color = ItmColors.outline,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 1f))
        )
    }
}
