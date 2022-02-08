package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.getFees

class PaymentMethodUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository
) {
    val hasItmDeliveries get() = checkoutInfosRepository.checkoutData.deliveries.itmDeliveryMethods != null

    val itmFees: List<Fee>
        get() {
            val method = checkoutInfosRepository.checkoutData.getMethod()
            val selectedSlot = checkoutInfosRepository.checkoutData.getSlot()
            val serviceProvider = selectedSlot?.serviceProviders?.find {
                it.id == checkoutInfosRepository.checkoutData.chosenDeliveryProviderId
            }
            return if (method != null && selectedSlot != null)
                method.getFees(selectedSlot, serviceProvider)
            else emptyList()
        }

    val pickedPackages get() = checkoutInfosRepository.checkoutData.pickedPackages

    val paymentTypes: List<Type>
        get() {
            return checkoutInfosRepository.checkoutData.getMethod()?.paymentsList?.map { it.type }
                ?.distinct()
                ?: checkoutInfosRepository.checkoutData.deliveries.defaultPaymentTypes
                ?: emptyList()
        }

    val isPaymentFallbackAvailable
        get() =
            checkoutInfosRepository.checkoutData.getDeliveryType() in setOf(
                DeliveryType.DRIVE,
                DeliveryType.DRIVELIGHT,
                DeliveryType.DRIVEPIETON
            ) &&
                paymentTypes.contains(Type.ONLINE) &&
                (paymentTypes.contains(Type.PICKUP) || paymentTypes.contains(Type.TERMINAL))

    val paymentFallbackType
        get() = when {
            paymentTypes.contains(Type.TERMINAL) -> Type.TERMINAL
            paymentTypes.contains(Type.PICKUP) -> Type.PICKUP
            else -> null
        }

    fun getPaymentMethods(selectedPaymentType: Type?): List<DeliveryMethod.PaymentOption.Method> =
        checkoutInfosRepository.checkoutData.getMethod()?.paymentsList
            ?.filter { it.type == selectedPaymentType }?.map { it.method }?.distinct()
            ?: emptyList()

    fun getSelectedPaymentOption() =
        checkoutInfosRepository.checkoutData.getMethod()?.paymentsList?.firstOrNull { it.type == checkoutInfosRepository.checkoutData.paymentType }

    fun setPayment(
        paymentType: Type?,
        paymentCard: DeliveryMethod.PaymentOption.PaymentCard? = null
    ) {
        val data = checkoutInfosRepository.checkoutData
        if (data.paymentType != paymentType || data.paymentCard != paymentCard) {
            data.paymentType = paymentType
            data.paymentCard = paymentCard

            checkoutInfosRepository.updateData(data)
        }
    }

    fun getItmShippingFees(): Double {
        return itmFees.filter {
            it.type == DELIVERY || it.type == PREPARATION
        }.sumOf { it.amount.value }
    }
}
