package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences

class UpdateAccountInformationsUseCase(
    private val accountService: AccountService,
    private val onlinePreferences: OnlinePreferences,
) {
    suspend fun execute(accountRequest: AccountRequest): Result<Unit> {
        return onlinePreferences.getAuthProfile()?.accountId?.let { accountId ->
            accountService.updateAccount(accountId, accountRequest)
        } ?: Result.failure(NoAccountFound())
    }
}
