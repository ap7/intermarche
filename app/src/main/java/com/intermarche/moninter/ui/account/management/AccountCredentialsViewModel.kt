package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.network.account.AccountRequestBuilder

import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.UserProfile
import io.reactivex.Completable

class AccountCredentialsViewModel(private val accountService: AccountService,
                                  val userProfile: UserProfile) {


    var email: String?
    var newEmail: String? = null

    init {
        email = userProfile.getAccount()!!.email
    }

    fun updateEmail(): Completable {
        AccountRequestBuilder.createAccount {
            email = newEmail
        }.let {
            return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, it)
        }
    }
}
