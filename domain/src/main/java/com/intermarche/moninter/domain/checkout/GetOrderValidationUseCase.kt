package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationRepository
import com.intermarche.moninter.domain.checkout.newcheckout.getSuccessfulOrdersSellerIds
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Single
import java.util.concurrent.TimeUnit.MILLISECONDS

class GetOrderValidationUseCase(
        private val paymentRepository: PaymentRepository,
        private val orderValidationRepository: OrderValidationRepository,
        private val onlinePreferences: OnlinePreferences,
        private val shoppingCartRepository: ShoppingCartRepository,
        private val checkoutInfosRepository: CheckoutInfosRepository,
        private val errorMapper: ErrorMapper) {

    companion object {
        private const val VALIDATION_DEBOUNCE_TIME : Long = 1000
    }

    fun validateOrder(token: String): Completable {
        // If we already call validateOrder and received the validation, continue.
        if (checkoutInfosRepository.hasOrderRecap()) {
            return Completable.complete()
        }

        return if (FeatureFlippingConfig.isMkpV2Enabled()) {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
            rcId?.let {
                orderValidationRepository.validateOrder(token, it)
                        .onErrorResumeNext {
                            Single.error(errorMapper.getErrorFromException(it))
                        }
                        .toObservable()
                        .debounce(VALIDATION_DEBOUNCE_TIME, MILLISECONDS)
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
        val sellerIds = if (FeatureFlippingConfig.isMkpV2Enabled()) {
            checkoutInfosRepository.checkoutData.orderRecap?.getSuccessfulOrdersSellerIds()
        } else {
            listOf(ITM_SELLER_ID)
        }
        return shoppingCartRepository.clearSellersCarts(sellerIds ?: emptyList())
    }

    fun getAccountId(): String? {
        return onlinePreferences.getAuthProfile()?.accountId
    }

}
