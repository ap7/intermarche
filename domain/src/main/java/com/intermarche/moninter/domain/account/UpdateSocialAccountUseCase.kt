package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.store.user.NoLocalStoreIdFound
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository

class UpdateSocialAccountUseCase(
    private val accountService: AccountService,
    private val onlinePreferences: OnlinePreferences,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {
    suspend fun execute(accountRequest: AccountRequest): Result<Unit> {
        return userLocalStoreRepository.getLocalStore()?.id?.let { storeId ->
            onlinePreferences.getAuthProfile()?.accountId?.let { accountId ->
                accountService.updateSocialAccount(accountId, storeId, accountRequest)
            } ?: Result.failure(NoAccountFound())
        } ?: Result.failure(NoLocalStoreIdFound())
    }
}
