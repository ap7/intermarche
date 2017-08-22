package com.intermarche.moninter.ui.store

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreListHeaderLayout(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val nbResultsTextView by bindView<TextView>(R.id.store_list_header_nb_results)
    private val filterTextView by bindView<TextView>(R.id.store_list_header_filters)

    var onFilterClickListener: OnFilterClickListener? = null


    fun bind(resultsCount: Int) {
        nbResultsTextView.text = context.resources.getQuantityString(R.plurals.store_locator_list_header_nb_results, resultsCount, resultsCount)
        if (resultsCount >= 1) {
            filterTextView.apply {
                visibility = View.VISIBLE
                text = context.resources.getQuantityString(R.plurals.store_locator_filters_nb, 1)
                setOnClickListener { onFilterClickListener?.onFilterClick() }
            }
        } else {
            filterTextView.visibility = View.INVISIBLE
        }
    }

    interface OnFilterClickListener {
        fun onFilterClick()
    }
}