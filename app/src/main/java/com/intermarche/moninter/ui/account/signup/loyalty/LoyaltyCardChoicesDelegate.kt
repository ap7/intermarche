package com.intermarche.moninter.ui.account.signup.loyalty

import com.intermarche.moninter.ui.shared.views.form.Field
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

interface LoyaltyCardChoicesDelegate {
    fun observeState(): StateFlow<UiLoyaltyState>
    fun isLoyaltyChoicesValid(): Boolean
    fun updateLoyaltyChoice(uiLoyaltyChoiceState: UiLoyaltyChoiceState)
    fun updateLoyaltyStateWithCGUResult(value: Boolean)
    fun checkAndUpdateCardNumber(number: String)
    fun getSelectedChoice(): UiLoyaltyChoiceState?
    fun resetSelectedChoice()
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

    override fun updateLoyaltyStateWithCGUResult(value: Boolean) {
        val option = _loyaltyCreationState.value.createCardOption.copy(
            isCGUAccepted = value,
            isError = value.not(),
        )
        _loyaltyCreationState.update { state ->
            state.copy(createCardOption = option, isError = false)
        }
    }

    override fun checkAndUpdateCardNumber(number: String) {
        _loyaltyCreationState.update {
            val error = checkLoyaltyCardNumber(number)
            val option = _loyaltyCreationState.value.attachCardOption.copy(
                cardNumber = number,
                error = error,
                isError = error != null,
            )
            it.copy(attachCardOption = option, isError = false)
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
                checkOptionValid(_loyaltyCreationState.value.attachCardOption) ||
                    checkOptionValid(_loyaltyCreationState.value.createCardOption) ||
                    checkOptionValid(_loyaltyCreationState.value.noCardOption)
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
}
