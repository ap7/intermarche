package com.intermarche.moninter.ui.account.management.credential

import androidx.databinding.ObservableBoolean
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountIdentityUseCases
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccountChangePasswordViewModelFactory(
    private val userProfile: UserProfile,
    private val accountIdentityUseCases: AccountIdentityUseCases,
) {
    fun supply() = AccountChangePasswordViewModel(userProfile, accountIdentityUseCases)
}

class AccountChangePasswordViewModel(
    val userProfile: UserProfile,
    private val accountIdentityUseCases: AccountIdentityUseCases,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    var currentPassword: String? = null
    var newPassword: String? = null
    var isModifyPasswordButtonEnabledWithStyle = ObservableBoolean(false)

    suspend fun updatePassword(): Result<Unit> {
        val oldPassword = currentPassword
        val changedPassword = newPassword
        return withContext(backgroundDispatcher) {
            if (oldPassword.isNullOrBlank() || changedPassword.isNullOrBlank()) {
                Result.failure(IllegalArgumentException("Missing argument to change password."))
            } else {
                accountIdentityUseCases.updatePassword(oldPassword, changedPassword)
            }
        }
    }
}
