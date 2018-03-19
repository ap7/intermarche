package com.intermarche.moninter.ui

import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.utils.forEachChild

class FormValidator {

    private val fields = mutableListOf<FormTextInputLayout>()

    fun validateForm(): Boolean {
        var fieldInError: View? = null
        fields.forEach { view ->
            if (!validateField(view) && fieldInError == null) {
                if (view.hasFocus()) view.clearFocus()
                fieldInError = view
            }
        }
        fieldInError?.requestFocus()
        return fieldInError == null
    }

    fun setFormRootView(view: ViewGroup) {
        fields.clear()
        lookupAndFillFields(view)
    }

    fun getNextEmptyField(): FormTextInputLayout? {
        return fields.find { it.isEmpty() }
    }

    fun validateFields(checkIfEmpty: Boolean, vararg views: FormTextInputLayout) {
        views.forEach { it.validate(checkIfEmpty) }
    }

    fun validateField(view: FormTextInputLayout, checkIfEmpty: Boolean = true): Boolean {
        return (!checkIfEmpty && view.isEmpty()) || view.validate()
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