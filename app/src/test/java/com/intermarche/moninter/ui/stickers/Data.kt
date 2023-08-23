package com.intermarche.moninter.ui.stickers

import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem.Type.PARAGRAPH
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status

object Data {

    val mobileLandingItem = MobileLandingItem(
        type = PARAGRAPH,
        value = "Toto",
        media = null,
        color = null,
        colorText = null,
        actionType = null,
        actionValue = null,
        isSticky = null,
        rank = null,
        prefix = null,
        height = null,
        width = null,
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
        balance = 5,
    )
}
