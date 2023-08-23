package com.intermarche.moninter.domain.cart

val valuationsFixtures = SynchronizedItems.Valorization(
    totalDiscount = 1.0,
    totalLoyaltyCardBenefit = 0.0,
    collectors = emptyList(),
)

fun SynchronizedItems.Valorization.discountFixture(discount: Double) =
    copy(totalDiscount = discount)

fun SynchronizedItems.Valorization.loyaltyFixture(loyalty: Double) =
    copy(totalLoyaltyCardBenefit = loyalty)

fun SynchronizedItems.Valorization.collectorFixture(
    collectorId: Int = 5,
    collectorLibelle: String = "Masterchef",
    collectorNumber: Int = 2,
    collectorPictoUrl: String? = null,
) = copy(
    collectors = collectors + ShoppingCart.Collector(
        collectorId = collectorId,
        collectorLibelle = collectorLibelle,
        collectorNumber = collectorNumber,
        collectorPictoUrl = collectorPictoUrl,
    ),
)
