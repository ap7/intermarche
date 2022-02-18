package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.AccountIdentityApi
import com.intermarche.moninter.data.network.account.entity.UpdateEmailRequest
import com.intermarche.moninter.data.network.account.entity.UpdatePasswordRequest
import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.account.AccountIdentityRepository

class AccountIdentityRepositoryImpl(private val accountIdentityApi: AccountIdentityApi) :
    AccountIdentityRepository {

    override suspend fun updateAccountEmail(userId: String, newEmail: String): Result<Unit> =
        executeSafeApiResponse {
            accountIdentityApi.updateAccountEmail(
                userId = userId,
                updateEmailRequest = UpdateEmailRequest(newEmail)
            )
        }

    override suspend fun updateAccountPassword(
        userId: String,
        oldPassword: String,
        newPassword: String
    ): Result<Unit> =
        executeSafeApiResponse {
            accountIdentityApi.updateAccountPassword(
                userId = userId,
                updatePasswordRequest = UpdatePasswordRequest(oldPassword, newPassword)
            )
        }
}
