package com.intermarche.moninter.domain.account

import io.reactivex.Completable
import io.reactivex.Single

class ResetPasswordUseCase(private val resetPasswordRepository: ResetPasswordRepository) {
    fun requestResetPassword(email: String): Single<String> {
        return resetPasswordRepository.resetPasswordRequest(email.asMailInput())
    }

    fun setNewPassword(token: String, newPassword: String): Completable {
        return resetPasswordRepository.setNewPassword(token, newPassword)
    }
}
