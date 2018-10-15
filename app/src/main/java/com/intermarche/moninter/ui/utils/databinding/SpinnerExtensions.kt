package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import android.view.View
import android.widget.AdapterView
import android.widget.Spinner
import com.intermarche.moninter.ui.shared.views.OptionalSpinnerAdapter


/* *********************************************
 * Databinding methods
 * *********************************************/

@BindingAdapter(value = ["possibleValues"])
fun setPossibleValues(view: Spinner, possibleValues: List<Pair<Any, String>>) {
    view.adapter = OptionalSpinnerAdapter(view.context, possibleValues, false, "")
}

@BindingAdapter(value = ["selectedValue", "selectedValueAttrChanged"], requireAll = false)
fun bindSpinnerData(view: Spinner, newSelectedValue: Any?, changeListener: InverseBindingListener?) {
    view.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
            changeListener?.onChange()
        }

        override fun onNothingSelected(parent: AdapterView<*>) {}
    }
    if (newSelectedValue != null) {
        val pos = (view.adapter as OptionalSpinnerAdapter).possibleValues.indexOfFirst { it.first == newSelectedValue }
        view.setSelection(pos, false)
    }
}

@InverseBindingAdapter(attribute = "selectedValue", event = "selectedValueAttrChanged")
fun captureSelectedValue(view: Spinner): Any = view.selectedItem
