package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.Store.AccessMode

class CheckoutMethods(
        val isLoyaltyActive: Boolean?,
        val isDiscountActive: Boolean?,
        val accessModes: Map<AccessMode, DeliveryMethod>
)

data class DeliveryMethod(
        val serviceStatus: String?,
        val volumeFees: Double?,
        val locationFees: Double?,
        val minAmount: Double = 0.0,
        val firstDeliveryMsg: String?,
        val smallCartThreshold: Int?,
        val bigCartThreshold: Int?,
        val smallCartNormalPricing: Double?,
        val normalCartNormalPricing: Double?,
        val bigCartNormalPricing: Double?,
        val smallCartIncreasedPricing: Double?,
        val normalCartIncreasedPricing: Double?,
        val bigCartIncreasedPricing: Double?,
        val smallCartPromoPricing: Double?,
        val normalCartPromoPricing: Double?,
        val bigCartPromoPricing: Double?,
        val hasLocationExtraCost: Boolean?,
        val locationExtraCostAmount: Double?,
        val floorType: Int?,
        val hasVolumeExtraCost: Boolean?,
        val volumeExtraCostAmount: String?,
        val daysList: List<Day>?,
        val paymentsList: List<PaymentMethod>?,
        val hasMobileParking: Boolean?) {


    data class PaymentMethod(val paymentMethod: String?,
                             val type: String?,
                             val isBlockingOrderAmount: Boolean?,
                             val maxOrderAmount: Double?,
                             val isBlockingFirstOrderAmount: Boolean?,
                             val maxFirstOrderAmount: Double?,
                             val isBlockingAlcoholOrderAmount: Boolean?,
                             val maxAlcoholOrderAmount: Double?,
                             val paymentCardList: List<String>?)

    data class Day(val date: String?, val timeSlots: List<TimeSlot>?)

    data class TimeSlot(val start: String?,
                        val end: String?,
                        val id: Int?,
                        val fees: Int?,
                        val type: String?,
                        val status: String?,
                        val freeShipping: Boolean?)
}