package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationRepository
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationResponse
import com.intermarche.moninter.domain.payment.PaymentRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

class GetOrderValidationUseCase(private val paymentRepository: PaymentRepository,
                                private val orderValidationRepository: OrderValidationRepository,
                                private val onlinePreferences: OnlinePreferences) {

    fun validateOrder(token: String): Single<OrderValidationResponse> {
        return if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            val rcId = onlinePreferences.getAuthProfile()?.accountId
            rcId?.let {
                orderValidationRepository.validateOrder(token, it)
            } ?: Single.error(Throwable("no account found"))
        } else paymentRepository.getCommandValidation(token)
    }

}