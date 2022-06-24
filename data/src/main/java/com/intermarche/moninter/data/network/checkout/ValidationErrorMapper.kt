package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException
import com.intermarche.moninter.domain.checkout.ValidationExceptionalPaymentRecommended
import com.intermarche.moninter.domain.checkout.ValidationOnlinePaymentNotRecommendedException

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
    ): Throwable = when (errorCode) {
        "ONLINE_PAYMENT_NOT_RECOMMENDED" ->
            ValidationOnlinePaymentNotRecommendedException(throwable, errorMessage)

        "EXCEPTIONAL_PAYMENT_RECOMMENDED" ->
            ValidationExceptionalPaymentRecommended(throwable, errorMessage)

        else -> ValidationBadRequestException(throwable)
    }
}
