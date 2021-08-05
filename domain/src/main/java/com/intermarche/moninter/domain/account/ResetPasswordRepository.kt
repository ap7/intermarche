package com.intermarche.moninter.domain.account

import io.reactivex.Single

interface ResetPasswordRepository {
    fun resetPasswordRequest(email: String): Single<String>
}

class ResetPasswordActivationError(val email: String) : Throwable()