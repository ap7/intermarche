package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val storeNameTextView by bindView<TextView>(R.id.store_locator_cell_name)

    fun bind(store: String) {
        storeNameTextView.text = store
    }
}