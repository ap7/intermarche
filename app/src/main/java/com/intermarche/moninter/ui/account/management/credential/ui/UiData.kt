package com.intermarche.moninter.ui.account.management.credential.ui

import androidx.annotation.StringRes

data class AccountCredentialItem(
    @StringRes val title: Int,
    @StringRes val actionLabel: Int,
    val description: String,
    val actionType: AccountCredentialInfosAction,
)

sealed class AccountCredentialInfosAction {
    object NavigateToChangeMail : AccountCredentialInfosAction()
    object NavigateToChangePassword : AccountCredentialInfosAction()
}

data class AccountChangeMailForm(
    val emailInput: String = "",
    val isInputValid: Boolean = true,
    @StringRes val errorMessage: Int? = null,
    val isLoading: Boolean = false,
    val hasGlobalError: Boolean = false,
    val showConfirmationDialog: Boolean = false,
    val showUsedEmailErrorDialog: Boolean = false,
)
