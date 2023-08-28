package com.intermarche.moninter.ui.account.loyalty

import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceResponseJson
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequest
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LsCardFlow
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.tos.TosViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.Either
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate

const val CARD_LENGTH = 19

@Suppress("LongParameterList")
class LoyaltyFlowViewModel(
    private val accountService: AccountService,
    private val verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase,
    private val createLoyaltyCardUseCase: CreateLoyaltyCardUseCase,
    private val userProfile: UserProfile,
    termsOfServiceApi: TermsOfServiceApi,
    urlEnvConfig: UrlEnvConfig,
    val form: FullFormModel,
    val storesManager: UserStoresManager,
    private val loyaltyRepository: LoyaltyRepository,
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TosViewModel(termsOfServiceApi = termsOfServiceApi, urlEnvConfig = urlEnvConfig) {

    sealed class FlowType(open val withAccountCreation: Boolean) {
        data class CREATION(override val withAccountCreation: Boolean = false) :
            FlowType(withAccountCreation)

        data class LINKING(override val withAccountCreation: Boolean = false) :
            FlowType(withAccountCreation)

        data class LsCardFlow(
            override val withAccountCreation: Boolean = false,
            var isActivationOnly: Boolean = false,
        ) : FlowType(withAccountCreation)
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    var flowType: FlowType = FlowType.CREATION()
    var newEmail: String? = null
    var newPassword: String? = null
    var tosVersion: String? = null
    var tosCode: String? = null
    var lsCardPdvId: String? = null
    var operationalCardStoreId: String? = null
    var customContext: NavigableActivity.Type? = null

    private val _loyaltyFieldsState = MutableStateFlow(LoyaltyLinkingUiState())
    val loyaltyFieldsState: StateFlow<LoyaltyLinkingUiState> = _loyaltyFieldsState

    private val _event = MutableSharedFlow<LoyaltyLinkingEvent>()
    val event: SharedFlow<LoyaltyLinkingEvent> = _event

    init {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.update {
                it.copy(
                    birthDate = form.birthDate,
                    firstName = form.firstName ?: "",
                    lastName = form.lastName ?: "",
                    birthDateReadable = form.birthDate?.let { DateFormatter.format(it) } ?: "",
                )
            }
        }
    }

    private fun checkFieldsValidity() {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.value.let {
                val firstNameError = Field.FirstNameField.validate(it.firstName, true)
                val lastNameError = Field.LastNameField.validate(it.lastName, true)
                val valid = firstNameError.value && lastNameError.value
                _loyaltyFieldsState.update { it.copy(ctaEnabled = valid) }
            }
        }
    }

    fun updateCard(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.update { it.copy(cardNumber = value) }
        }
    }

    fun updateFirstName(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val error = Field.FirstNameField.validate(value, true)
            _loyaltyFieldsState.update {
                it.copy(
                    firstName = value,
                    firstNameError = fieldErrorToUiError(error),
                    fieldsModified = true,
                )
            }
            checkFieldsValidity()
        }
    }

    fun updateLastName(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val error = Field.LastNameField.validate(value, true)
            _loyaltyFieldsState.update {
                it.copy(
                    lastName = value,
                    lastNameError = fieldErrorToUiError(error),
                    fieldsModified = true,
                )
            }
            checkFieldsValidity()
        }
    }

    fun updateBirthDate(date: LocalDate) {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.update {
                it.copy(
                    birthDate = date,
                    birthDateReadable = DateFormatter.format(date),
                    fieldsModified = true,
                )
            }
        }
    }

    fun validateAndUpdatedAccountIfNeeded() {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.value.let {
                val firstNameError = Field.FirstNameField.validate(it.firstName, true)
                val lastNameError = Field.LastNameField.validate(it.lastName, true)
                val cardError = Field.LoyaltyCardField.validate(it.cardNumber, true)
                if (firstNameError.value && lastNameError.value && cardError.value) {
                    _loyaltyFieldsState.update { it.copy(ctaLoading = true) }
                    updateLegacyForm()
                    if (it.fieldsModified) {
                        val accountRequest = buildAccountRequest()
                        val updateRequest = updateAccountInformationsUseCase.execute(accountRequest)
                        if (updateRequest.isSuccess) {
                            _event.emit(LoyaltyLinkingEvent.GoToTOS)
                        } else {
                            _event.emit(LoyaltyLinkingEvent.ErrorUpdateAccount)
                        }
                    } else {
                        _event.emit(LoyaltyLinkingEvent.GoToTOS)
                    }
                    _loyaltyFieldsState.update { it.copy(ctaLoading = false) }
                } else {
                    _loyaltyFieldsState.update {
                        it.copy(
                            cardNumberError = fieldErrorToUiError(cardError),
                            firstNameError = fieldErrorToUiError(firstNameError),
                            lastNameError = fieldErrorToUiError(lastNameError),
                        )
                    }
                }
            }
        }
    }

    private fun updateLegacyForm() {
        loyaltyFieldsState.value.let {
            form.birthDate = it.birthDate
            form.firstName = it.firstName
            form.lastName = it.lastName
            form.loyaltyCardNumber = it.cardNumber
        }
    }

    private fun fieldErrorToUiError(error: Either<Boolean, Int>) =
        !error.value to (if (error.message != 0) error.message else null)

    private fun getStoreLoyaltyId(): String? = operationalCardStoreId
        ?: userProfile.getLoyaltyStore()?.id

    init {
        userProfile.getAccount()?.let { account ->
            form.apply {
                lastName = account.lastName
                firstName = account.firstName
                birthDate = account.birthDate
                account.gender?.label?.let {
                    selectedGender = it
                }
                account.address?.let {
                    address = it.address
                    building = it.building
                    sublocality = it.sublocality
                    postCode = it.zipCode
                    city = it.city
                    countryBindable = it.country.label
                }
                email = account.email
                phone = account.cellPhone ?: account.phone
                optinEmail = account.optins?.email
                optinShareDetails = account.optins?.shareDetails
                optinGroupement = account.optins?.groupement
                optinSms = account.optins?.sms
                optinMail = account.optins?.mail
                optinEmailItm = account.optins?.emailItm
                optinSmsItm = account.optins?.smsItm
                optinEmailPartner = account.optins?.emailPartner
                optinSmsPartner = account.optins?.smsPartner
                optoutCommunications = account.optOuts?.communications
            }
        }

        observeStore()
            .map {
                it.id
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                {
                    form.storeId = it
                },
                {
                },
            )
    }

    fun observeLoyaltyStore(): Single<Store> = getOrCreateLoyaltyStore()

    override fun onTermsOfServiceGot(termsOfServiceResponseJson: TermsOfServiceResponseJson) {
        tosCode = termsOfServiceResponseJson.termsOfService.codeTermsOfService
        tosVersion = termsOfServiceResponseJson.termsOfService.versionTermsOfService
    }

    fun observeStore(): Observable<Store> {
        return storesManager.observeStoreStatus().flatMapSingle {
            when (it) {
                is StorePresent -> Single.just(it.store)
                else -> Single.error(StoreStatusException(it))
            }
        }
    }

    @SuppressWarnings("LongMethod", "CyclomaticComplexMethod")
    private fun buildAccountRequest(): AccountRequest {
        val userAccount = userProfile.getAccount()
        return AccountRequestBuilder.createAccountRequest {
            loyaltyCardNumber = form.loyaltyCardNumber
            loyaltyStoreId = getStoreLoyaltyId()
            email = if (flowType.withAccountCreation && newEmail != null) {
                newEmail.asMailInput()
            } else {
                form.email.asMailInput() orAccountValue userAccount?.email.asMailInput()
            }
            password = if (flowType.withAccountCreation && newPassword != null) {
                newPassword
            } else {
                form.password orAccountValue userAccount?.password
            }
            if (flowType.withAccountCreation) storeId = form.storeId
            when (val localFlowType = flowType) {
                is CREATION -> {
                    isCreatingLoyaltyCard = true
                }

                is LINKING -> {
                    isCreatingLoyaltyCard = false
                    attachCard = true
                }

                is LsCardFlow -> {
                    isCreatingLoyaltyCard = false
                    if (localFlowType.withAccountCreation) {
                        attachCard = true
                        activeCard = true
                    }
                }
            }
            gender = form.gender orAccountValue userAccount?.gender
            firstName = form.firstName orAccountValue userAccount?.firstName
            lastName = form.lastName orAccountValue userAccount?.lastName
            birthDate = form.birthDate orAccountValue userAccount?.birthDate
            address = form.address orAccountValue userAccount?.address?.address
            sublocality = form.sublocality orAccountValue userAccount?.address?.sublocality
            building = form.building orAccountValue userAccount?.address?.building
            postCode = form.postCode orAccountValue userAccount?.address?.zipCode
            city = form.city orAccountValue userAccount?.address?.city
            country = form.country orAccountValue userAccount?.address?.country
            codeCgu = tosCode
            versionCgu = tosVersion
            form.phone?.let {
                if (it.isMobilePhone(form.country)) {
                    cellPhone = it orAccountValue userAccount?.cellPhone
                } else {
                    phone = it orAccountValue userAccount?.phone
                }
            }
            optins {
                emailPartner = form.optinEmailPartner ?: false
                smsPartner = form.optinSmsPartner ?: false
                emailItm = form.optinEmailItm
                smsItm = form.optinSmsItm
            }
            optouts {
                // If checked then optout -> false otherwise it's true (in reverse)
                communication = form.optoutCommunications?.not() ?: true
            }
        }
    }

    fun submitRequest() {
        if (flowType.withAccountCreation) {
            createAccountWithLoyalty()
        } else {
            val tos = tosCode?.let { code ->
                tosVersion?.let { version ->
                    listOf(
                        LoyaltyTosData(
                            code = code,
                            version = version,
                        ),
                    )
                }
            } ?: emptyList()
            if (flowType is LINKING || flowType is LsCardFlow) {
                linkLoyaltyCardToAccount(tos)
            } else {
                createLoyaltyCardForAccount(tos)
            }
        }
    }

    private fun createLoyaltyCardForAccount(tos: List<LoyaltyTosData>) {
        viewModelScope.launch(backgroundDispatcher) {
            createLoyaltyCardUseCase.createLoyaltyCard(tos)
                .onSuccess {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.CreateCardSuccess)
                }.onFailure {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.CreateCardFailure(it))
                }
        }
    }

    private fun linkLoyaltyCardToAccount(tos: List<LoyaltyTosData>) {
        viewModelScope.launch(backgroundDispatcher) {
            form.loyaltyCardNumber?.let { cardNumber ->
                createLoyaltyCardUseCase.attachLoyaltyCard(
                    cardNumber = cardNumber,
                    loyaltyTosData = tos,
                ).onSuccess {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.AttachCardSuccess)
                }.onFailure {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.AttachCardFailure(it))
                }
            } ?: _singleEvent.emit(SingleEvent.AttachCardFailure(NoLoyaltyCardException()))
        }
    }

    private fun createAccountWithLoyalty() {
        viewModelScope.launch(backgroundDispatcher) {
            val accountRequest = buildAccountRequest()
            accountService.createAccount(accountRequest)
                .onSuccess {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.CreateAccountWithCardSuccess)
                }
                .onFailure {
                    userProfile.removeLoyaltyStore()
                    _singleEvent.emit(SingleEvent.CreateAccountWithCardFailure(it))
                }
        }
    }

    fun verifyLoyaltyCard(): Single<LoyaltyState> {
        return Single.fromCallable {
            formToQuadruplet(form)
        }.flatMap { loyaltyIdentifiers -> verifyLoyaltyCardUseCase.execute(loyaltyIdentifiers) }
    }

    fun userHasCardNumber(): Boolean {
        return userProfile.hasLoyaltyCard()
    }

    fun isLoyaltyPending(): Boolean {
        return userProfile.isLoyaltyPending()
    }

    fun isAccountMinimal(): Boolean {
        val account = userProfile.getAccount()
        return account?.let {
            it.address == null
        } ?: false
    }

    private fun getOrCreateLoyaltyStore(): Single<Store> {
        return userProfile.getLoyaltyStore()?.let { Single.just(it) }
            ?: storesManager.getStoreOrError().doOnSuccess { userProfile.saveLoyaltyStore(it) }
    }

    fun getUserEmail(): String {
        return userProfile.getAccount()?.email ?: newEmail ?: ""
    }

    fun removeLoyaltyCard() {
        viewModelScope.launch(backgroundDispatcher) {
            userProfile.getAuthProfile()?.accountId?.let { accountId ->
                userProfile.getAccount()?.let { account ->
                    loyaltyRepository.deleteLoyaltyCard(
                        accountId = accountId,
                        firstName = account.firstName,
                        lastName = account.lastName,
                        oldCartNumber = account.loyaltyCard?.cardNumber,
                    ).onSuccess {
                        userProfile.removeLoyaltyStore()
                        _singleEvent.emit(SingleEvent.DetachCardSuccess)
                    }.onFailure {
                        _singleEvent.emit(SingleEvent.DetachCardFailure(it))
                    }
                }
            }
        }
    }
}

sealed class SingleEvent {
    object DetachCardSuccess : SingleEvent()
    data class DetachCardFailure(val throwable: Throwable) : SingleEvent()
    data class AttachCardFailure(val throwable: Throwable) : SingleEvent()
    object AttachCardSuccess : SingleEvent()
    data class CreateCardFailure(val throwable: Throwable) : SingleEvent()
    object CreateCardSuccess : SingleEvent()
    data class CreateAccountWithCardFailure(val throwable: Throwable) : SingleEvent()
    object CreateAccountWithCardSuccess : SingleEvent()
}

/**
 * Choose an appropriate value to update, depending on the current state of :
 * <ul>
 *     <li>Current account value</li>
 *     <li>User form value</li>
 *     <li>
 * </ul>
 */
private infix fun <T> T?.orAccountValue(accountCurrentValue: T?): T? = when {
    this == null -> null
    accountCurrentValue == null -> this
    this != accountCurrentValue -> this
    else -> null
}

internal fun formToQuadruplet(form: FullFormModel) = LoyaltyIdentifiers(
    form.loyaltyCardNumber!!,
    form.firstName!!,
    form.lastName!!,
    form.birthDate!!,
)

class UserNotConnectedException : Throwable("User not connected.")
class NoLoyaltyCardException : Throwable("User has to put loyalty card number.")

data class LoyaltyLinkingUiState(
    val cardNumber: String = "",
    val cardNumberError: Pair<Boolean, Int?> = false to null,
    val firstName: String = "",
    val firstNameError: Pair<Boolean, Int?> = false to null,
    val lastName: String = "",
    val lastNameError: Pair<Boolean, Int?> = false to null,
    val birthDateReadable: String = "",
    val birthDate: LocalDate? = null,
    val birthDateError: Pair<Boolean, Int?> = false to null,
    val ctaEnabled: Boolean = true,
    val ctaLoading: Boolean = false,
    val fieldsModified: Boolean = false,
)
