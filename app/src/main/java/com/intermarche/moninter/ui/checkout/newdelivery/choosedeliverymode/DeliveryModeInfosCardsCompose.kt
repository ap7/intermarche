package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.designsystem.PricingDetailRow
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes

@Composable
internal fun CardInfos(
    state: DeliveryModeUiState,
    modifier: Modifier = Modifier
) {
    ItmCard(
        containerColor = ItmColors.grey50,
        modifier = modifier,
        withElevation = false
    ) {

        when (state.accessMode) {
            Store.AccessMode.DRIVE,
            Store.AccessMode.PICKUP ->
                (state.infos as? DriveCardInfosUiState)?.let { DriveCardInfos(it) }
            Store.AccessMode.SHIPPING ->
                (state.infos as? ShippingCardInfosUiState)?.let { ShippingCardInfos(it) }

            Store.AccessMode.DRIVE24 ->
                (state.infos as? DriveCardInfosUiState)?.let { Drive24CardInfos(it) }
        }
    }
}

@Composable
private fun Drive24CardInfos(
    state: DriveCardInfosUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextContentLB(labelRes = R.string.delivery_card_drive24_schedule_title)
        TextContentMR(labelRes = R.string.delivery_card_drive24_schedule)
        Spacer(Modifier)
        TextContentLB(labelRes = R.string.delivery_card_infos_conditions_title)
        TextContentMR(labelResData = state.minAmount)
        Spacer(Modifier)
        TextContentLB(labelRes = R.string.delivery_card_infos_pricing_title)
        PricingDetailRow(state.deliveryAmount)
    }
}

@Composable
private fun DriveCardInfos(
    state: DriveCardInfosUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextContentLB(labelRes = R.string.delivery_card_infos_conditions_title)
        TextContentMR(labelResData = state.minAmount)

        Spacer(Modifier)
        TextContentLB(labelRes = R.string.delivery_card_infos_payment_modes_title)
        state.paymentModes.forEach {
            TextContentMR(labelResData = it)
        }

        Spacer(Modifier)
        TextContentLB(labelRes = R.string.delivery_card_infos_pricing_title)
        PricingDetailRow(state.deliveryAmount)
    }
}

@Composable
private fun ShippingCardInfos(
    state: ShippingCardInfosUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextContentLB(labelRes = R.string.delivery_card_infos_conditions_title)
        TextContentMR(labelResData = state.minAmount)
        state.maxVolume?.let {
            TextContentMR(
                labelResData = stringRes(
                    R.string.delivery_card_shipping_conditions_max_volume,
                    it
                )
            )
        }

        Spacer(Modifier)
        TextContentLB(labelRes = R.string.delivery_card_infos_pricing_title)
        Spacer(Modifier)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TextContentSB(labelRes = R.string.delivery_card_shipping_pricing_subtitle)
            state.shippingAmounts.forEach { PricingDetailRow(it) }
        }
    }
}

@Preview
@Composable
private fun PreviewShippingCardInfos() {
    MonInterTheme {
        ShippingCardInfos(
            state = ShippingCardInfosUiState(
                minAmount = stringRes(
                    R.string.delivery_card_infos_conditions_min_amount, "40 €"
                ),
                maxVolume = "60",
                shippingAmounts = listOf(
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_above, "150 €"),
                        amount = stringRes(R.string.given_fee),
                        amountColor = ItmColors.positiveColor
                    ),
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_segment, "80 €", "150 €"),
                        amount = LabelHolder.StringData("6,90 €"),
                        amountColor = ItmColors.defaultTextColor
                    ),
                    PricingDetailRowUiState(
                        label = stringRes(R.string.delivery_card_shipping_pricing_threshold_segment, "40 €", "80 €"),
                        amount = LabelHolder.StringData("9,90 €"),
                        amountColor = ItmColors.defaultTextColor
                    )
                )
            )
        )
    }
}

@Preview
@Composable
private fun PreviewDriveCardInfos() {
    MonInterTheme {
        DriveCardInfos(
            state = DriveCardInfosUiState(
                minAmount = stringRes(R.string.delivery_card_infos_conditions_no_min_amount),
                paymentModes = listOf(
                    stringRes(R.string.delivery_card_infos_payment_modes_online),
                    stringRes(R.string.delivery_card_drives_payment_modes_reception, "CB, chèque"),
                ),
                deliveryAmount = PricingDetailRowUiState(
                    label = stringRes(R.string.delivery_card_drives_pricing),
                    amount = stringRes(R.string.given_fee),
                    amountColor = ItmColors.positiveColor
                )
            )
        )
    }
}

@Preview
@Composable
private fun PreviewDrive24CardInfos() {
    MonInterTheme {
        Drive24CardInfos(
            state = DriveCardInfosUiState(
                minAmount = stringRes(R.string.delivery_card_infos_conditions_no_min_amount),
                paymentModes = emptyList(),
                deliveryAmount = PricingDetailRowUiState(
                    label = stringRes(R.string.delivery_card_drive24_pricing),
                    amount = stringRes(R.string.given_fee),
                    amountColor = ItmColors.positiveColor
                )
            )
        )
    }
}
