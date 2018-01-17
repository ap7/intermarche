package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.threeten.bp.LocalDate

data class CheckoutMethods(
        val isLoyaltyActive: Boolean,
        val isDiscountActive: Boolean,
        val deliveryMethods: Map<AccessMode, DeliveryMethod>
)

data class DeliveryMethod(
        val accessMode: Store.AccessMode,
        val serviceStatus: String?,
        val volumeFees: Double,
        val locationFees: Double,
        val minAmount: Double,
        val firstDeliveryMsg: String?,
        val smallCartThreshold: Int,
        val bigCartThreshold: Int,
        val smallCartNormalPricing: Double,
        val normalCartNormalPricing: Double,
        val bigCartNormalPricing: Double,
        val smallCartIncreasedPricing: Double,
        val normalCartIncreasedPricing: Double,
        val bigCartIncreasedPricing: Double,
        val smallCartPromoPricing: Double,
        val normalCartPromoPricing: Double,
        val bigCartPromoPricing: Double,
        val hasLocationExtraCost: Boolean,
        val locationExtraCostAmount: Double,
        val floorType: Int?,
        val hasVolumeExtraCost: Boolean,
        val volumeExtraCostAmount: Double,
        val daysList: List<Day>,
        val paymentsList: List<PaymentOption>,
        val hasMobileParking: Boolean) {


    data class PaymentOption(val method: Method,
                             val type: Type,
                             val isBlockingOrderAmount: Boolean,
                             val maxOrderAmount: Double,
                             val isBlockingFirstOrderAmount: Boolean,
                             val maxFirstOrderAmount: Double,
                             val isBlockingAlcoholOrderAmount: Boolean,
                             val maxAlcoholOrderAmount: Double,
                             val paymentCardList: List<String>) {
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY }
        enum class Method { CARD, CHECK }
    }

    data class Day(val date: LocalDate, val timeSlots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val date: LocalDate,
                                                       val start: String,
                                                       val end: String,
                                                       val id: Int?,
                                                       val fees: Double,
                                                       val type: PeriodType,
                                                       val status: Status,
                                                       val freeShipping: Boolean) {
        enum class PeriodType { NORMAL, INCREASED, PROMO }
        enum class Status { AVAILABLE, UNAVAILABLE, FULL, HOLIDAY }
    }
}

data class Fee(val type: Type, val amount: Amount) {
    enum class Type { PREPARATION, DELIVERY, VOLUME, LOCATION }
}

data class Amount(val value: Double, val isFree: Boolean = false)
