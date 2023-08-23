package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.PricingDetailRow
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.showMoreInfosOnClick
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.designsystem.utils.toString
import com.intermarche.moninter.design_system.R as DSR

@Composable
fun CardInfos(
    state: DeliveryModeInfosUiState,
    modifier: Modifier = Modifier,
) {
    ItmCard(
        containerColor = ItmColors.grey50,
        modifier = modifier,
        withElevation = false,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.timetableLabelRes?.let {
                TextContentLB(labelRes = R.string.delivery_card_drive24_schedule_title)
                TextContentMR(labelRes = it)
                Spacer(Modifier)
            }
            state.storeTimetable?.let {
                storeTimetable(timetable = it)
                Spacer(Modifier)
            }

            TextContentLB(labelRes = R.string.delivery_card_infos_conditions_title)
            state.conditions.forEach {
                TextContentMR(
                    labelString = toString(labelResData = it).let { label ->
                        if (state.conditions.size > 1) "• $label" else label
                    },
                )
            }

            Spacer(Modifier)
            TextContentLB(labelRes = R.string.delivery_card_infos_payment_modes_title)
            state.paymentModes.forEach {
                TextContentMR(labelResData = it)
            }

            Spacer(Modifier)
            TextContentLB(labelRes = R.string.delivery_card_infos_pricing_title)
            state.deliveryCostSubtitle?.let {
                Spacer(Modifier)
                Row(
                    horizontalArrangement = spacedBy(4.dp),
                    modifier = Modifier.showMoreInfosOnClick(
                        activated = state.hasDeliveryPricingHelp,
                        title = stringRes(R.string.delivery_card_infos_pricing_dialog_title),
                        message = stringRes(R.string.delivery_card_infos_pricing_dialog_message),
                    ),
                ) {
                    TextContentSB(labelRes = it)
                    if (state.hasDeliveryPricingHelp) {
                        Icon(
                            painterResource(id = DSR.drawable.ic_question_filled),
                            null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.deliveryCost.forEach {
                    PricingDetailRow(
                        state = it,
                        hasDeliveryPricingHelp = (
                            state.hasDeliveryPricingHelp && state.deliveryCostSubtitle == null
                            ),
                    )
                }
                if (state.deliveryCostsConditions) {
                    TextContentSR(labelRes = R.string.delivery_card_shipping_pricing_conditions)
                }
                if (state.deliveryOfferedPdvOnly) {
                    TextContentSR(labelRes = R.string.delivery_card_shipping_offered_pdv_only)
                }
            }
        }
    }
}

@Composable
private fun storeTimetable(timetable: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextContentLB(labelRes = R.string.delivery_card_drives_timetable_title)
        timetable.forEach { (day, hours) ->
            Row {
                TextContentMR(labelString = day, modifier = Modifier.width(100.dp))
                TextContentMB(labelString = hours)
            }
        }
    }
}

@Preview
@Composable
private fun PreviewShippingCardInfos() {
    MonInterTheme {
        CardInfos(
            state = DeliveryModeInfosUiState(
                timetableLabelRes = null,
                storeTimetable = null,
                conditions = listOf(
                    stringRes(R.string.delivery_card_infos_conditions_min_amount, "40 €"),
                    stringRes(R.string.delivery_card_shipping_conditions_max_volume, "60"),
                ),
                paymentModes = listOf(
                    stringRes(R.string.delivery_card_infos_payment_modes_delivery, "carte bancaire"),
                ),
                deliveryCostSubtitle = R.string.delivery_card_shipping_pricing_subtitle,
                deliveryCost = listOf(
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_above, "150 €"),
                        amount = stringRes(R.string.delivery_card_shipping_pricing_first_offered),
                        amountColor = ItmColors.positiveColor,
                    ),
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_segment, "80 €", "150 €"),
                        amount = LabelHolder.StringData("6,90 €"),
                        amountColor = ItmColors.defaultTextColor,
                    ),
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_segment, "40 €", "80 €"),
                        amount = LabelHolder.StringData("9,90 €"),
                        amountColor = ItmColors.defaultTextColor,
                    ),
                ),
                hasDeliveryPricingHelp = false,
                deliveryCostsConditions = true,
                deliveryOfferedPdvOnly = true,
            ),
        )
    }
}

@Preview
@Composable
private fun PreviewDriveCardInfos() {
    MonInterTheme {
        CardInfos(
            state = DeliveryModeInfosUiState(
                timetableLabelRes = null,
                storeTimetable = listOf(
                    "Lundi" to "09h00 - 20h00",
                    "Mardi" to "09h00 - 20h00",
                    "Mercredi" to "09h00 - 20h00",
                    "Dimanche" to "09h00 - 20h00",
                ),
                conditions = listOf(stringRes(R.string.delivery_card_infos_conditions_no_min_amount)),
                paymentModes = listOf(
                    stringRes(R.string.delivery_card_infos_payment_modes_online),
                    stringRes(R.string.delivery_card_infos_payment_modes_terminal, "carte bancaire, chèque"),
                ),
                deliveryCostSubtitle = null,
                deliveryCost = listOf(
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_drives_pricing),
                        amount = stringRes(R.string.given_fee),
                        amountColor = ItmColors.positiveColor,
                    ),
                ),
                hasDeliveryPricingHelp = true,
                deliveryCostsConditions = false,
                deliveryOfferedPdvOnly = false,
            ),
        )
    }
}

internal val mockDeliveryInfoShipping = DeliveryModeInfosUiState(
    timetableLabelRes = R.string.delivery_card_drive24_schedule,
    storeTimetable = null,
    conditions = listOf(stringRes(R.string.delivery_card_infos_conditions_no_min_amount)),
    paymentModes = listOf(
        stringRes(R.string.delivery_card_infos_payment_modes_online),
    ),
    deliveryCostSubtitle = null,
    deliveryCost = listOf(
        PricingDetailRowUiState(
            label = stringRes(R.string.delivery_card_drive24_pricing),
            amount = stringRes(R.string.given_fee),
            amountColor = ItmColors.positiveColor,
        ),
    ),
    hasDeliveryPricingHelp = true,
    deliveryCostsConditions = true,
    deliveryOfferedPdvOnly = false,
)

@Preview
@Composable
private fun PreviewDrive24CardInfos() {
    MonInterTheme {
        CardInfos(state = mockDeliveryInfoShipping)
    }
}
