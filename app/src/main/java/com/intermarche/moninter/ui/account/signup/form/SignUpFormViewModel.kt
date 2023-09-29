package com.intermarche.moninter.ui.account.signup.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.ui.account.signup.FormStateHandlerDelegate
import com.intermarche.moninter.ui.account.signup.FormStateHandlerDelegateImpl

class SignUpFormViewModel :
    ViewModel(),
    FormStateHandlerDelegate by FormStateHandlerDelegateImpl()

class SignUpFormViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SignUpFormViewModel() as T
    }
}
