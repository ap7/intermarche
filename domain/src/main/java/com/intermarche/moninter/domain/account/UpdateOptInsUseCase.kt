package com.intermarche.moninter.domain.account

import com.intermarche.moninter.domain.OnlinePreferences
import io.reactivex.Completable

class UpdateOptInsUseCase(private val accountService: AccountService,
                          private val onlinePreferences: OnlinePreferences) {

    fun execute(email: Boolean,
                sms: Boolean,
                mail: Boolean,
                shareDetails: Boolean): Completable = onlinePreferences.getAuthProfile()?.accountId?.let {
        accountService.updateAccount(onlinePreferences.getAuthProfile()?.accountId!!,
                                     AccountRequestBuilder.createAccount {
                                         optins {
                                             this.email = email
                                             this.sms = sms
                                             this.mail = mail
                                             this.shareDetails = shareDetails
                                         }
                                     })
    } ?: Completable.error(IllegalStateException("AuthProfile shouldn't be null"))
}