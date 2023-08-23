package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.PaymentCard
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.PaymentOption.Type

class PaymentMethodUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
) {
    val hasItmDeliveries get() = checkoutInfosRepository.checkoutData.deliveries.itmDeliveryMethods != null

    val pickedPackages get() = checkoutInfosRepository.checkoutData.pickedPackages

    val paymentTypes: List<Type>
        get() {
            return checkoutInfosRepository.checkoutData.getMethod()?.paymentsList?.map { it.type }
                ?: checkoutInfosRepository.checkoutData.deliveries.defaultPaymentTypes
                ?: emptyList()
        }

    val paymentCards: List<PaymentCard>
        get() {
            return checkoutInfosRepository.checkoutData.getMethod()?.paymentsList?.firstOrNull {
                !it.acceptedPaymentCards.isNullOrEmpty()
            }?.acceptedPaymentCards ?: emptyList()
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

    fun clearPaymentChoices() {
        val data = checkoutInfosRepository.checkoutData
        checkoutInfosRepository.updateData(data.copy(paymentType = null))
    }
}
