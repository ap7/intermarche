package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.domain.store.Store
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.internal.operators.completable.CompletableError


class SignUpViewModel(private val accountService: AccountService,
                      private val userPreferences: LocalPreferences,
                      val form: FullFormModel,
                      var shouldResetSignUpFlow: Boolean) {


    fun observePreferredStore(): Maybe<Store> {
        return Maybe.create { emitter -> userPreferences.getDriveStore()?.let { emitter.onSuccess(it) }.also { emitter.onComplete() } }
    }

    fun validateCredentials(): Completable {
        val account = AccountRequestBuilder.createAccount {
            email = form.email
            password = form.password
        }
        return accountService.validateFields(account).onErrorResumeNext(this::handleError)
    }

    fun createAccount(isMinimum: Boolean = false): Completable {
        val account = AccountRequestBuilder.createAccount {
            storeId = form.storeId
            isPro = form.isPro
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            email = form.email
            password = form.password
            if (form.siren != null && form.companyName != null) {
                corporation {
                    siren = form.siren!!
                    companyName = form.companyName!!
                }
            }
            address = form.address
            sublocality = form.sublocality
            building = form.building
            postCode = form.postCode
            city = form.city
            country = form.country

            form.phone?.let {
                if (it.isMobilePhone(form.country)) {
                    cellPhone = it
                } else {
                    phone = it
                }
            }

            optins {
                mail = form.optinMail?.value ?: false
                sms = form.optinSms?.value ?: false
                email = form.optinEmail?.value ?: false
                shareDetails = form.optinShareDetails?.value ?: false
            }
        }
        return accountService.createAccount(account, if (isMinimum) BuildConfig.PLATFORM_TAB_ID else null).onErrorResumeNext(this::handleError)
    }

    private fun handleError(t: Throwable): Completable {
        return when (t) {
            is FieldValidationException -> {
                when {
                    t.errors.find { it.code == "erreur.email.unique" } != null -> {
                        Completable.error(EmailAlreadyExistException())
                    }
                    t.errors.find { it.code == "erreur.compte.inactif" } != null -> {
                        Completable.error(InactiveAccountException())
                    }
                    else -> CompletableError(UnexpectedAccountException(t.errors.joinToString("\n") { "- ${it.message}" }))
                }
            }
            else -> CompletableError(UnexpectedAccountException())
        }
    }
}

class EmailAlreadyExistException : Exception()
class InactiveAccountException : Exception()
class UnexpectedAccountException(message: String? = null) : Exception(message)
class StoreNotSelectedException : Exception()
