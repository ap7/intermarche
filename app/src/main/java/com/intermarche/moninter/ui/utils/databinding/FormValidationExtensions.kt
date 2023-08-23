package com.intermarche.moninter.ui.utils.databinding

import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.ui.shared.views.BooleanRadioGroup
import com.intermarche.moninter.ui.shared.views.DateInputView
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import org.threeten.bp.LocalDate

@BindingAdapter("validateWith")
fun validateWith(view: ViewGroup, validator: FormValidator?) {
    validator?.setFormRootView(view)
}

@BindingAdapter(value = ["fieldValidator", "validateOnTextChange"], requireAll = false)
fun <T : Field<String>> setValidator(
    view: FormTextInputLayout,
    validator: T,
    validateOnTextChanged: Boolean?,
) {
    view.validator = { value: String?, required: Boolean -> validator.validate(value, required) }
    if (validateOnTextChanged == true) {
        view.textChangeListener = { view.validate() }
    }
}

@BindingAdapter("fieldValidator")
fun setValidator(view: OptionalSpinner, validator: Field<*>?) {
    view.validator = validator as Field<in Any>
}

@BindingAdapter("fieldValidator")
fun setValidator(view: DateInputView, validator: Field<*>?) {
    view.validator = validator as Field<LocalDate>
}

@BindingAdapter("fieldValidator")
fun setValidator(view: BooleanRadioGroup, validator: Field<*>?) {
    view.validator = validator as Field<Boolean?>
}

@BindingAdapter("errorRes")
fun setError(view: TextInputLayout, resId: Int) {
    if (resId == 0) {
        view.isErrorEnabled = false
        view.error = null
    } else {
        view.isErrorEnabled = true
        view.error = view.resources.getString(resId)
    }
}

@BindingAdapter("errorText")
fun setError(view: TextInputLayout, text: CharSequence?) {
    if (text != null && text.isNotBlank()) {
        view.isErrorEnabled = true
        view.error = text
    } else {
        view.isErrorEnabled = false
        view.error = null
    }
}

@BindingAdapter("isRequired")
fun setRequired(view: FormTextInputLayout, isRequired: Boolean) {
    view.isRequired = isRequired
}
