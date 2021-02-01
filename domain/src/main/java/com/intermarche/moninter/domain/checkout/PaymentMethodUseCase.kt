package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.getFees
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class PaymentMethodUseCase(
        private val checkoutInfosRepository: CheckoutInfosRepository
) {
    val hasItmDeliveries get() = checkoutInfosRepository.checkoutData.deliveries.itmDeliveryMethods != null

    val itmFees: List<Fee> get() {
        val method = checkoutInfosRepository.checkoutData.getMethod()
        val selectedSlot = checkoutInfosRepository.checkoutData.getSlot()
        val serviceProvider = selectedSlot?.serviceProviders?.find {
            it.id == checkoutInfosRepository.checkoutData.chosenDeliveryProviderId }
        return if (method != null && selectedSlot != null)
            method.getFees(selectedSlot, serviceProvider)
        else emptyList()
    }

    val pickedPackages get() = checkoutInfosRepository.checkoutData.deliveries.mkpDeliveryMethods

    // TODO: update API for mkp only case.
    val paymentTypes: List<DeliveryMethod.PaymentOption.Type> get()
        = checkoutInfosRepository.checkoutData.getMethod()
                ?.paymentsList?.map { it.type }?.distinct()
            ?: emptyList()

    fun getPaymentMethods(selectedPaymentType: DeliveryMethod.PaymentOption.Type?): List<DeliveryMethod.PaymentOption.Method>
        = checkoutInfosRepository.checkoutData.getMethod()?.paymentsList
                ?.filter { it.type == selectedPaymentType }?.map { it.method }?.distinct()
            ?: emptyList()

    fun getPaymentCards(): List<DeliveryMethod.PaymentOption.PaymentCard> {
        if (FeatureFlippingConfig.isPaylineEnabled()) {
            return emptyList()
        } else {
            return checkoutInfosRepository.checkoutData.getMethod()?.paymentsList
                    ?.firstOrNull { it.type == DeliveryMethod.PaymentOption.Type.ONLINE }
                    ?.paymentCardsList
                    ?: emptyList()
        }
    }

    fun setPayment(paymentType: DeliveryMethod.PaymentOption.Type?, paymentCard: DeliveryMethod.PaymentOption.PaymentCard? = null) {
        val data = checkoutInfosRepository.checkoutData
        if (data.paymentType != paymentType || data.paymentCard != paymentCard) {
            data.paymentType = paymentType
            data.paymentCard = paymentCard

            checkoutInfosRepository.updateData(data)
        }
    }
}
