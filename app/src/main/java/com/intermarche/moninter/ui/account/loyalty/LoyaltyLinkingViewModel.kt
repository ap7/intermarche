package com.intermarche.moninter.ui.account.loyalty

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.domain.loyalty.CreateLoyaltyCardUseCase
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.utils.error.toMessageRes
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.Either
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate

class LoyaltyLinkingViewModel(
    private val userProfile: UserProfile,
    private val createLoyaltyCardUseCase: CreateLoyaltyCardUseCase,
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _loyaltyFieldsState = MutableStateFlow(LoyaltyLinkingUiState())
    val loyaltyFieldsState: StateFlow<LoyaltyLinkingUiState> = _loyaltyFieldsState

    private val _event = MutableSharedFlow<LoyaltyLinkingEvent>()
    val event: SharedFlow<LoyaltyLinkingEvent> = _event

    init {
        viewModelScope.launch(backgroundDispatcher) {
            userProfile.getAccount()?.let { account ->
                _loyaltyFieldsState.update {
                    it.copy(
                        birthDateValue = account.birthDate,
                        firstName = LoyaltyLinkingFieldUiState(account.firstName ?: ""),
                        lastName = LoyaltyLinkingFieldUiState(account.lastName ?: ""),
                        birthDate = LoyaltyLinkingFieldUiState(
                            account.birthDate?.let { DateFormatter.format(it) }.orEmpty(),
                        ),
                        globalHelpAllowed = FeatureFlippingConfig.isGlobalHelpCenterEnabled(),
                    )
                }
            }
        }
    }

    private fun checkFieldsValidity() {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.value.let {
                val firstNameError = Field.FirstNameField.validate(it.firstName.value, true)
                val lastNameError = Field.LastNameField.validate(it.lastName.value, true)
                val valid = firstNameError.value && lastNameError.value
                _loyaltyFieldsState.update { it.copy(ctaEnabled = valid) }
            }
        }
    }

    fun updateCard(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.update { it.copy(cardNumber = toFieldUiState(value)) }
        }
    }

    fun updateFirstName(value: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val error = Field.FirstNameField.validate(value, true)
            _loyaltyFieldsState.update {
                it.copy(
                    firstName = toFieldUiState(value, error),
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
                    lastName = toFieldUiState(value, error),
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
                    birthDateValue = date,
                    birthDate = toFieldUiState(DateFormatter.format(date)),
                    fieldsModified = true,
                )
            }
        }
    }

    fun updateTOS(checked: Boolean, tosData: LoyaltyTosData? = null) {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.update {
                it.copy(
                    tosData = tosData,
                    tosChecked = checked,
                )
            }
        }
    }

    fun validateAndUpdatedAccountIfNeeded() {
        viewModelScope.launch(backgroundDispatcher) {
            _loyaltyFieldsState.value.let {
                val firstNameError = Field.FirstNameField.validate(it.firstName.value, true)
                val lastNameError = Field.LastNameField.validate(it.lastName.value, true)
                val cardError = Field.LoyaltyCardField.validate(it.cardNumber.value, true)
                val inputFieldsValidity =
                    firstNameError.value && lastNameError.value && cardError.value
                val tosChecked = it.tosChecked ?: false
                if (inputFieldsValidity && tosChecked) {
                    _loyaltyFieldsState.update { it.copy(ctaLoading = true) }
                    if (it.fieldsModified) {
                        val accountRequest = AccountRequestBuilder.createAccountRequest {
                            firstName = _loyaltyFieldsState.value.firstName.value
                            lastName = _loyaltyFieldsState.value.lastName.value
                            birthDate = _loyaltyFieldsState.value.birthDateValue
                        }
                        val updateRequest = updateAccountInformationsUseCase.execute(accountRequest)
                        if (updateRequest.isSuccess) {
                            linkCard(it.cardNumber.value)
                        } else {
                            updateRequest.exceptionOrNull()?.let {
                                _event.emit(createMessageFromError(it))
                            }
                            _loyaltyFieldsState.update { it.copy(ctaLoading = false) }
                        }
                    } else {
                        linkCard(it.cardNumber.value)
                    }
                } else {
                    _loyaltyFieldsState.update {
                        it.copy(
                            cardNumber = toFieldUiState(it.cardNumber.value, cardError),
                            firstName = toFieldUiState(it.firstName.value, firstNameError),
                            lastName = toFieldUiState(it.lastName.value, lastNameError),
                            tosChecked = tosChecked,
                        )
                    }
                }
            }
        }
    }

    private fun linkCard(card: String) {
        viewModelScope.launch(backgroundDispatcher) {
            val request = createLoyaltyCardUseCase.attachLoyaltyCard(
                card,
                _loyaltyFieldsState.value.tosData?.let { listOf(it) }.orEmpty(),
            )
            if (request.isSuccess) {
                _event.emit(LoyaltyLinkingEvent.CardLinked)
            } else {
                request.exceptionOrNull()?.let { _event.emit(createMessageFromError(it)) }
            }
            _loyaltyFieldsState.update { it.copy(ctaLoading = false) }
        }
    }

    private fun toFieldUiState(value: String, error: Either<Boolean, Int> = Either(true, 0)) =
        LoyaltyLinkingFieldUiState(
            value,
            !error.value,
            if (error.message != 0) error.message else null,
        )

    fun createMessageFromError(throwable: Throwable) = when (throwable) {
        is LoyaltyException -> {
            val badMatching = throwable.type == LoyaltyException.Type.BAD_MATCHING
            LoyaltyLinkingEvent.ErrorMessage(
                R.string.loyalty_error_dialog_title,
                if (badMatching) {
                    R.string.loyalty_error_dialog_user_info_incorrect_link
                } else {
                    throwable.toMessageRes()
                },
                badMatching && FeatureFlippingConfig.isGlobalHelpCenterEnabled(),
            )
        }

        is ServiceUnavailableException -> {
            LoyaltyLinkingEvent.ErrorMessage(
                R.string.error_title,
                R.string.loyalty_error_dialog_verify_msg_unavailable,
            )
        }

        else -> {
            LoyaltyLinkingEvent.ErrorMessage(
                R.string.error_title,
                R.string.loyalty_error_dialog_general_error,
            )
        }
    }
}

data class LoyaltyLinkingUiState(
    val cardNumber: LoyaltyLinkingFieldUiState = LoyaltyLinkingFieldUiState(),
    val firstName: LoyaltyLinkingFieldUiState = LoyaltyLinkingFieldUiState(),
    val lastName: LoyaltyLinkingFieldUiState = LoyaltyLinkingFieldUiState(),
    val birthDate: LoyaltyLinkingFieldUiState = LoyaltyLinkingFieldUiState(),
    val birthDateValue: LocalDate? = null,
    val tosChecked: Boolean? = null,
    val tosData: LoyaltyTosData? = null,
    val ctaEnabled: Boolean = true,
    val ctaLoading: Boolean = false,
    val fieldsModified: Boolean = false,
    val globalHelpAllowed: Boolean = true,
)

data class LoyaltyLinkingFieldUiState(
    val value: String = "",
    val isError: Boolean = false,
    @StringRes val errorMessage: Int? = null,
)

class LoyaltyLinkingViewModelFactory(
    private val userProfile: UserProfile,
    private val createLoyaltyCardUseCase: CreateLoyaltyCardUseCase,
    private val updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoyaltyLinkingViewModel(
            userProfile,
            createLoyaltyCardUseCase,
            updateAccountInformationsUseCase,
        ) as T
    }
}
