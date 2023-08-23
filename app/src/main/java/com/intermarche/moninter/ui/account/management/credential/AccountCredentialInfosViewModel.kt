package com.intermarche.moninter.ui.account.management.credential

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.credential.ui.AccountCredentialInfosAction
import com.intermarche.moninter.ui.account.management.credential.ui.AccountCredentialItem
import com.intermarche.moninter.ui.loading
import com.intermarche.moninter.ui.toState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountCredentialInfosViewModel(
    private val userProfile: UserProfile,
    private val accountIdentityUseCases: AccountIdentityUseCases,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    companion object {
        private const val PASSWORD_MASK_CHAR = "\u2022"
        private const val PASSWORD_HINT_SIZE = 14
    }

    private val _uiState = MutableStateFlow<State<List<AccountCredentialItem>>>(loading())
    val uiState: StateFlow<State<List<AccountCredentialItem>>> = _uiState

    init {
        generateContent()
    }

    private fun generateContent() {
        viewModelScope.launch(backgroundDispatcher) {
            val email = userProfile.getAccount()?.email ?: ""
            if (FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
            ) {
                accountIdentityUseCases.verifyPasswordUpdatable()
                    .onSuccess {
                        updateState(email, true)
                    }
                    .onFailure {
                        updateState(email, false)
                    }
            } else {
                updateState(email, true)
            }
        }
    }

    private fun updateState(email: String, showPassword: Boolean) {
        val state = listOfNotNull(
            AccountCredentialItem(
                title = R.string.account_creadential_infos_email_title,
                description = email,
                actionLabel = R.string.account_creadential_infos_email_cta_label,
                actionType = AccountCredentialInfosAction.NavigateToChangeMail,
            ),
            if (showPassword) {
                AccountCredentialItem(
                    title = R.string.account_creadential_infos_password_title,
                    description = PASSWORD_MASK_CHAR.repeat(
                        PASSWORD_HINT_SIZE,
                    ),
                    actionLabel = R.string.account_creadential_infos_password_cta_label,
                    actionType = AccountCredentialInfosAction.NavigateToChangePassword,
                )
            } else {
                null
            },
        ).toState()
        _uiState.value = state
    }
}

@Suppress("UNCHECKED_CAST")
class AccountCredentialInfosViewModelFactory(
    private val userProfile: UserProfile,
    private val accountIdentityUseCases: AccountIdentityUseCases,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AccountCredentialInfosViewModel(
            userProfile,
            accountIdentityUseCases,
        ) as T
    }
}
