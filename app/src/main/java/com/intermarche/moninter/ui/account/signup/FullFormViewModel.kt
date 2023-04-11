package com.intermarche.moninter.ui.account.signup

import androidx.annotation.UiThread
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.data.network.account.management.NetworkAccountService
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.EmailDomainNotAcceptedException
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import proguard.annotation.Keep

abstract class FullFormViewModel(
    val form: FullFormModel,
    val backgroundDispatcher: CoroutineDispatcher
) : ViewModel() {
    companion object {
        private const val USER_NOT_ACTIVATED_ERROR_CODE = "USER_NOT_ACTIVATED"
        private const val EMAIL_ALREADY_USED_ERROR_CODE = "EMAIL_ALREADY_USED"
        private const val NOT_ACTIVE_ACCOUNT_ERROR_CODE = "erreur.compte.inactif"
    }

    abstract val isCreation: Boolean

    private val _accountCreationState = MutableSharedFlow<SingleEvent>()
    val accountCreationState: SharedFlow<SingleEvent> = _accountCreationState

    fun setupForm() {
        form.setupForm()
    }

    interface Listener {
        fun onMissingMandatoryInfoError()
        fun onCountryChanged(country: Account.Country)
    }

    private val onChangeCountry: (Account.Country?) -> Unit = { country ->
        country?.let {
            listener?.onCountryChanged(it)
        }
    }

    init {
        form.onCountryChanged = onChangeCountry
    }

    var listener: Listener? = null

    val isLoading = ObservableBoolean()

    @UiThread
    private fun isFormValid(): Boolean = if (!form.validator.validateForm()) {
        listener?.onMissingMandatoryInfoError()
        false
    } else true

    fun submitForm() {
        if (!isFormValid()) {
            return
        }
        viewModelScope.launch(backgroundDispatcher) {
            isLoading.set(true)
            createAccount()
                .onSuccess {
                    isLoading.set(false)
                    _accountCreationState.emit(SingleEvent.AccountCreationSuccess)
                }
                .onFailure {
                    isLoading.set(false)
                    _accountCreationState.emit(SingleEvent.AccountCreationFailure(it))
                }
        }
    }

    val liveLinkClick = MutableLiveData<String>()

    fun onPartnersLinkClicked() {
        liveLinkClick.value = getStringI18N(R.string.optin_account_creation_form_partners_link)
    }

    abstract suspend fun sendRequest(account: AccountRequest): Result<Unit>

    internal suspend fun createAccount(): Result<Unit> {
        val account = AccountRequestBuilder.createAccountRequest {
            loyaltyCardNumber = form.loyaltyCardNumber
            loyaltyStoreId = form.loyaltyStoreId
            storeId = form.storeId
            isPro = form.isPro
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            email = form.email
            password = form.password
            birthDate = form.birthDate
            if (form.companyId != null && form.companyName != null) {
                corporation {
                    companyId = form.companyId!!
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

            nif = form.nif

            optins {
                emailPartner = form.optinEmailPartner ?: false
                smsPartner = form.optinSmsPartner ?: false
                emailItm = form.optinEmailItm
                smsItm = form.optinSmsItm
                if (FeatureFlippingConfig.isOptinPostalAddressEnabled()) {
                    mail = form.optinMail
                }
            }
            optouts {
                // If checked then optout -> false otherwise it's true (in reverse)
                communication = form.optoutCommunications?.not() ?: true
            }
        }
        return sendRequest(account)
            .recoverCatching {
                val throwable = handleError(it)
                throw throwable
            }
    }

    protected fun handleError(t: Throwable): Throwable {
        return when (t) {
            is NetworkAccountService.FieldValidationException -> {
                when (t.code) {
                    EMAIL_ALREADY_USED_ERROR_CODE -> {
                        EmailAlreadyExistException()
                    }
                    InvalidEmailException.ERROR_CODE -> {
                        InvalidEmailException()
                    }
                    NOT_ACTIVE_ACCOUNT_ERROR_CODE, USER_NOT_ACTIVATED_ERROR_CODE -> {
                        InactiveAccountException()
                    }
                    EmailDomainNotAcceptedException.ERROR_CODE -> {
                        EmailDomainNotAcceptedException()
                    }
                    else -> UnexpectedAccountException()
                }
            }
            else -> UnexpectedAccountException()
        }
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object AccountCreationSuccess : SingleEvent()

        @Keep
        data class AccountCreationFailure(val throwable: Throwable) : SingleEvent()
    }
}

class EmailAlreadyExistException : Exception()
class InactiveAccountException : Exception()
class UnexpectedAccountException(message: String? = null) : Exception(message)
