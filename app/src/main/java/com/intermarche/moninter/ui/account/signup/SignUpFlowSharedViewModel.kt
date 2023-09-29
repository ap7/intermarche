package com.intermarche.moninter.ui.account.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.ui.account.signup.optins.SignUpOptinsState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate

class SignUpFlowSharedViewModel(
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _stepState = MutableStateFlow(StepUiState())
    val stepState: StateFlow<StepUiState> = _stepState

    var signUpFlowState: UiData.SignUpFlowState = UiData.SignUpFlowState()

    fun updateStateWithEmailAndPassword(email: String, password: String) {
        viewModelScope.launch(backgroundDispatcher) {
            signUpFlowState = signUpFlowState.copy(
                email = email,
                password = password,
            )
        }
    }

    fun updateStateWithLoyaltyChoice(loyaltyChoice: UiLoyaltyChoiceState) {
        viewModelScope.launch(backgroundDispatcher) {
            signUpFlowState = signUpFlowState.copy(
                loyaltyChoice = loyaltyChoice,
            )
        }
    }

    fun updateStateWithOptinsChoice(state: SignUpOptinsState) {
        viewModelScope.launch(backgroundDispatcher) {
            signUpFlowState = signUpFlowState.copy(
                itmMail = state.itmMail,
                itmSms = state.itmSms,
                partnerMail = state.partnerMail,
                partnerSms = state.partnerSms,
                optoutCustomComm = state.customCommOptout,
            )
            createAccount()
        }
    }

    private fun createAccount() {
        // TODO Create account API request in a future US
    }

    fun updateNumberOfSteps(numberOfSteps: Int) {
        _stepState.update { it.copy(numberOfSteps = numberOfSteps) }
    }

    fun updateStep(step: SignUpStepCompose) {
        _stepState.update { it.copy(currentStep = step) }
    }

    fun updateStateWithFormValues(
        gender: String,
        firstName: String,
        lastName: String,
        birthDate: LocalDate,
        phoneNumber: String,
        address: AddressAutoComplete,
    ) {
        signUpFlowState = signUpFlowState.copy(
            gender = gender,
            firstName = firstName,
            lastName = lastName,
            birthDate = birthDate,
            phoneNumber = phoneNumber,
            address = address,
        )
    }
}

class SignUpFlowSharedViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SignUpFlowSharedViewModel() as T
    }
}
