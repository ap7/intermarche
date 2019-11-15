package com.intermarche.moninter.ui.favourite

import android.text.Editable
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel

abstract class GeneralDialogViewModel : ViewModel(), LifecycleObserver {

    abstract var popupTitle: String
    abstract var editTextHint: String
    abstract var errorRes: Int
    abstract var showError: Boolean
    abstract var isButtonLoading: Boolean
    abstract var isSubmitButtonEnabled: Boolean

    abstract fun afterTextChanged(text: Editable?)
    abstract fun onSubmitButtonClick()
    abstract fun onCancelButtonClick()
}