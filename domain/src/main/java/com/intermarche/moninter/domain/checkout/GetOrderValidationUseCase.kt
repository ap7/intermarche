package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import io.reactivex.Completable
import io.reactivex.Single
import java.util.concurrent.TimeUnit.MILLISECONDS

class GetOrderValidationUseCase(
    private val orderValidationRepository: OrderValidationRepository,
    private val onlinePreferences: OnlinePreferences,
    private val shoppingCartRepository: ShoppingCartRepository,
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val errorMapper: ErrorMapper
) {

    companion object {
        private const val VALIDATION_DEBOUNCE_TIME: Long = 1000
    }

    fun validateOrder(token: String, isRetry: Boolean = false): Completable {
        // If we already call validateOrder and received the validation, continue.
        if (checkoutInfosRepository.hasOrderRecap()) {
            return Completable.complete()
        }

        return onlinePreferences.getAuthProfile()?.accountId?.let { rcId ->
            orderValidationRepository.validateOrder(token, rcId, isRetry)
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
    }

    /**
     * Finalise payment for PayBox scenario.
     */
    fun orderWasPaid(orderData: OrderData?, orderId: String?): Completable {
        checkoutInfosRepository.setOrderRecap(orderData, orderId)
        return orderWasPaid()
    }

    private fun orderWasPaid(): Completable {
        return shoppingCartRepository.clearSellersCarts(
            checkoutInfosRepository.checkoutData.orderRecap
                ?.getSuccessfulOrdersSellerIds()
                ?: emptyList()
        )
    }

    fun getAccountId(): String? {
        return onlinePreferences.getAuthProfile()?.accountId
    }
}
