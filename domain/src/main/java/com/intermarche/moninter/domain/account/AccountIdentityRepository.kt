package com.intermarche.moninter.domain.account

interface AccountIdentityRepository {

    suspend fun updateAccountEmail(userId: String, newEmail: String): Result<Unit>

    suspend fun updateAccountPassword(
        userId: String,
        oldPassword: String,
        newPassword: String,
    ): Result<Unit>

    suspend fun verifyPasswordUpdatable(accountId: String): Result<Unit>
}
