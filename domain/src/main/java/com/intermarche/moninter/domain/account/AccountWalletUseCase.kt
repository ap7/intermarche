package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences
import io.reactivex.Single

class AccountWalletUseCase(
    val onlinePreferences: OnlinePreferences,
    val accountService: AccountService
) {

    fun observeMeansOfPayments(): Single<MeansOfPaymentResponse> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
        return if (rcId.isBlank()) {
            Single.error(NoAccountFound())
        } else accountService.getPELWalletUrl(rcId)
    }
}
