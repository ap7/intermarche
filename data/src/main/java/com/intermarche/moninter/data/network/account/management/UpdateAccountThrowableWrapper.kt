package com.intermarche.moninter.data.network.account.management

import com.google.gson.Gson
import com.intermarche.moninter.domain.ApiException
import com.intermarche.moninter.domain.account.AlreadyUsedEmailException
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidCardException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.UpdateAccountException
import com.intermarche.moninter.domain.utils.buildGson
import timber.log.Timber

@Suppress("TooGenericExceptionCaught")
fun wrapUpdateError(throwable: Throwable): Throwable {
    (throwable as? ApiException)?.errorBody?.let { errorBody ->
        try {
            val gson = buildGson()
            return gson.fromJson(
                errorBody,
                AccountErrorJson::class.java,
            ).message?.let { apiMessage ->
                UpdateAccountException(apiMessage, "", throwable)
            } ?: manageUpdateAccountError(gson, throwable, errorBody)
        } catch (e: Exception) {
            Timber.w(e)
        }
    }
    return throwable
}

private fun manageUpdateAccountError(
    gson: Gson,
    throwable: ApiException,
    errorBody: String,
): Throwable {
    return gson.fromJson(errorBody, AccountErrorWrapperJson::class.java)?.errors?.let {
        it.firstOrNull()?.let { errorJson ->
            when (errorJson.code) {
                InvalidEmailException.ERROR_CODE -> InvalidEmailException()
                InvalidCardException.ERROR_CARD_ALREADY_USED_CODE ->
                    InvalidCardException()
                InvalidEmailException.ERROR_EMAIL_ALREADY_USED_CODE -> {
                    AlreadyUsedEmailException()
                }
                EmailDomainNotAcceptedException.ERROR_CODE -> {
                    EmailDomainNotAcceptedException()
                }
                else -> UpdateAccountException(
                    apiErrorMessage = errorJson.message ?: "",
                    apiErrorCode = errorJson.code ?: "",
                    cause = throwable,
                )
            }
        } ?: throwable
    } ?: throwable
}
