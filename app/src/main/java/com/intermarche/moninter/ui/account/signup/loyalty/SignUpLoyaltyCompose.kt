package com.intermarche.moninter.ui.account.signup.loyalty

import androidx.compose.runtime.Composable
import com.intermarche.moninter.ui.account.signup.SignUpBaseScreenCompose
import com.intermarche.moninter.ui.account.signup.StepUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SignUpLoyaltyCompose(
    stepState: StepUiState,
    cardUiState: StateFlow<UiLoyaltyState>,
    event: (LoyaltySingleEvent) -> Unit,
    onUserAction: (LoyaltySignUpSingleEvent) -> Unit,
) {
    SignUpBaseScreenCompose(
        stepState = stepState,
        content = {
            LoyaltyCardChoicesCompose(cardUiState, event, true)
        },
        onBackPressed = {
            onUserAction(LoyaltySignUpSingleEvent.Back)
        },
        onValidateStep = {
            onUserAction(LoyaltySignUpSingleEvent.Validate)
        },
    )
}
