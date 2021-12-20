package com.intermarche.moninter.domain.store.delivery

import android.os.Parcelable
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.store.Store.AccessMode
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Parcelize
data class DeliveryMethods(
        val isLoyaltyActive: Boolean = false,
        val isDiscountActive: Boolean = false,
        val deliveryMethods: Map<AccessMode, DeliveryMethod> = mapOf(),
        val shoppingCart: FilledSynchronizedItems? = null,
        val conflict: CheckoutConflicts? = null) : Parcelable

@Parcelize
data class DeliveryMethod(
        val accessMode: AccessMode,
        val deliveryType: String,
        val serviceStatus: ServiceStatus?,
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
        val floorType: Int,
        val hasVolumeExtraCost: Boolean,
        val volumeExtraCostAmount: Double,
        val volumeExtraCost: Int,
        val daysList: List<Day>,
        val paymentsList: List<PaymentOption>,
        val hasMobileParking: Boolean,
        val isMovingForThePlanet: Boolean,
        val serviceProvidersMetaData: List<ServiceProviderMetaData>? = null,
        val errors: Set<Error> = emptySet()) : Parcelable {


    enum class ServiceStatus { ACTIVE, TEMPORARILY_UNAVAILABLE, IS_NOT_SERVED }

    @Parcelize
    data class PaymentOption(val method: Method,
                             val type: Type,
                             val isBlockingOrderAmount: Boolean,
                             val maxOrderAmount: Double,
                             val isBlockingFirstOrderAmount: Boolean,
                             val maxFirstOrderAmount: Double,
                             val isBlockingAlcoholOrderAmount: Boolean,
                             val maxAlcoholOrderAmount: Double,
                             val paymentCardsList: List<PaymentCard>) : Parcelable {
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY }
        enum class Method { CARD, CHECK }
        enum class PaymentCard { CB, VISA, MASTERCARD, AMEX }
    }

    @Parcelize
    data class Day(val date: LocalDate, val timeSlots: List<TimeSlot>) : Parcelable {

        fun getClosedRayons(): List<RayonTimeSlot> {
            return timeSlots.flatMap {
                it.rayonTimeSlots ?: emptyList()
            }.filter {
                it.open == false
            }.distinctBy {
                it.id
            }
        }

    }


    @Parcelize
    data class TimeSlot(val start: ZonedDateTime,
                        val end: ZonedDateTime,
                        val id: Int,
                        val fees: Double,
                        val minFees: Double? = null,
                        val serviceProviders: List<ServiceProvider> = emptyList(),
                        val type: PeriodType,
                        val status: Status,
                        val rayonTimeSlots: List<RayonTimeSlot> = emptyList(),
                        val freeShipping: Boolean) : Parcelable {
        enum class PeriodType { NORMAL, INCREASED, PROMO }
        enum class Status { AVAILABLE, UNAVAILABLE, FULL, HOLIDAY }
    }

    @Parcelize
    data class ServiceProvider(val id: String,
                               val minFees: Double?,
                               val privateData: String?,
                               val deliveryCost: DeliveryCost) : Parcelable

    @Parcelize
    data class ServiceProviderMetaData(val idServiceProvider: String,
                                       val image: String?,
                                       val label: String?,
                                       val description: String?,
                                       val partnerType : PartnerType?) : Parcelable

    @Parcelize
    data class RayonTimeSlot(val id: Int,
                             val labelRayon: String?,
                             val productsIds: List<String>?,
                             val open: Boolean?) : Parcelable

    @Parcelize
    data class DeliveryCost(val locationFees: Double,
                            val volumeFees: Double,
                            val totalCost: Double,
                            val cost: Double) : Parcelable


    sealed class Error() : Parcelable {
        @Parcelize
        data class VolumeConflict(val authorizedVolume: Int): Error()
        @Parcelize
        data class AuthorizedPaymentTypes(val authorizedPaymentTypes: List<PaymentOption.Type>): Error()
    }
}

@Parcelize
data class NextTimeSlot(val timeSlot: DeliveryMethod.TimeSlot,
                        val accessMode: AccessMode) : Parcelable

data class Fee(val type: Type, val amount: Amount) {
    enum class Type { PREPARATION, DELIVERY, VOLUME, LOCATION }
}

data class Amount(val value: Double, val isFree: Boolean = false)


enum class PartnerType {
    INTERNE, COLLABORATIF, PROFESSIONNEL
}
