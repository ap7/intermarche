package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.ErrorMapper.Companion.getErrorTextValues
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException
import com.intermarche.moninter.domain.checkout.ValidationOnlinePaymentNotRecommendedException
import com.intermarche.moninter.domain.checkout.ValidationOnlinePaymentNotRecommendedException.Companion.ROOT_CAUSE_KEY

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
        return if (errorCode == "ONLINE_PAYMENT_NOT_RECOMMENDED") {
            val cause = errorMessage?.let { getErrorTextValues(it) }?.get(ROOT_CAUSE_KEY)
            ValidationOnlinePaymentNotRecommendedException(
                ValidationBadRequestException(
                    BadRequestException(
                        errorBody = throwable.errorBody,
                        throwable = throwable,
                        message = throwable.message ?: "",
                        code = cause,
                        traceId = throwable.traceId
                    )
                )
            )
        } else ValidationBadRequestException(throwable)
    }
}
