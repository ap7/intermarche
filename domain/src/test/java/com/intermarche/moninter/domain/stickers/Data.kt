package com.intermarche.moninter.domain.stickers

import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Infos
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status.OK
import com.intermarche.moninter.domain.loyalty.LoyaltyState.StickersBalance
import com.intermarche.moninter.domain.stickers.StickersOperation.Status
import com.intermarche.moninter.utils.now
import org.threeten.bp.LocalDate

object Data {

    val stickersBalance = StickersBalance(code = "PYR", balance = 0, dateTime = null)

    val loyaltyInfos = Infos(
        "12345",
        2,
        4,
        2,
        "storeId",
        now(),
        "Encore 2 visites !",
        BalanceReset(1, LocalDate.now(), LocalDate.now().plusDays(1)),
        true,
        listOf(stickersBalance),
    )

    val loyaltyState = LoyaltyState(
        infos = loyaltyInfos,
        status = OK,
    )

    val stickersOperation = StickersOperation(
        code = "PYR",
        startDate = "01/01/2021",
        earnEndDate = "31/03/2021",
        burnEndDate = "01/04/2021",
        status = Status.EARN,
        type = StickersOperation.Type.PAPER,
        earnCountDown = 43,
        burnCountDown = 44,
        title = "Pour faire de bons plats, collectionnez de bons plats.",
        color = "#ef1033",
        description = null,
        associatedStoreId = "4382",
        shortName = "PYREX",
        logoUrl = "https://images.ctfassets.net/26cqtpvnd0cd/SdqZ1GWMwOYINEux0ugmh/445ac1490d36a014a2b3b260719ce971/pyrexx80.png",
        modalityUrl = "https://pyrex.intermarche.com/#ancre_modalite",
        landingUrl = "https://pyrex.intermarche.com",
        bookingUrl = null,
    )
}
