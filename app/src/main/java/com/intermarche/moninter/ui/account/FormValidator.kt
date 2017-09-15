package com.intermarche.moninter.ui.account

import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.utils.forEachChild
import com.intermarche.moninter.utils.text

class FormValidator {

    private val fields = mutableListOf<FormTextInputLayout>()

    fun validateForm(): Boolean {
        var fieldInError: View? = null
        fields.forEach { view ->
            if (!validateField(view) && fieldInError == null) {
                fieldInError = view
            }
        }
        fieldInError?.requestFocus()
        return fieldInError == null
    }

    fun setFormRootView(view: ViewGroup) {
        lookupAndFillFields(view)
    }

    fun getNextEmptyField(): FormTextInputLayout? {
        return fields.find { it.isEmpty() }
    }

    fun validateFields(checkIfEmpty: Boolean, vararg views: FormTextInputLayout) {
        views.forEach { validateField(it, checkIfEmpty) }
    }

    fun validateField(view: FormTextInputLayout, checkIfEmpty: Boolean = true): Boolean {
        val isEmpty = view.isEmpty()
        view.error = null
        return if (!isEmpty || isEmpty && checkIfEmpty) {
            val result = view.validator.invoke(view.text!!, view.isRequired)
            if (!result.value) {
                view.error = view.context.getString(result.message)
            }
            result.value
        } else true
    }

    private fun lookupAndFillFields(view: ViewGroup) {
        view.forEachChild { v ->
            when (v) {
                is FormTextInputLayout -> {
                    fields.add(v)
                    v.editText?.setOnFocusChangeListener { _, hasFocus ->
                        if (!hasFocus && validateField(v)) {
                            v.error = null
                        }
                    }
                }
                is ViewGroup -> lookupAndFillFields(v)
            }
        }
    }
}