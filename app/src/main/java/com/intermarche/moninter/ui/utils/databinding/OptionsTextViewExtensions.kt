package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.databinding.InverseBindingAdapter
import android.databinding.InverseBindingListener
import com.intermarche.moninter.ui.shared.views.MenuAdapter
import com.intermarche.moninter.ui.shared.views.OptionsTextView


/* ********************************************* 
 * Databinding methods
 * *********************************************/

@BindingAdapter("possibleValues")
fun setPossibleValues(view: OptionsTextView, options: MenuAdapter<Any>) {
    view.options = options
}

@BindingAdapter(value = ["selectedValue", "selectedValueAttrChanged"], requireAll = false)
fun bindSpinnerData(view: OptionsTextView, selectedValue: Any?, changeListener: InverseBindingListener?) {
    view.apply {
        changeListener?.let { addOnOptionChangeListener { _, _ -> it.onChange() } }
        selectedValue?.let { selectOption(it) }
    }
}

@InverseBindingAdapter(attribute = "selectedValue", event = "selectedValueAttrChanged")
fun captureSelectedValue(view: OptionsTextView): Any? = view.selectedOption
