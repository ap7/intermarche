package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.ui.utils.databinding.wording

class OptionalSpinnerAdapter(
    context: Context,
    val possibleValues: List<Pair<Any, String>>,
    var isEmptyAllowed: Boolean,
    var hint: String,
) : BaseAdapter() {

    private val inflater = LayoutInflater.from(context)
    private val offset = if (isEmptyAllowed) 1 else 0

    private var currentValues = possibleValues
        private set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getItem(position: Int): Any? = (position - offset).let { index ->
        when {
            index < 0 -> null
            index >= currentValues.size -> null
            else -> currentValues[index].first
        }
    }

    override fun getItemId(position: Int): Long = (position - offset).toLong()

    override fun getCount(): Int {
        return currentValues.size + offset
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: TextView =
            (convertView ?: inflater.inflate(layout.simple_spinner_item, parent, false)) as TextView
        bind(view, position)
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: TextView = (
            convertView
                ?: inflater.inflate(layout.simple_spinner_dropdown_item, parent, false)
            ) as TextView
        bind(view, position)
        return view
    }

    private fun bind(view: TextView, position: Int) {
        if (position < offset) {
            view.wording = hint
            view.setTextColor(Color.GRAY)
        } else {
            view.wording = currentValues[position - offset].second
            view.setTextColor(Color.BLACK)
        }
    }

    fun indexOf(item: Any?): Int? {
        if (item == null) return null

        val index = currentValues.indexOfFirst { it.first == item }
        if (index == -1) return null

        return index + offset
    }
}
