package com.intermarche.moninter.ui.account.signup

import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.loyalty.UiLoyaltyChoiceState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import proguard.annotation.Keep

class UiData {
    @Keep
    data class SignUpFlowState(
        val email: String = "",
        val password: String = "",
        val phoneNumber: String? = null,
        // Loyalty Step
        val loyaltyChoice: UiLoyaltyChoiceState? = null,
        // Optins Step
        val itmMail: Boolean = false,
        val itmSms: Boolean = false,
        val partnerMail: Boolean = false,
        val partnerSms: Boolean = false,
        val optoutCustomComm: Boolean = false,
    )
}

@Keep
sealed class SignUpStepCompose(
    val title: LabelHolder,
    val stepDisplay: Int,
    val ctaWording: LabelHolder = stringRes(R.string.next),
) {
    object Credentials :
        SignUpStepCompose(stringRes(R.string.signup_credentials_title), stepDisplay = 1)

    object Infos : SignUpStepCompose(stringRes(R.string.signup_credentials_title), stepDisplay = 2)

    object Loyalty :
        SignUpStepCompose(stringRes(R.string.signup_loyalty_card_section_title), stepDisplay = 3)

    object Optins : SignUpStepCompose(
        stringRes(R.string.signup_optins_title),
        stepDisplay = 4,
        stringRes(R.string.validate),
    )
}

@Keep
data class StepUiState(
    val currentStep: SignUpStepCompose = SignUpStepCompose.Credentials,
    val numberOfSteps: Int = SIGNUP_FOUR_STEPS,
)
