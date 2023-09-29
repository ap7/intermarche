package com.intermarche.moninter.ui.account.signup.form

import com.intermarche.moninter.ui.account.signup.credentials.FormItem
import proguard.annotation.Keep

class UiData {
    @Keep
    sealed class SignUpFormInteraction {
        @Keep
        object OnBackPressed : SignUpFormInteraction()

        @Keep
        object ValidateForm : SignUpFormInteraction()

        @Keep
        object ShowDatePicker : SignUpFormInteraction()

        @Keep
        object OpenAddressCompletion : SignUpFormInteraction()

        @Keep
        data class OnItemValueChanged(val formItem: FormItem) : SignUpFormInteraction()
    }
}
