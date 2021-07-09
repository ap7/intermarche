package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.widget.AppCompatSpinner
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import com.google.firebase.crashlytics.internal.report.model.Report
import com.intermarche.moninter.ui.account.consomieux.BilanConsoDateSelected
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



@InverseBindingAdapter(attribute = "selectedReportDate")
fun getSelectedDate(spinner: Spinner): BilanConsoDateSelected {
    return BilanConsoDateSelected.values().first {
        (spinner.selectedItem as String) == spinner.context.getString(it.wording)
    }
}

fun setSpinnerListener(spinner: Spinner, listener: InverseBindingListener) {
    spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = listener.onChange()
        override fun onNothingSelected(adapterView: AdapterView<*>) = listener.onChange()
    }
}

fun setCurrentSelection(spinner: Spinner, selectedItem: BilanConsoDateSelected): Boolean {
    for (index in 0 until spinner.adapter.count) {
        if (spinner.getItemAtPosition(index) == spinner.context.getString(selectedItem.wording)) {
            spinner.setSelection(index)
            return true
        }
    }
    return false
}
