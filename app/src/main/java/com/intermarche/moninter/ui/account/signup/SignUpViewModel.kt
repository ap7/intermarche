package com.intermarche.moninter.ui.account.signup

import androidx.annotation.Keep
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.UpdateSocialAccountUseCase
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.domain.account.isAccountIncomplete
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Maybe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.rxCompletable
import kotlinx.coroutines.withContext

@Suppress("LongParameterList")
class SignUpViewModel(
    accountService: AccountService,
    private val storesManager: UserStoresManager,
    form: FullFormModel,
    private val emailActivationService: EmailActivationService,
    private val updateSocialAccountUseCase: UpdateSocialAccountUseCase,
    private val onlinePreferences: OnlinePreferences,
    private val cartsSyncerUseCase: CartsSyncerUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    var shouldResetSignUpFlow: Boolean
) : FullFormViewModel(accountService, form) {

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _prefillAddress = MutableSharedFlow<String>(replay = 1)
    val prefillAddress: SharedFlow<String> = _prefillAddress

    val isProgressButtonEnabledWithStyle = ObservableBoolean(false)
    var isSocialAccountCompletion = false

    override val isCreation: Boolean = true

    val isConnexionWithGoogleEnabled = FeatureFlippingConfig.isSocialLoginEnabled()

    fun observePreferredStore(): Maybe<Store> = storesManager.getStoreOrError()
        .toMaybe()
        .onErrorComplete()

    fun validateCredentials(captchaToken: String?) {
        viewModelScope.launch(backgroundDispatcher) {
            form.email?.asMailInput()?.let {
                accountService.validateCredentials(it, form.password, captchaToken)
                    .onSuccess {
                        _singleEvent.emit(SingleEvent.EmailValidationSuccess)
                    }
                    .onFailure { throwable ->
                        val error = handleError(throwable)
                        _singleEvent.emit(
                            SingleEvent.EmailValidationError(error)
                        )
                    }
            } ?: _singleEvent.emit(SingleEvent.EmailValidationError(InvalidEmailException()))
        }
    }

    fun syncCart() {
        viewModelScope.launch(backgroundDispatcher) {
            cartsSyncerUseCase.runSync(false)
        }
    }

    fun fillFormWithAccountInfo() {
        viewModelScope.launch(backgroundDispatcher) {
            onlinePreferences.getAccount()?.let {
                if (it.isAccountIncomplete()) {
                    withContext(Dispatchers.Main) {
                        it.gender?.label?.let {
                            form.selectedGender = it
                        }
                        form.email = it.email
                        form.firstName = it.firstName
                        form.lastName = it.lastName
                        it.birthDate?.let { date ->
                            form.birthDate = date
                        }
                        it.address?.address?.takeIf { it.isNotBlank() }?.let { address ->
                            form.address = address
                            _prefillAddress.emit(address)
                        }
                        form.building = it.address?.building
                        form.sublocality = it.address?.sublocality
                        form.city = it.address?.city
                        form.countryBindable = it.address?.country?.label
                        form.postCode = it.address?.zipCode
                        form.phone = it.phone
                    }
                }
            }
        }
    }

    fun requestNewActivationLink() {
        viewModelScope.launch(backgroundDispatcher) {
            form.email?.let {
                emailActivationService.requestNewActivationLink(it)
                    .onSuccess {
                        _singleEvent.emit(SingleEvent.ShowResendActivationMailSuccess)
                    }
                    .onFailure {
                        _singleEvent.emit(SingleEvent.ShowResendActivationMailError(it))
                    }
            }
        }
    }

    override fun sendRequest(account: AccountRequest): Completable {
        return if (isSocialAccountCompletion) rxCompletable {
            updateSocialAccountUseCase.execute(account).getOrThrow()
        } else accountService.createAccount(account)
    }

    @Keep
    sealed class SingleEvent {
        @Keep
        object ShowResendActivationMailSuccess : SingleEvent()

        @Keep
        data class ShowResendActivationMailError(val throwable: Throwable) : SingleEvent()

        @Keep
        object EmailValidationSuccess : SingleEvent()

        @Keep
        data class EmailValidationError(val throwable: Throwable) : SingleEvent()
    }
}
