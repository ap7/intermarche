package com.intermarche.moninter.ui.account.signup

import android.databinding.ObservableBoolean

interface FullFormViewModel {

    val form: FullFormModel

    val shouldShowTOS: Boolean

    fun validateForm()

    val isCreation: Boolean

    val isLoading: ObservableBoolean
}