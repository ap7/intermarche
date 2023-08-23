package com.intermarche.moninter.ui.account.consomieux

import android.R.layout
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingListener
import com.intermarche.moninter.ui.utils.databinding.setCurrentSelection
import com.intermarche.moninter.ui.utils.databinding.setSpinnerListener

@BindingAdapter(
    value = ["reportDate", "selectedReportDate", "selectedReportDateAttrChanged"],
    requireAll = false,
)
fun setReportsDate(
    spinner: Spinner,
    reportDate: ArrayList<String>?,
    selectedDate: BilanConsoDateSelected,
    listener: InverseBindingListener,
) {
    if (reportDate == null) return
    val adapter = ArrayAdapter<String>(spinner.context, layout.simple_spinner_item, reportDate)
    spinner.adapter = adapter
    setCurrentSelection(spinner, selectedDate)
    setSpinnerListener(spinner, listener)
}
