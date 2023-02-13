package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.EmailUnchangedError
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import kotlinx.coroutines.rx2.await

class AccountIdentityUseCases(
    private val accountService: AccountService,
    private val userProfile: UserProfile,
    private val identityRepository: AccountIdentityRepository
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
                val account = AccountRequestBuilder.createAccountRequest {
                    email = newEmail.asMailInput()
                }
                accountService.updateAccount(userId, account).toSingle {
                    Result.success(Unit)
                }.onErrorReturn { Result.failure(it) }.await()
            }
        } ?: Result.failure(NoAccountFound())

    suspend fun updatePassword(
        oldPassword: String,
        newPassword: String
    ): Result<Unit> =
        userProfile.getAuthProfile()?.accountId.takeUnless {
            it.isNullOrBlank()
        }?.let {
            identityRepository.updateAccountPassword(
                userId = it, oldPassword = oldPassword, newPassword = newPassword
            )
        } ?: Result.failure(NoAccountFound())

    suspend fun verifyPasswordUpdatable(): Result<Unit> {
        return userProfile.getAuthProfile()?.accountId.takeUnless {
            it.isNullOrBlank()
        }?.let {
            accountService.verifyPasswordUpdatable(it)
        } ?: Result.failure(NoAccountFound())
    }
}
