package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.support.design.widget.TextInputLayout
import android.view.ViewGroup
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator

@BindingAdapter("validateWith")
fun validateWith(view: ViewGroup, validator: FormValidator?) {
    validator?.setFormRootView(view)
}

@BindingAdapter(value = ["fieldValidator", "validateOnTextChange"], requireAll = false)
fun <T : Field<String>> setValidator(view: FormTextInputLayout, validator: T, validateOnTextChanged: Boolean?) {
    view.validator = validator::validate
    if (validateOnTextChanged == true) {
        view.textChangeListener = { view.validate() }
    }
}

@BindingAdapter("fieldValidator")
fun setValidator(view: OptionalSpinner, validator: Field<*>?) {
    view.validator = validator as Field<in Any>
}

@BindingAdapter("errorRes")
fun setError(view: TextInputLayout, resId: Int) {
    view.error = if (resId == 0) null else view.resources.getString(resId)
}