package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.EmailUnchangedError
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile

class AccountIdentityUseCases(
    private val userProfile: UserProfile,
    private val identityRepository: AccountIdentityRepository,
) {

    suspend fun updateEmail(newEmail: String): Result<Unit> =
        userProfile.getAuthProfile()?.accountId.takeUnless {
            it.isNullOrBlank()
        }?.let { userId ->
            if (newEmail.asMailInput()
                    .equals(userProfile.getAccount()?.email?.trim(), ignoreCase = true)
            ) {
                Result.failure(EmailUnchangedError())
            } else {
                identityRepository.updateAccountEmail(userId, newEmail)
            }
        } ?: Result.failure(NoAccountFound())

    suspend fun updatePassword(
        oldPassword: String,
        newPassword: String,
    ): Result<Unit> =
        userProfile.getAuthProfile()?.accountId.takeUnless {
            it.isNullOrBlank()
        }?.let {
            identityRepository.updateAccountPassword(
                userId = it, oldPassword = oldPassword, newPassword = newPassword,
            )
        } ?: Result.failure(NoAccountFound())

    suspend fun verifyPasswordUpdatable(): Result<Unit> {
        return userProfile.getAuthProfile()?.accountId.takeUnless {
            it.isNullOrBlank()
        }?.let {
            identityRepository.verifyPasswordUpdatable(it)
        } ?: Result.failure(NoAccountFound())
    }
}
