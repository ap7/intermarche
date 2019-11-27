package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.text.Editable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel

abstract class GeneralEditTextDialogViewModel : ViewModel(), LifecycleObserver {

    abstract var errorText: ObservableField<String>
    abstract fun getPopupTitle(context: Context): String
    abstract fun getSubmitButtonName(context: Context): String
    abstract fun getEditTextHint(context: Context): String
    abstract var errorRes: ObservableInt
    abstract var showError: ObservableBoolean
    abstract var isButtonLoading: ObservableBoolean
    abstract var isSubmitButtonEnabled: ObservableBoolean

    abstract fun afterTextChanged(text: Editable?)
    abstract fun onSubmitButtonClick()
    abstract fun onCancelButtonClick()

    var callback: ShoppingListCreationCallback? = null

    interface ShoppingListCreationCallback {
        fun closePopup()
        fun launchChooseBetweenShoppingListsDialog()
        fun showSuccessfulRenamingSnackbar()
    }
}