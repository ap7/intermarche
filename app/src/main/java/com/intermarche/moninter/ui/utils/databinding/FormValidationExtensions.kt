package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.support.design.widget.TextInputLayout
import android.view.ViewGroup
import com.intermarche.moninter.ui.Field
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator

@BindingAdapter("validateWith")
fun validateWith(view: ViewGroup, validator: FormValidator?) {
    validator?.setFormRootView(view)
}

@BindingAdapter("fieldValidator")
fun <T : Field<String>> setValidator(view: FormTextInputLayout, validator: T) {
    view.validator = validator::validate
}

@BindingAdapter("errorRes")
fun setError(view: TextInputLayout, resId: Int) {
    view.error = if (resId == 0) null else view.resources.getString(resId)
}