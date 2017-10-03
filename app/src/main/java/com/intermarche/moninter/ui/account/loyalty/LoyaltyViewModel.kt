package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.data.LocalPreferences
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.account.AccountBuilder
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.network.account.AccountService
import com.intermarche.moninter.network.account.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyCreationFormModel.OptinValue
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.internal.operators.completable.CompletableError

class LoyaltyViewModel(private val accountService: AccountService,
                       private val userPreferences: LocalPreferences,
                       val form: LoyaltyCreationFormModel,
                       val countries: List<Country>,
                       val genders: List<Gender>,
                       val optinValues: List<OptinValue>,
                       var shouldResetLoyaltyFlow: Boolean) {


    fun observePreferredStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userPreferences.getStore()!!) }
    }

    fun validateCredentials(): Completable {
        val account = AccountBuilder.createAccount {
            email = form.email
            password = form.password
        }
        return accountService.validateFields(account).onErrorResumeNext(this::handleError)
    }

    fun createAccount(): Completable {
        val account = AccountBuilder.createAccount {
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
                if (isMobilePhone(it, form.country?.code)) {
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

    private fun isMobilePhone(number: String, countryCode: String?): Boolean {
        return countryCode == "FRA" && (number[1] == '6' || number[1] == '7')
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

    class LoyaltyCreationFormModel(private val defaultCountry: Country?) {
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