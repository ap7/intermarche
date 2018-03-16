package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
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