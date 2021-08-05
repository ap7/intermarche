package com.intermarche.moninter.data.network.account.restPasword

import com.google.gson.Gson
import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.account.ResetPasswordActivationError
import com.intermarche.moninter.domain.account.ResetPasswordRepository
import io.reactivex.Single

class ResetPasswordRepositoryImp(private val accountApi: AccountApi, private val gson: Gson) : ResetPasswordRepository {
    companion object {
        const val EMAIL_NOT_FOUND_ERROR_CODE = "EMAIL_NOT_FOUND"
        const val USER_NOT_ACTIVATED_CODE = "USER_NOT_ACTIVATED"
    }

    override fun resetPasswordRequest(email: String): Single<String> {
        return accountApi.requesetRestPassword(EmailRequestJson(email))
                .toSingleDefault(email)
                .onErrorResumeNext { throwable ->
                    return@onErrorResumeNext if (throwable is BadRequestException) {
                        val errorBody = throwable.errorBody
                        if (errorBody != null) {
                            when (gson.fromJson(errorBody, ErrorJson::class.java).errors?.firstOrNull()?.code) {
                                EMAIL_NOT_FOUND_ERROR_CODE -> Single.just(email)
                                USER_NOT_ACTIVATED_CODE -> Single.error(ResetPasswordActivationError(email))
                                else -> Single.error(UnexpectedException(errorBody))
                            }
                        } else {
                            Single.error(UnexpectedException(throwable))
                        }
                    } else {
                        Single.error(throwable)
                    }
                }
    }
}