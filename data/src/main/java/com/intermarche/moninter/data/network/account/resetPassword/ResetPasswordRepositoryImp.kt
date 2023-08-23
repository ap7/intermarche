package com.intermarche.moninter.data.network.account.resetPassword

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.ResetPasswordActivationError
import com.intermarche.moninter.domain.account.ResetPasswordRepository
import com.intermarche.moninter.domain.account.TokenNewPasswordNotValidError
import io.reactivex.Completable
import io.reactivex.Single

class ResetPasswordRepositoryImp(private val accountApi: AccountApi, private val gson: Gson) :
    ResetPasswordRepository {
    companion object {
        const val EMAIL_NOT_FOUND_ERROR_CODE = "EMAIL_NOT_FOUND"
        const val USER_NOT_ACTIVATED_CODE = "USER_NOT_ACTIVATED"
        const val TOKEN_NOT_VALID_CODE = "TOKEN_NOT_VALID"
    }

    override fun resetPasswordRequest(email: String): Single<String> {
        return accountApi.requestRestPassword(EmailRequestJson(email))
            .toSingleDefault(email)
            .onErrorResumeNext { throwable ->
                return@onErrorResumeNext if (throwable is BadRequestException) {
                    when (throwable.getErrorCode(gson)) {
                        EMAIL_NOT_FOUND_ERROR_CODE -> Single.just(email)
                        USER_NOT_ACTIVATED_CODE -> Single.error(ResetPasswordActivationError(email))
                        else -> Single.error(UnexpectedException(throwable.errorBody ?: ""))
                    }
                } else {
                    Single.error(UnexpectedException(throwable))
                }
            }
    }

    override fun setNewPassword(token: String, password: String): Completable {
        return accountApi.requestNewPassword(NewPasswordRequestJson(token, password))
            .onErrorResumeNext { throwable ->
                return@onErrorResumeNext Completable.error(
                    if (throwable is BadRequestException) {
                        if (throwable.getErrorCode(gson) == TOKEN_NOT_VALID_CODE) {
                            TokenNewPasswordNotValidError()
                        } else {
                            throwable
                        }
                    } else {
                        UnexpectedException(throwable)
                    },
                )
            }
    }
}

fun BadRequestException.getErrorCode(gson: Gson): String? {
    val errorBody = this.errorBody
    return if (errorBody != null) {
        gson.fromJson(errorBody, ErrorJson::class.java).errors?.firstOrNull()?.code
    } else {
        null
    }
}
