package com.intermarche.moninter.domain.account.wallet

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.store.user.NoLocalStoreIdFound
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository

class AccountWalletUseCase(
    private val onlinePreferences: OnlinePreferences,
    private val accountService: AccountService,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {

    suspend fun getAccountMeansOfPayments(): Result<String> {
        val firstName = onlinePreferences.getAccount()?.firstName ?: ""
        val lastName = onlinePreferences.getAccount()?.lastName ?: ""
        return if (firstName.isBlank() || lastName.isBlank()) {
            Result.failure(NoAccountFound())
        } else {
            userLocalStoreRepository.getLocalStore()?.id?.let { storeId ->
                onlinePreferences.getAuthProfile()?.accountId?.let { accountId ->
                    accountService.getPELWalletUrl(firstName, lastName, accountId, storeId)
                } ?: Result.failure(NoAccountFound())
            } ?: Result.failure(NoLocalStoreIdFound())
        }
    }
}
