package com.intermarche.moninter.ui.advantages

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesCompose
import com.intermarche.moninter.ui.account.management.discount.LoyaltyInfosUIData
import com.intermarche.moninter.ui.account.management.discount.VoucherInfosUIData
import com.intermarche.moninter.ui.shared.composable.MonInterTheme

val loyaltyStatusCard = LoyaltyStatus.Card(
    Account(
        false, null, null, null,
        null, null, null, null,
        null, null, null, null,
        null, null, false, null,
        null, null, null
    )
)

val loyaltyInfosFull = LoyaltyInfosUIData("29,12 €", "12/01/2022", "11,58 €", "25/03/2022")
val loyaltyInfosNoRemaining = LoyaltyInfosUIData("29,12 €", "12/01/2022", null, null)
val loyaltyInfosEmpty = LoyaltyInfosUIData("0€", "12/01/2022", null, null)
val loyaltyInfosNone = LoyaltyInfosUIData("-", "", null, null)

val loyaltyVouchersFull = VoucherInfosUIData("12,45€", "Hyper Senlis")
val loyaltyVouchersNone = VoucherInfosUIData("0€", "Hyper Senlis")

@Preview
@Composable
fun PreviewAdvantagesFull() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosFull,
        loyaltyVouchersFull,
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNoReset() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosNoRemaining,
        loyaltyVouchersFull,
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNoAmount() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosEmpty,
        loyaltyVouchersNone,
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNone() {
    AccountAdvantagesCompose(LoyaltyStatus.Pro, loyaltyInfosNone, loyaltyVouchersNone) { }
}

@Preview
@Composable
fun PreviewAdvantagesNull() {
    AccountAdvantagesCompose(loyaltyStatusCard, null, null) { }
}

@Preview
@Composable
fun PreviewAdvantagesDefault() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        LoyaltyInfosUIData(),
        VoucherInfosUIData(amount = "0.0 €")
    ) { }
}

@Preview
@Composable
fun PreviewAdvantagesNoCard() {
    MonInterTheme {
        AccountAdvantagesCompose(
            LoyaltyStatus.None,
            LoyaltyInfosUIData(),
            VoucherInfosUIData(amount = "0.0 €")
        ) { }
    }
}
