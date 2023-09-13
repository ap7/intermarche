package com.intermarche.moninter.ui.account.signup.loyalty

import androidx.compose.runtime.Composable
import com.intermarche.moninter.ui.account.signup.SignUpBaseScreenCompose
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SignUpLoyaltyCompose(
    cardUiState: StateFlow<UiLoyaltyState>,
    event: (LoyaltySingleEvent) -> Unit,
    onUserAction: (LoyaltySignUpSingleEvent) -> Unit,
) {
    SignUpBaseScreenCompose(
        step = SignUpStepCompose.LOYALTY,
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
