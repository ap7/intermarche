package com.intermarche.moninter.ui.account.signup.legacy

import androidx.annotation.Keep
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.EmailActivationService
import com.intermarche.moninter.domain.account.InvalidEmailException
import com.intermarche.moninter.domain.account.UpdateSocialAccountUseCase
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.domain.account.isAccountIncomplete
import com.intermarche.moninter.domain.account.signup.AccountSignupErrorHandler
import com.intermarche.moninter.domain.cart.CartsSyncerUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardChoicesDelegate
import com.intermarche.moninter.ui.account.signup.loyalty.LoyaltyCardChoicesDelegateImpl
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.utils.runSuspendCatching
import io.reactivex.Maybe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("LongParameterList", "TooManyFunctions")
class SignUpViewModel(
    private val accountService: AccountService,
    private val storesManager: UserStoresManager,
    form: FullFormModel,
    private val emailActivationService: EmailActivationService,
    private val updateSocialAccountUseCase: UpdateSocialAccountUseCase,
    private val onlinePreferences: OnlinePreferences,
    private val cartsSyncerUseCase: CartsSyncerUseCase,
    private val createLoyaltyCardUseCase: CreateLoyaltyCardUseCase,
    private val tagManager: TagManager,
    val captchaKey: String,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : FullFormViewModel(form, backgroundDispatcher),
    LoyaltyCardChoicesDelegate by LoyaltyCardChoicesDelegateImpl() {

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    private val _prefillAddress = MutableSharedFlow<String>(replay = 1)
    val prefillAddress: SharedFlow<String> = _prefillAddress

    val isProgressButtonEnabledWithStyle = ObservableBoolean(false)
    var isSocialAccountCompletion = false
    var tos: LoyaltyTosData? = null

    override val isCreation: Boolean = true

    val isConnexionWithSocialProviderEnabled =
        FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
            FeatureFlippingConfig.isSocialLoginWithAppleEnabled()

    fun observePreferredStore(): Maybe<Store> =
        storesManager.getStoreOrError().toMaybe().onErrorComplete()

    fun validateCredentials(captchaToken: String?) {
        viewModelScope.launch(backgroundDispatcher) {
            form.email?.asMailInput()?.let {
                accountService.validateCredentials(it, form.password, captchaToken).onSuccess {
                    _singleEvent.emit(SingleEvent.EmailValidationSuccess)
                }.onFailure { throwable ->
                    val error = AccountSignupErrorHandler.handleSignupError(throwable)
                    _singleEvent.emit(
                        SingleEvent.EmailValidationError(error),
                    )
                }
            } ?: _singleEvent.emit(SingleEvent.EmailValidationError(InvalidEmailException()))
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
                emailActivationService.requestNewActivationLink(it).onSuccess {
                    _singleEvent.emit(SingleEvent.ShowResendActivationMailSuccess)
                }.onFailure {
                    _singleEvent.emit(SingleEvent.ShowResendActivationMailError(it))
                }
            }
        }
    }

    override fun onValidateFormCLick() {
        tagSelectedLoyaltyChoice()
        if (isSocialAccountCompletion) {
            submitSocialAccountCreation()
        } else {
            viewModelScope.launch {
                _singleEvent.emit(SingleEvent.CheckCaptchaForAccountCreation)
            }
        }
    }

    private fun tagSelectedLoyaltyChoice() {
        val choice = getSelectedChoice()
        choice?.let {
            tagManager.tagLoyaltyChoiceInAccountCreation(it.choiceTag)
        }
    }

    private fun submitSocialAccountCreation() {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            val request = prepareAccountRequest()
            updateSocialAccountUseCase.execute(request)
                .onSuccess {
                    runSuspendCatching {
                        cartsSyncerUseCase.runSync(false)
                    }
                    handleSocialAccountCreationSuccess()
                }
                .onFailure {
                    withContext(Dispatchers.Main) {
                        isLoading.set(false)
                    }
                    val error = AccountSignupErrorHandler.handleSignupError(it)
                    _singleEvent.emit(SingleEvent.SocialLoginFinalisationFailure(error))
                }
        }
    }

    fun submitAccountCreation(captchaToken: String?) {
        isLoading.set(true)
        viewModelScope.launch(backgroundDispatcher) {
            val request = prepareRequestWithLoyalty()
            accountService.createAccount(request, captchaToken)
                .onSuccess {
                    withContext(Dispatchers.Main) {
                        isLoading.set(false)
                    }
                    _singleEvent.emit(SingleEvent.AccountCreationSuccess)
                }
                .onFailure {
                    withContext(Dispatchers.Main) {
                        isLoading.set(false)
                    }
                    val error = AccountSignupErrorHandler.handleSignupError(it)
                    _singleEvent.emit(SingleEvent.AccountCreationFailure(error))
                }
        }
    }

    private fun prepareRequestWithLoyalty(): AccountRequest {
        val request = prepareAccountRequest()
        if (!isLoyaltySectionEnabled()) {
            return request
        }
        return when (val choice = getSelectedChoice()) {
            is UiLoyaltyChoiceState.AttachCardOption -> {
                request.copy(loyaltyCardNumber = choice.cardNumber)
            }

            is UiLoyaltyChoiceState.CardCreationOption -> {
                request.copy(isCreatingLoyaltyCard = true)
            }

            is UiLoyaltyChoiceState.NoCardOption -> request
            else -> request
        }
    }

    private suspend fun handleSocialAccountCreationSuccess() {
        if (isLoyaltySectionEnabled()) {
            when (val choice = getSelectedChoice()) {
                is UiLoyaltyChoiceState.AttachCardOption -> {
                    linkCardToSocialAccount(choice)
                }

                is UiLoyaltyChoiceState.CardCreationOption -> {
                    createCardForSocialAccount()
                }

                else -> {
                    isLoading.set(false)
                    _singleEvent.emit(
                        SingleEvent.SocialLoginFinalisationSuccess,
                    )
                }
            }
        } else {
            isLoading.set(false)
            _singleEvent.emit(
                SingleEvent.SocialLoginFinalisationSuccess,
            )
        }
    }

    private suspend fun createCardForSocialAccount() {
        withContext(backgroundDispatcher) {
            createLoyaltyCardUseCase.createLoyaltyCard(
                tos?.let { listOf(it) } ?: emptyList(),
            ).onSuccess {
                isLoading.set(false)
                _singleEvent.emit(
                    SingleEvent.SocialLoginFinalisationSuccess,
                )
            }.onFailure {
                isLoading.set(false)
                _singleEvent.emit(
                    SingleEvent.SocialLoginCardCreationFailure(it),
                )
            }
        }
    }

    private suspend fun linkCardToSocialAccount(choice: UiLoyaltyChoiceState.AttachCardOption) {
        withContext(backgroundDispatcher) {
            createLoyaltyCardUseCase.attachLoyaltyCard(
                cardNumber = choice.cardNumber ?: "",
                loyaltyTosData = tos?.let { listOf(it) } ?: emptyList(),
            ).onSuccess {
                isLoading.set(false)
                _singleEvent.emit(
                    SingleEvent.SocialLoginFinalisationSuccess,
                )
            }.onFailure {
                isLoading.set(false)
                _singleEvent.emit(
                    SingleEvent.SocialLoginCardLinkingFailure(it),
                )
            }
        }
    }

    override fun isLoyaltySectionValid(): Boolean {
        return if (!isLoyaltySectionEnabled()) {
            true
        } else {
            isLoyaltyChoicesValid()
        }
    }

    override fun displayErrorFields() {
        super.displayErrorFields()
        updateTOSError()
    }

    private fun isLoyaltySectionEnabled(): Boolean =
        !form.isPro && FeatureFlippingConfig.isLoyaltyInAccountCreationEnabled()

    @Keep
    sealed class SingleEvent {
        @Keep
        object AccountCreationSuccess : SingleEvent()

        @Keep
        data class AccountCreationFailure(val throwable: Throwable) : SingleEvent()

        @Keep
        object ShowResendActivationMailSuccess : SingleEvent()

        @Keep
        data class ShowResendActivationMailError(val throwable: Throwable) : SingleEvent()

        @Keep
        object EmailValidationSuccess : SingleEvent()

        @Keep
        data class EmailValidationError(val throwable: Throwable) : SingleEvent()

        @Keep
        object SocialLoginFinalisationSuccess : SingleEvent()

        @Keep
        data class SocialLoginCardCreationFailure(val throwable: Throwable) : SingleEvent()

        @Keep
        data class SocialLoginCardLinkingFailure(val throwable: Throwable) : SingleEvent()

        @Keep
        class SocialLoginFinalisationFailure(val throwable: Throwable) : SingleEvent()

        @Keep
        object CheckCaptchaForAccountCreation : SingleEvent()
    }
}
