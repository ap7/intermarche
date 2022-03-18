package com.intermarche.moninter.ui.account.signup

import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable
import io.reactivex.Maybe

class SignUpViewModel(
    accountService: AccountService,
    private val storesManager: UserStoresManager,
    form: FullFormModel,
    var shouldResetSignUpFlow: Boolean
) : FullFormViewModel(accountService, form) {

    val isProgressButtonEnabledWithStyle = ObservableBoolean(false)

    override val isCreation: Boolean = true

    fun observePreferredStore(): Maybe<Store> = storesManager.getStoreOrError()
        .toMaybe()
        .onErrorComplete()

    fun validateCredentials(captchaToken: String?): Completable {
        val account = AccountRequestBuilder.createAccountRequest {
            email = form.email?.asMailInput()
            password = form.password
        }
        return accountService.validateFields(account, captchaToken)
            .onErrorResumeNext(this::handleError)
    }

    override fun sendRequest(account: AccountRequest): Completable {
        return accountService.createAccount(account)
    }
}
