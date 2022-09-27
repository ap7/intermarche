package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type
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
                ?: checkoutInfosRepository.checkoutData.deliveries.defaultPaymentTypes
                ?: emptyList()
        }

    val fallbackPaymentOption: DeliveryMethod.PaymentOption?
        get() = checkoutInfosRepository.checkoutData.getMethod()?.let { deliveryMethod ->
            deliveryMethod.paymentsList.find {
                it.type == Type.TERMINAL || it.type == Type.PICKUP
            } ?: deliveryMethod.exceptionalPayments?.find {
                it.type == Type.TERMINAL || it.type == Type.PICKUP
            }
        }

    val isOnlinePayment: Boolean get() = selectedPaymentType == Type.ONLINE

    val selectedPaymentType: Type? get() = checkoutInfosRepository.checkoutData.paymentType

    fun getSelectedPaymentOption() =
        checkoutInfosRepository.checkoutData.getMethod()?.paymentsList
            ?.find { it.type == checkoutInfosRepository.checkoutData.paymentType }

    fun setPayment(paymentType: Type) {
        val data = checkoutInfosRepository.checkoutData
        data.paymentType = paymentType
        checkoutInfosRepository.updateData(data)
    }

    fun getItmShippingFees(): Double {
        return itmFees.filter {
            it.type == DELIVERY || it.type == PREPARATION
        }.sumOf { it.amount.value }
    }

    fun clearPaymentChoices() {
        val data = checkoutInfosRepository.checkoutData
        checkoutInfosRepository.updateData(data.copy(paymentType = null))
    }
}
