package com.intermarche.moninter.ui.account.management.deletion

import proguard.annotation.Keep

@Keep
sealed class AccountDeletionUiState {
    @Keep
    object FinishWithSuccess : AccountDeletionUiState()

    @Keep
    object ShowError : AccountDeletionUiState()

    @Keep
    object Init : AccountDeletionUiState()

    @Keep
    object Loading : AccountDeletionUiState()
}
