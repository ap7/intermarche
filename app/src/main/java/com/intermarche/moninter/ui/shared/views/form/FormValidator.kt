package com.intermarche.moninter.ui.shared.views.form

import android.view.View
import android.view.ViewGroup
import androidx.annotation.UiThread
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.utils.children

class FormValidator {

    private var fields = listOf<FormInputValidator>()

    @UiThread
    fun validateForm(): Boolean {
        var fieldInError: View? = null
        fields.filter { it.view.isEnabled && it.view.visibility == View.VISIBLE }
            .forEach { field ->
                if (!validateField(field) && fieldInError == null) {
                    if (field.hasFocus()) field.view.clearFocus()
                    fieldInError = field.view
                }
            }
        fieldInError?.requestFocus()
        return fieldInError == null
    }

    fun setFormRootView(view: ViewGroup) {
        fields = lookupAndFillFields(view).toList()
    }

    fun getNextEmptyField(): View? {
        return fields.find { it.isEmpty() }?.view
    }

    fun validateFields(checkIfEmpty: Boolean, vararg views: FormInputValidator) {
        views.forEach { it.validate(checkIfEmpty) }
    }

    private fun validateField(view: FormInputValidator, checkIfEmpty: Boolean = true): Boolean {
        return (!checkIfEmpty && view.isEmpty()) || view.validate()
    }

    private fun lookupAndFillFields(
        view: ViewGroup,
        acc: MutableList<FormInputValidator> = mutableListOf(),
    ): MutableList<FormInputValidator> {
        view.children.filter { it.visibility == View.VISIBLE }.forEach { childView ->
            when (childView) {
                is FormTextInputLayout -> {
                    acc.add(childView)
                    childView.editText?.setOnFocusChangeListener { _, hasFocus ->
                        if (!hasFocus && validateField(childView)) {
                            childView.error = null
                        }
                    }
                }
                is FormPasswordLayout -> {
                    acc.add(childView)
                }
                is BooleanRadioGroup -> {
                    acc.add(childView)
                    childView.addOnOptionChangeListener { _ ->
                        validateField(childView)
                    }
                }
                is OptionalSpinner -> {
                    acc.add(childView)
                    childView.addOnValueChangeListener { value ->
                        if (validateField(childView)) {
                            childView.error = null
                        }
                    }
                }
                is ViewGroup -> lookupAndFillFields(childView, acc)
            }
        }
        return acc
    }
}

interface FormInputValidator {
    fun hasFocus(): Boolean
    fun isEmpty(): Boolean
    fun validate(checkIfEmpty: Boolean = true, hideErrorIfEmpty: Boolean = false): Boolean
    val view: View
}
