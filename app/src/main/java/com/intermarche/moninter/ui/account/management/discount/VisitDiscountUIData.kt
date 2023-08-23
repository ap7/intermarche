package com.intermarche.moninter.ui.account.management.discount

import com.intermarche.moninter.domain.loyalty.LoyaltyState
import kotlin.math.ceil

data class VisitDiscountUIData(
    val month: Int = 1,
    val currentVisits: Int = 0,
    val maxVisit: Int = MaxVisitNumber,
    val maxVisitBonus: Int = MaxVisitBonus,
    val remainingOrderOnline: Int = 0,
    val remainingVisitStore: Int = 0,
    val listVisits: ArrayList<VisitDiscountInfosUIData> = arrayListOf(),
)

data class VisitDiscountInfosUIData(
    val activated: Boolean = false,
    val discountAmount: Int = RegularBonus,
)

fun formatVisitsInfos(
    info: LoyaltyState.Infos?,
    maxVisits: Int,
    currentMonth: Int,
): VisitDiscountUIData {
    if (info == null) return VisitDiscountUIData()
    val currentVisits = info.visitsInProgress

    val listVisits = arrayListOf<VisitDiscountInfosUIData>()

    for (i in 1.rangeTo(maxVisits)) {
        listVisits.add(
            VisitDiscountInfosUIData(
                i <= currentVisits,
                if (i == maxVisits) MaxVisitBonus else RegularBonus,
            ),
        )
    }
    val maxVisitsNumber = getRemainingVisitsNeeded(maxVisits, currentVisits)
    return VisitDiscountUIData(
        currentMonth,
        currentVisits,
        maxVisits,
        MaxVisitBonus,
        maxVisitsNumber.first,
        maxVisitsNumber.second,
        listVisits,
    )
}

private fun getRemainingVisitsNeeded(maxVisits: Int, currentVisit: Int): Pair<Int, Int> {
    val storeVisits = maxVisits - currentVisit
    val onlineOrder = if (storeVisits > 0) ceil(storeVisits.toFloat() / 2f).toInt() else 0
    return Pair(onlineOrder, storeVisits)
}
