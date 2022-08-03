package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.checkout.ErrorMapper
import com.intermarche.moninter.domain.checkout.ValidationBadRequestException

class ValidationErrorMapper(val gson: Gson) : ErrorMapper {

    override fun getErrorFromException(throwable: Throwable): Throwable {
        return if (throwable is BadRequestException) {
            ValidationBadRequestException(throwable)
        } else {
            throwable
        }
    }
}
