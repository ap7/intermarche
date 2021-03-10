package com.intermarche.moninter.ui.account.signup

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.data.network.account.management.NetworkAccountService.FieldValidationException
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isConsentManagementEnabled
import com.intermarche.moninter.tools.wording.WordingServiceImp
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.internal.operators.completable.CompletableError


class SignUpViewModel(private val accountService: AccountService,
                      private val storesManager: UserStoresManager,
                      override val form: FullFormModel,
                      var shouldResetSignUpFlow: Boolean) : FullFormViewModel {

    val isProgressButtonEnabledWithStyle = ObservableBoolean(false)

    interface Listener {
        fun onAccountCreated()
        fun onError(error: Throwable)
        fun onMissingMandatoryInfoError()
        fun onCountryChanged(country: Country)
    }

    private val onChangeCountry: ((Country?) -> Unit)? = { country ->
        country?.let {
            listener?.onCountryChanged(it)
        }
    }

    init {
        form.onCountryChanged = onChangeCountry
    }

    private val compositeDisposable = CompositeDisposable()

    var listener: Listener? = null

    override val isLoading = ObservableBoolean()

    override val isConsentManagementVisible: ObservableBoolean
        get() = ObservableBoolean(isConsentManagementEnabled())

    override fun validateForm() {
        if (!form.validator.validateForm()) {
            listener?.onMissingMandatoryInfoError()
            return
        }

        compositeDisposable += createAccount()
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ listener?.onAccountCreated() }, { listener?.onError(it) })
    }

    val liveLinkClick = MutableLiveData<String>()


    override fun onPartnersLinkClicked() {
        liveLinkClick.value = WordingServiceImp.getStringByName("optin_account_creation_form_partners_link")
    }

    override val isCreation: Boolean = true

    fun observePreferredStore(): Maybe<Store> = storesManager.getStoreOrError()
            .toMaybe()
            .onErrorComplete()

    fun validateCredentials(): Completable {
        val account = AccountRequestBuilder.createAccountRequest {
            email = form.email
            password = form.password
        }
        return accountService.validateFields(account).onErrorResumeNext(this::handleError)
    }

    // TODO migrate to private when activity minds its business
    internal fun createAccount(isMinimum: Boolean = false): Completable {
        val account = AccountRequestBuilder.createAccountRequest {
            storeId = form.storeId
            isPro = form.isPro
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            email = form.email
            password = form.password
            birthDate = form.birthDate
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

            if (!isConsentManagementEnabled()) {
                optins {
                    mail = form.optinMail ?: false
                    sms = form.optinSms ?: false
                    email = form.optinEmail ?: false
                    shareDetails = form.optinShareDetails ?: false
                    phone = if (form.phone?.isMobilePhone(form.country) == true) null else false
                    groupement = form.optinGroupement ?: false
                }
            } else {
                optins {
                    emailPartner = form.optinEmailPartner ?: false
                    smsPartner = form.optinSmsPartner ?: false
                    emailItm = form.optinEmailItm
                    smsItm = form.optinSmsItm
                }
                optouts {
                    //If checked then optout -> false otherwise it's true (in reverse)
                    communication = form.optoutCommunications?.not() ?: true
                }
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
                    t.errors.find { it.code == InvalidEmailException.ERROR_CODE } != null -> {
                        Completable.error(InvalidEmailException())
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
