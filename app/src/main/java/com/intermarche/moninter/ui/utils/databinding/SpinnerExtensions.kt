package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import android.widget.AdapterView
import android.widget.Spinner
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import com.intermarche.moninter.ui.account.savings.SavingsDateSelected

@InverseBindingAdapter(attribute = "selectedReportDate")
fun getSelectedDate(spinner: Spinner): SavingsDateSelected {
    return SavingsDateSelected.values().firstOrNull {
        (spinner.selectedItem as String) == spinner.context.getString(it.wording)
    } ?: SavingsDateSelected.LAST_YEAR
}

fun setSpinnerListener(spinner: Spinner, listener: InverseBindingListener) {
    spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
            listener.onChange()

        override fun onNothingSelected(adapterView: AdapterView<*>) = listener.onChange()
    }
}

fun setCurrentSelection(spinner: Spinner, selectedItem: SavingsDateSelected): Boolean {
    spinner.setSelection(selectedItem.ordinal)
    return true
}
