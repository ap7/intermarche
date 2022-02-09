package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.checkout.OnlinePaymentNotRecommendedException.Companion.ROOT_CAUSE_KEY
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper

class ValidationErrorMapper(val gson: Gson) : ErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return if (throwable is BadRequestException) {
            val errorObject =
                gson.fromJson(throwable.errorBody, ErrorJson::class.java).errors?.firstOrNull()
            getBadRequestException(errorObject?.code, errorObject?.message, throwable)
        } else {
            throwable
        }
    }

    private fun getBadRequestException(
        errorCode: String?,
        errorMessage: String?,
        throwable: BadRequestException
    ): Throwable {
        return when (errorCode) {
            "INVALID_ORDER_SNAPSHOT" -> InvalidOrderSnapshotException(throwable)

            "REFUSED_PAYMENT" -> RefusedPaymentException(throwable)

            "ONLINE_PAYMENT_NOT_SUPPORTED" -> OnlinePaymentNotSupportedException(throwable)

            "SESSION_EXPIRED",
            "PAYMENT_SESSION_EXPIRED" -> PaymentSessionExpiredException(throwable)

            "REFUSED_PAYMENT_CARD" -> RefusedPaymentCardException(throwable)

            "INVALID_PAYMENT_CARD" -> InvalidPaymentCardException(throwable)

            "DUPLICATED_PAYMENT" -> DuplicatedPaymentException(throwable)

            "ORDER_ALREADY_CREATED" -> OrderAlreadyCreatedException(throwable)

            "ONLINE_PAYMENT_NOT_RECOMMENDED" -> {
                val cause = errorMessage?.let { getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY)
                OnlinePaymentNotRecommendedException(
                    if (cause != null) getBadRequestException(cause, null, throwable) else throwable
                )
            }

            else -> throwable
        }
    }
}

class PaylineTransactionRefusedException(throwable: Throwable) : Exception(throwable)
class InvalidOrderSnapshotException(throwable: Throwable) : Exception(throwable)
class RefusedPaymentException(throwable: Throwable) : Exception(throwable)
class OnlinePaymentNotSupportedException(throwable: Throwable) : Exception(throwable)
class SessionExpiredException(throwable: Throwable) : Exception(throwable)
class RefusedPaymentCardException(throwable: Throwable) : Exception(throwable)
class InvalidPaymentCardException(throwable: Throwable) : Exception(throwable)
class OnlinePaymentNotRecommendedException(throwable: Throwable) : Exception(throwable) {
    companion object {
        const val ROOT_CAUSE_KEY = "cause"
    }
}
class DuplicatedPaymentException(throwable: Throwable) : Exception(throwable)
class PaymentSessionExpiredException(throwable: Throwable) : Exception(throwable)
class OrderAlreadyCreatedException(throwable: Throwable) : Exception(throwable)
