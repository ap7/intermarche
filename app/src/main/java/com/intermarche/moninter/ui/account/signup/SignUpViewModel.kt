package com.intermarche.moninter.ui.account.signup

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.domain.account.*
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.internal.operators.completable.CompletableError
import io.reactivex.rxkotlin.plusAssign

class SignUpViewModel(accountService: AccountService,
                      private val storesManager: UserStoresManager,
                      form: FullFormModel,
                      var shouldResetSignUpFlow: Boolean) : FullFormViewModel(accountService, form) {

    val isProgressButtonEnabledWithStyle = ObservableBoolean(false)

    override val isCreation: Boolean = true

    fun observePreferredStore(): Maybe<Store> = storesManager.getStoreOrError()
            .toMaybe()
            .onErrorComplete()

    fun validateCredentials(captchaToken: String?): Completable {
        val account = AccountRequestBuilder.createAccountRequest {
            email = form.email
            password = form.password
        }
        return accountService.validateFields(account, captchaToken)
                .onErrorResumeNext(this::handleError)
    }

    override fun sendRequest(account: AccountRequest): Completable {
        return accountService.createAccount(account)
    }
}
