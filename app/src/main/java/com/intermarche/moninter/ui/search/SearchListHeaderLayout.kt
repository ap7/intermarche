package com.intermarche.moninter.ui.search

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.plurals
import com.intermarche.moninter.utils.bindView

class SearchListHeaderLayout(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val resultsNbrTextView by bindView<TextView>(R.id.search_result_header_results_nbr)
    private val sortOrderextView by bindView<TextView>(R.id.search_result_header_sort_order)

    var onSortOrderClickListener: OnSortOrderClickListener? = null


    fun bind(resultsCount: Int) {
        visibility = View.VISIBLE
        resultsNbrTextView.text = context.resources.getQuantityString(plurals.search_header_results_nbr, resultsCount, resultsCount)
        if (resultsCount >= 2) {
            sortOrderextView.apply {
                visibility = View.VISIBLE
                setOnClickListener { onSortOrderClickListener?.onSortOrderClick() }
            }
        } else {
            sortOrderextView.visibility = View.INVISIBLE
        }
    }

    interface OnSortOrderClickListener {
        fun onSortOrderClick()
    }
}