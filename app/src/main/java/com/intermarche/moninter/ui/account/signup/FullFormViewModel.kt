package com.intermarche.moninter.ui.account.signup

import androidx.databinding.ObservableBoolean

interface FullFormViewModel {

    val form: FullFormModel

    fun validateForm()

    val isCreation: Boolean

    val isLoading: ObservableBoolean

    val isConsentManagementVisible: ObservableBoolean

    fun onPartnersLinkClicked()
}