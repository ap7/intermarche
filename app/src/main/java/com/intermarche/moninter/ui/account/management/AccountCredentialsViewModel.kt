package com.intermarche.moninter.ui.account.management

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import io.reactivex.Completable

class AccountCredentialsViewModelFactory(private val accountService: AccountService,
                                         private val userProfile: UserProfile) {
    fun supply() = AccountCredentialsViewModel(accountService, userProfile)
}

class AccountCredentialsViewModel(private val accountService: AccountService,
                                  val userProfile: UserProfile) : ViewModel() {


    var email = userProfile.getAccount()?.let { it.email }
    var newEmail: String? = null
    var currentPassword: String? = null
    var newPassword: String? = null
    var isModifyPasswordButtonEnabledWithStyle = ObservableBoolean(false)
    var isModifyEmailButtonEnabledWithStyle = ObservableBoolean(true)

    fun updateEmail(): Completable {
        val account = AccountRequestBuilder.createAccountRequest { email = newEmail }
        return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, account)
    }

    fun updatePassword(): Completable {
        val account = AccountRequestBuilder.createAccountRequest {
            oldPassword = this@AccountCredentialsViewModel.currentPassword
            password = this@AccountCredentialsViewModel.newPassword
        }
        return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, account)
    }
}
