package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.infoscard

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import java.lang.Double.max

class DeliveryPricingDelegate(
    private val deliveryMethod: DeliveryMethod,
    private val firstDeliveryOfferedThreshold: Double?
) {
    data class PriceByCartSize(
        val price: Double,
        val hasDeliveryCostsConditions: Boolean,
        val lowThreshold: Double,
        val highThreshold: Double
    )

    val pricing = buildDeliveryCostPricing()

    val allFreePricing = pricing.lastOrNull()?.takeIf { pricing.size == 1 && it.price == 0.0 }

    internal fun buildDeliveryCostPricing(): List<PriceByCartSize> {
        with(deliveryMethod) {
            val extraCosts = volumeFees + locationFees
            val pricings = listOf(
                PriceByCartSize(
                    price = smallCartNormalPricing + extraCosts,
                    hasDeliveryCostsConditions = (
                        smallCartIncreasedPricing != smallCartNormalPricing ||
                            smallCartPromoPricing != smallCartNormalPricing
                        ),
                    lowThreshold = deliveryMethod.minAmount,
                    highThreshold = deliveryMethod.smallCartThreshold.toDouble(),
                ),
                PriceByCartSize(
                    price = deliveryMethod.normalCartNormalPricing + extraCosts,
                    hasDeliveryCostsConditions = (
                        normalCartIncreasedPricing != normalCartNormalPricing &&
                            normalCartPromoPricing != normalCartNormalPricing
                        ),
                    lowThreshold = deliveryMethod.smallCartThreshold.toDouble(),
                    highThreshold = deliveryMethod.bigCartThreshold.toDouble()
                ),
                PriceByCartSize(
                    price = deliveryMethod.bigCartNormalPricing + extraCosts,
                    hasDeliveryCostsConditions = (
                        bigCartIncreasedPricing != bigCartNormalPricing &&
                            bigCartPromoPricing != bigCartNormalPricing
                        ),
                    lowThreshold = deliveryMethod.bigCartThreshold.toDouble(),
                    highThreshold = Double.MAX_VALUE
                ),
            ).fold(mutableListOf<PriceByCartSize>()) { acc, pricing ->
                acc.lastOrNull()?.takeIf { it.price == pricing.price }?.let { lowerPricing ->
                    acc.set(
                        acc.size - 1,
                        lowerPricing.copy(
                            hasDeliveryCostsConditions = (
                                lowerPricing.hasDeliveryCostsConditions ||
                                    pricing.hasDeliveryCostsConditions
                                ),
                            highThreshold = pricing.highThreshold
                        )
                    )
                } ?: run {
                    acc.add(pricing)
                }
                acc
            }

            addFreeFirstDeliveryAndUpdateList(pricings)

            return pricings.filter { it.lowThreshold != it.highThreshold }
        }
    }

    private fun addFreeFirstDeliveryAndUpdateList(pricings: MutableList<PriceByCartSize>) {
        firstDeliveryOfferedThreshold?.let {
            val freeThreshold = max(deliveryMethod.minAmount, it)

            val freePricing = PriceByCartSize(
                price = 0.0,
                hasDeliveryCostsConditions = false,
                lowThreshold = freeThreshold,
                highThreshold = Double.MAX_VALUE
            )

            val p1 = pricings.indexOfFirst { pricing -> pricing.highThreshold > freeThreshold }
            if (p1 == -1) {
                pricings.add(freePricing)
            } else {
                pricings.set(
                    p1,
                    pricings[p1].copy(
                        highThreshold = freePricing.lowThreshold
                    )
                )
                for (i in (pricings.size - 1) downTo (p1 + 1)) {
                    pricings.removeAt(i)
                }
                pricings.add(freePricing)
            }
        }
    }
}
