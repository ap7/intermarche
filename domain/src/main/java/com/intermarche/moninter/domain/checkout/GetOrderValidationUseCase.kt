package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationRepository
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable

class GetOrderValidationUseCase(
        private val paymentRepository: PaymentRepository,
        private val orderValidationRepository: OrderValidationRepository,
        private val onlinePreferences: OnlinePreferences,
        private val cartSyncer: ShoppingCartSyncer,
        private val checkoutInfosRepository: CheckoutInfosRepository
    ) {

    fun validateOrder(token: String): Completable {
        return if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
            rcId?.let {
                orderValidationRepository.validateOrder(token, it)
                    .flatMapCompletable {
                        checkoutInfosRepository.setOrderRecap(it)
                        orderWasPaid()
                    }
            } ?: Completable.error(Throwable("no account found"))
        } else {
            paymentRepository.getCommandValidation(token)
                .flatMapCompletable {
                    checkoutInfosRepository.setOrderRecap(null, it.commandId)
                        orderWasPaid()
                }
        }
    }

    /**
     * Finalise payment for PayBox scenario.
     */
    fun orderWasPaid(orderData: OrderData?, orderId: String?): Completable {
        checkoutInfosRepository.setOrderRecap(orderData, orderId)
        return orderWasPaid()
    }

    private fun orderWasPaid(): Completable {
        return cartSyncer.clearData()
            .onErrorComplete()
            .doOnComplete { onlinePreferences.removeConsentAnimation() }
    }

}
