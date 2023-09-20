package com.intermarche.moninter.ui.account.signup.loyalty

import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import com.intermarche.moninter.ui.shared.views.form.Field
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

interface LoyaltyCardChoicesDelegate {
    fun observeState(): StateFlow<UiLoyaltyState>
    fun isLoyaltyChoicesValid(): Boolean
    fun updateLoyaltyChoice(uiLoyaltyChoiceState: UiLoyaltyChoiceState)
    fun updateLoyaltyStateWithCGUResult(value: Boolean, tosData: LoyaltyTosData? = null)
    fun checkAndUpdateCardNumber(number: String)
    fun getSelectedChoice(): UiLoyaltyChoiceState?
    fun resetSelectedChoice()
    fun updateTOSError()
}

class LoyaltyCardChoicesDelegateImpl : LoyaltyCardChoicesDelegate {

    private val _loyaltyCreationState = MutableStateFlow(UiLoyaltyState())

    override fun observeState(): StateFlow<UiLoyaltyState> = _loyaltyCreationState

    override fun updateLoyaltyChoice(uiLoyaltyChoiceState: UiLoyaltyChoiceState) {
        var newState = UiLoyaltyState()
        newState = when (uiLoyaltyChoiceState) {
            is UiLoyaltyChoiceState.AttachCardOption -> {
                newState.copy(attachCardOption = uiLoyaltyChoiceState)
            }

            is UiLoyaltyChoiceState.CardCreationOption -> {
                newState.copy(createCardOption = uiLoyaltyChoiceState)
            }

            is UiLoyaltyChoiceState.NoCardOption -> {
                newState.copy(noCardOption = uiLoyaltyChoiceState)
            }
        }
        _loyaltyCreationState.update {
            newState
        }
    }

    override fun updateLoyaltyStateWithCGUResult(value: Boolean, tosData: LoyaltyTosData?) {
        val currentUiState = getSelectedChoice()

        if (currentUiState is UiLoyaltyChoiceState.CardCreationOption) {
            val option = _loyaltyCreationState.value.createCardOption.copy(
                isCGUAccepted = value,
                isError = value.not(),
                tos = tosData,
            )
            _loyaltyCreationState.update { state ->
                state.copy(createCardOption = option, isError = false)
            }
        } else if (currentUiState is UiLoyaltyChoiceState.AttachCardOption) {
            val option = _loyaltyCreationState.value.attachCardOption.copy(
                isCGUAccepted = value,
                tos = tosData,
            )
            _loyaltyCreationState.update { state ->
                state.copy(attachCardOption = option)
            }
            checkAndUpdateCardNumber(option.cardNumber ?: "")
        }
    }

    override fun checkAndUpdateCardNumber(number: String) {
        _loyaltyCreationState.update {
            val cardError = checkLoyaltyCardNumber(number)
            val attachOptions = _loyaltyCreationState.value.attachCardOption
            val isError = cardError != null || !(attachOptions.isCGUAccepted ?: false)
            val option = attachOptions.copy(
                cardNumber = number,
                cardNumberError = cardError,
                isError = isError,
            )
            it.copy(attachCardOption = option, isError = isError)
        }
    }

    private fun checkLoyaltyCardNumber(code: String?): AttachCardOptionErrors? = code?.let {
        return if (it.isBlank()) {
            AttachCardOptionErrors.EmptyCardNumber
        } else {
            val isValid = Field.LoyaltyCardField.validate(code, true)
            if (isValid.value) {
                null
            } else {
                AttachCardOptionErrors.InvalidCardNumber
            }
        }
    } ?: AttachCardOptionErrors.EmptyCardNumber

    override fun isLoyaltyChoicesValid(): Boolean {
        _loyaltyCreationState.value.apply {
            return if (!createCardOption.isChecked &&
                !attachCardOption.isChecked &&
                !noCardOption.isChecked
            ) {
                _loyaltyCreationState.update {
                    it.copy(isError = true)
                }
                false
            } else {
                val fieldValid = checkOptionValid(_loyaltyCreationState.value.attachCardOption) ||
                    checkOptionValid(_loyaltyCreationState.value.createCardOption) ||
                    checkOptionValid(_loyaltyCreationState.value.noCardOption)
                fieldValid && checkTosValid()
            }
        }
    }

    override fun getSelectedChoice(): UiLoyaltyChoiceState? {
        val state = _loyaltyCreationState.value
        return if (state.createCardOption.isChecked) {
            state.createCardOption
        } else if (state.attachCardOption.isChecked) {
            state.attachCardOption
        } else if (state.noCardOption.isChecked) state.noCardOption else null
    }

    override fun resetSelectedChoice() {
        _loyaltyCreationState.value = UiLoyaltyState()
    }

    private fun checkOptionValid(option: UiLoyaltyChoiceState): Boolean {
        return option.isChecked && option.isError == false
    }

    private fun checkTosValid(): Boolean {
        val selectedChoice = getSelectedChoice()
        return if (selectedChoice is UiLoyaltyChoiceState.AttachCardOption ||
            selectedChoice is UiLoyaltyChoiceState.CardCreationOption
        ) {
            selectedChoice.isCGUAccepted != null
        } else {
            true
        }
    }

    override fun updateTOSError() {
        if (!checkTosValid()) {
            val selectedChoice = getSelectedChoice()
            if (selectedChoice is UiLoyaltyChoiceState.AttachCardOption) {
                _loyaltyCreationState.update { state ->
                    state.copy(attachCardOption = selectedChoice.copy(isCGUAccepted = false))
                }
            } else if (selectedChoice is UiLoyaltyChoiceState.CardCreationOption) {
                _loyaltyCreationState.update { state ->
                    state.copy(createCardOption = selectedChoice.copy(isCGUAccepted = false))
                }
            }
        }
    }
}
