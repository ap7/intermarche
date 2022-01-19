package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper

class ValidationErrorMapper(val gson: Gson) : ErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return if (throwable is BadRequestException) {
            getError(throwable)
        } else {
            throwable
        }
    }

    private fun getError(throwable: BadRequestException): Throwable {
        val errorObject =
            gson.fromJson(throwable.errorBody, ErrorJson::class.java).errors?.firstOrNull()
        return when (errorObject?.code) {
            // legacy 400 case
            "PAYLINE_TRANSACTION_REFUSED" -> {
                PaylineTransactionRefusedException(throwable)
            }

            // V2 400 cases
            "INVALID_ORDER_SNAPSHOT" -> {
                InvalidOrderSnapshotException(throwable)
            }

            "REFUSED_PAYMENT" -> {
                RefusedPaymentException(throwable)
            }

            "ONLINE_PAYMENT_NOT_SUPPORTED" -> {
                OnlinePaymentNotSupportedException(throwable)
            }

            "SESSION_EXPIRED" -> {
                SessionExpiredException(throwable)
            }

            "REFUSED_PAYMENT_CARD" -> {
                RefusedPaymentCardException(throwable)
            }

            "INVALID_PAYMENT_CARD" -> InvalidPaymentCardException(throwable)

            "ONLINE_PAYMENT_NOT_RECOMMENDED" -> OnlinePaymentNotRecommendedException(throwable)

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
class OnlinePaymentNotRecommendedException(throwable: Throwable) : Exception(throwable)
