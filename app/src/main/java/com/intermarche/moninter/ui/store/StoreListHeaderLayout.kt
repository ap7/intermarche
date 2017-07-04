package com.intermarche.moninter.ui.store

import android.content.Context
import android.util.AttributeSet
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreListHeaderLayout(context: Context, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val nbResultsTextView by bindView<TextView>(R.id.store_list_header_nb_results)

    fun bind(resultsCount: Int) {
        nbResultsTextView.text = context.resources.getQuantityString(R.plurals.store_locator_list_header_nb_results, resultsCount, resultsCount)
    }
}