package com.intermarche.moninter.ui.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.design_system.R as DSR
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toString
import com.intermarche.moninter.utils.PriceFormatter
@Composable
fun PricingDetailRow(
    state: PricingDetailRowUiState,
    modifier: Modifier = Modifier,
    hasDeliveryPricingHelp: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = modifier.showDrivePricingInfosOnClick(activated = hasDeliveryPricingHelp)
    ) {
        TextContentMR(labelResData = state.label)
        if (hasDeliveryPricingHelp) {
            Icon(
                painterResource(id = DSR.drawable.ic_question_filled),
                null,
                modifier = Modifier.padding(bottom = 2.dp).size(16.dp)
            )
        }
        DashedDivider(
            Modifier
                .weight(1f)
                .padding(bottom = 2.dp)
        )
        TextContentMSB(
            labelString = toString(labelResData = state.amount).let { if (state.priceConditions)"$it*" else it },
            color = state.amountColor
        )
    }
}

data class PricingDetailRowUiState(
    val label: LabelHolder,
    val amount: LabelHolder,
    val amountColor: Color,
    val priceConditions: Boolean = false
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
fun Modifier.showDrivePricingInfosOnClick(activated: Boolean): Modifier {
    return if (activated) {
        var displayDialog by remember { mutableStateOf(false) }
        if (displayDialog) {
            InfoDeliveryPricingDriveDialog { displayDialog = false }
        }

        clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = rememberRipple(bounded = false),
        ) { displayDialog = true }
    } else this
}

@Composable
fun InfoDeliveryPricingDriveDialog(dismiss: () -> Unit) {
    ItmDialog(
        onDismissRequest = dismiss,
        titleRes = R.string.delivery_card_infos_pricing_dialog_title,
        messageRes = R.string.delivery_card_infos_pricing_dialog_message,
        primaryActionLabelRes = R.string.delivery_card_infos_pricing_dialog_cta,
    )
}

@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(modifier.height(1.dp)) {
        val path = Path()
        path.moveTo(0f, 0f)
        path.lineTo(size.width, 0f)
        drawPath(
            path = path,
            color = ItmColors.outline,
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 1.dp.toPx()))
            )
        )
    }
}
