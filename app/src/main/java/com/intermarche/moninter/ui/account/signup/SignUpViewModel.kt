package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.data.network.account.AccountRequestBuilder
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.data.network.account.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.ui.Field.PhoneField
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.SignUpFormModel.OptinValue
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.internal.operators.completable.CompletableError


class SignUpViewModel(private val accountService: AccountService,
                      private val userPreferences: LocalPreferences,
                      val form: SignUpFormModel,
                      val countries: List<Country>,
                      val genders: List<Gender>,
                      val optinValues: List<OptinValue>,
                      var shouldResetSignUpFlow: Boolean) {


    fun observePreferredStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userPreferences.getDriveStore()!!) }
    }

    fun validateCredentials(): Completable {
        val account = AccountRequestBuilder.createAccount {
            email = form.email
            password = form.password
        }
        return accountService.validateFields(account).onErrorResumeNext(this::handleError)
    }

    fun createAccount(): Completable {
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
                if (PhoneField(form.country, false).isMobilePhone(it)) {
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
        return accountService.createAccount(account).onErrorResumeNext(this::handleError)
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

    class SignUpFormModel(private val defaultCountry: Country?) {
        var storeId: String? = null
        var isPro: Boolean = false
        var gender: Gender? = null
        var firstName: String? = null
        var lastName: String? = null
        var email: String? = null
        var password: String? = null
        var companyName: String? = null
        var siren: String? = null
        var address: String? = null
        var sublocality: String? = null
        var building: String? = null
        var postCode: String? = null
        var city: String? = null
        var country: Country? = defaultCountry
            set(value) {
                field = value ?: defaultCountry
            }
        var phone: String? = null
        var optinEmail: OptinValue? = null
        var optinSms: OptinValue? = null
        var optinMail: OptinValue? = null
        var optinShareDetails: OptinValue? = null

        data class OptinValue(val value: Boolean, val label: String) {
            override fun toString() = label
        }
    }
}

class EmailAlreadyExistException : Exception()
class InactiveAccountException : Exception()
class UnexpectedAccountException(message: String? = null) : Exception(message)