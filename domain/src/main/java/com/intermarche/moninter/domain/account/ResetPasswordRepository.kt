package com.intermarche.moninter.domain.account

import io.reactivex.Completable
import io.reactivex.Single

interface ResetPasswordRepository {
    fun resetPasswordRequest(email: String): Single<String>
    fun setNewPassword(token: String, password: String): Completable
}

class ResetPasswordActivationError(val email: String) : Throwable()

class TokenNewPasswordNotValidError() : Throwable()
