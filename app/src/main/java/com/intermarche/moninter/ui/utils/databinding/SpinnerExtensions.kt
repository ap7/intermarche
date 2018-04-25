package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.databinding.BindingAdapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Spinner
import android.widget.TextView
import android.support.v7.widget.AppCompatSpinner
import android.databinding.InverseBindingAdapter
import android.widget.AdapterView
import android.databinding.InverseBindingListener
import android.widget.ArrayAdapter
import com.intermarche.moninter.R


/* *********************************************
 * Databinding methods
 * *********************************************/

@BindingAdapter("possibleValues")
fun setPossibleValues(view: Spinner, possibleValues: List<Pair<Any, String>>) {
    view.adapter = SpinnerBindingAdapter(view.context, possibleValues)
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
        val pos = (view.adapter as SpinnerBindingAdapter).possibleValues.indexOfFirst { it.first == newSelectedValue }
        view.setSelection(pos, false)
    }
}

@InverseBindingAdapter(attribute = "selectedValue", event = "selectedValueAttrChanged")
fun captureSelectedValue(view: Spinner): Any = view.selectedItem

/* *********************************************
 * Adapter
 * *********************************************/

class SpinnerBindingAdapter(context: Context, val possibleValues: List<Pair<Any, String>>) : BaseAdapter() {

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
                ?: inflater.inflate(R.layout.simple_spinner_item, parent, false)) as TextView
        bind(view, position)
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: TextView = (convertView
                ?: inflater.inflate(R.layout.simple_spinner_dropdown_item, parent, false)) as TextView
        bind(view, position)
        return view
    }

    private fun bind(view: TextView, position: Int) {
        view.text = currentValues[position].second
    }
}