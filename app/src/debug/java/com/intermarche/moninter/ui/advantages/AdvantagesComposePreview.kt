package com.intermarche.moninter.ui.advantages

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesCompose
import com.intermarche.moninter.ui.account.management.discount.AdvantageTileTypeUI
import com.intermarche.moninter.ui.account.management.discount.LoyaltyInfosUIData
import com.intermarche.moninter.ui.account.management.discount.StickersInfosUIData
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountInfosUIData
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountUIData
import com.intermarche.moninter.ui.account.management.discount.VoucherInfosUIData
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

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

val noVisitsAdvantages = VisitDiscountUIData(
    month = 3,
    listVisits = arrayListOf(
        VisitDiscountInfosUIData(),
        VisitDiscountInfosUIData(),
        VisitDiscountInfosUIData(discountAmount = 10)
    )
)

val someVisitsAdvantages = VisitDiscountUIData(
    month = 4,
    listVisits = arrayListOf(
        VisitDiscountInfosUIData(activated = true),
        VisitDiscountInfosUIData(activated = true),
        VisitDiscountInfosUIData(discountAmount = 10)
    )
)

val fullVisitsAdvantages = VisitDiscountUIData(
    month = 8,
    listVisits = arrayListOf(
        VisitDiscountInfosUIData(activated = true),
        VisitDiscountInfosUIData(activated = true),
        VisitDiscountInfosUIData(activated = true, discountAmount = 10)
    )
)

@Preview
@Composable
fun PreviewAdvantagesFull() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosFull,
        someVisitsAdvantages,
        loyaltyVouchersFull,
        arrayListOf(
            AdvantageTileTypeUI.Stickers(
                StickersInfosUIData(12, "04/03/2022", StickersOperation.Status.BURN_ONLY)
            )
        )
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNoReset() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosNoRemaining,
        fullVisitsAdvantages,
        loyaltyVouchersFull,
        arrayListOf(
            AdvantageTileTypeUI.Stickers(
                StickersInfosUIData(3, "12/04/2022", StickersOperation.Status.EARN)
            )
        )
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNoAmount() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        loyaltyInfosEmpty,
        someVisitsAdvantages,
        loyaltyVouchersNone,
        arrayListOf(
            AdvantageTileTypeUI.Stickers(
                StickersInfosUIData(0, "", StickersOperation.Status.EARN)
            )
        )
    ) {
    }
}

@Preview
@Composable
fun PreviewAdvantagesNone() {
    AccountAdvantagesCompose(
        LoyaltyStatus.Pro,
        loyaltyInfosNone,
        noVisitsAdvantages,
        loyaltyVouchersNone,
        arrayListOf()
    ) { }
}

@Preview
@Composable
fun PreviewAdvantagesNull() {
    AccountAdvantagesCompose(loyaltyStatusCard, null, someVisitsAdvantages, null, arrayListOf()) { }
}

@Preview
@Composable
fun PreviewAdvantagesDefault() {
    AccountAdvantagesCompose(
        loyaltyStatusCard,
        LoyaltyInfosUIData(),
        noVisitsAdvantages,
        VoucherInfosUIData(amount = "0.0 €"),
        arrayListOf()
    ) { }
}

@Preview
@Composable
fun PreviewAdvantagesNoCard() {
    MonInterTheme {
        AccountAdvantagesCompose(
            LoyaltyStatus.None,
            LoyaltyInfosUIData(),
            noVisitsAdvantages,
            VoucherInfosUIData(amount = "0.0 €"),
            arrayListOf()
        ) { }
    }
}
