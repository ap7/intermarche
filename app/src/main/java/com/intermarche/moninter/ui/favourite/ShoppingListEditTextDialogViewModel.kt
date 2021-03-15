package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.text.Editable
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.ConflictNameSoppingListException
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

abstract class ShoppingListEditTextDialogViewModel : ViewModel(), LifecycleObserver {

    open val errorText: ObservableField<String> = ObservableField()
    var errorArgs: ObservableField<Array<Any?>?> = ObservableField()
    abstract fun getPopupTitle(context: Context): String
    abstract fun getSubmitButtonName(context: Context): String
    abstract fun getEditTextHint(context: Context): String
    val errorRes: ObservableInt = ObservableInt()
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

    fun handelError(throwable: Throwable, editTextValue: String = "") {
        if (throwable is ConflictNameSoppingListException) {
            errorRes.set(R.string.error_name_used_list_popup)
            errorArgs.set(arrayOf(throwable.name ?: editTextValue))
        } else {
            errorRes.set(throwable.toCommonErrorStringRes())
            errorArgs.set(null)
        }
    }

}