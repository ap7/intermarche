package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.databinding.BindingAdapter
import android.databinding.InverseBindingAdapter
import android.databinding.InverseBindingListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView.OnItemClickListener
import android.widget.AutoCompleteTextView.Validator
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner


@BindingAdapter("possibleValues")
fun setPossibleValues(view: AutoCompleteSpinner, possibleValues: List<Pair<Any, String>>) {
    view.setAdapter(AutoCompleteSpinnerBindingAdapter(view.context, possibleValues))
    view.validator = object : Validator {
        override fun fixText(invalidText: CharSequence?): CharSequence = ""

        override fun isValid(text: CharSequence?): Boolean {
            return possibleValues.any { it.second.toLowerCase() == text?.toString()?.toLowerCase() }
        }
    }
}

@BindingAdapter(value = ["selectedValue", "onChange"], requireAll = false)
fun bindSpinnerData(view: AutoCompleteSpinner, newSelectedValue: Any?, changeListener: InverseBindingListener?) {
    view.onItemClickListener = OnItemClickListener { _, _, _, _ -> changeListener?.onChange() }
    if (newSelectedValue != null) {
        val pos = (view.adapter as AutoCompleteSpinnerBindingAdapter).possibleValues.find { it.first == newSelectedValue }
        if (view.text.toString() != pos?.second) {
            view.setText(pos?.second)
        }
    }
}

@InverseBindingAdapter(attribute = "selectedValue", event = "onChange")
fun captureSelectedValue(view: AutoCompleteSpinner): Any? {
    val possibleValues = (view.adapter as AutoCompleteSpinnerBindingAdapter).possibleValues
    val currentTextValue = view.text.toString()
    return possibleValues.find { it.second == currentTextValue }?.first
}

/**
 * Adapter that makes the glue between the values and the stringRes to fill in the adapter
 */
private class AutoCompleteSpinnerBindingAdapter(context: Context, val possibleValues: List<Pair<Any, String>>) : BaseAdapter(), Filterable {

    private val inflater = LayoutInflater.from(context)
    private var currentValues = possibleValues
        private set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getItem(position: Int): Any = currentValues[position].first

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getCount(): Int = currentValues.size

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: TextView = (convertView
                ?: inflater.inflate(android.R.layout.simple_spinner_item, parent, false)) as TextView
        view.text = currentValues[position].second
        return view
    }

    /* *********************************************
     * Filtering, required by Autocomplete
     * *********************************************/
    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults =
                if (constraint.isNullOrBlank()) {
                    FilterResults().apply {
                        values = possibleValues
                        count = possibleValues.count()
                    }
                } else {
                    FilterResults().apply {
                        val filtered = possibleValues.filter { it.second.contains(constraint!!, true) }
                        values = filtered
                        count = filtered.count()
                    }
                }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            currentValues = results?.values as List<Pair<Any, String>>
        }

        override fun convertResultToString(resultValue: Any?): CharSequence {
            return possibleValues.firstOrNull { it.first === resultValue }?.second ?: resultValue.toString()
        }
    }
}