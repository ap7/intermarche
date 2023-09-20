package com.intermarche.moninter.ui.account.signup.loyalty

import com.intermarche.moninter.domain.loyalty.LoyaltyTosData
import proguard.annotation.Keep

@Keep
data class UiLoyaltyState(
    val attachCardOption: UiLoyaltyChoiceState.AttachCardOption =
        UiLoyaltyChoiceState.AttachCardOption(),
    val createCardOption: UiLoyaltyChoiceState.CardCreationOption =
        UiLoyaltyChoiceState.CardCreationOption(),
    val noCardOption: UiLoyaltyChoiceState.NoCardOption =
        UiLoyaltyChoiceState.NoCardOption(),
    val isError: Boolean = false,
)

@Keep
sealed class UiLoyaltyChoiceState(
    open val isChecked: Boolean,
    open val isError: Boolean?,
    open val choiceTag: String,
    open val isCGUAccepted: Boolean? = null,
    open val tos: LoyaltyTosData? = null,
) {
    @Keep
    data class CardCreationOption(
        override val isChecked: Boolean = false,
        override val isCGUAccepted: Boolean? = null,
        override val isError: Boolean? = null,
        override val tos: LoyaltyTosData? = null,
    ) : UiLoyaltyChoiceState(isChecked, isError, choiceTag = "2")

    @Keep
    data class NoCardOption(override val isChecked: Boolean = false) :
        UiLoyaltyChoiceState(isChecked, isError = false, choiceTag = "3")

    @Keep
    data class AttachCardOption(
        override val isChecked: Boolean = false,
        val cardNumber: String? = null,
        val cardNumberError: AttachCardOptionErrors? = null,
        override val isCGUAccepted: Boolean? = null,
        override val isError: Boolean? = null,
        override val tos: LoyaltyTosData? = null,
    ) : UiLoyaltyChoiceState(isChecked, isError, choiceTag = "1")
}

@Keep
sealed class LoyaltySingleEvent {
    @Keep
    object ScanCard : LoyaltySingleEvent()

    @Keep
    object ShowCGU : LoyaltySingleEvent()

    @Keep
    data class OnLoyaltyChoice(val uiLoyaltyChoiceState: UiLoyaltyChoiceState) :
        LoyaltySingleEvent()

    @Keep
    data class OnCheckCGU(val value: Boolean) : LoyaltySingleEvent()

    @Keep
    data class OnCardNumberChange(val number: String) : LoyaltySingleEvent()
}

@Keep
sealed class AttachCardOptionErrors {
    @Keep
    object EmptyCardNumber : AttachCardOptionErrors()

    @Keep
    object InvalidCardNumber : AttachCardOptionErrors()
}
