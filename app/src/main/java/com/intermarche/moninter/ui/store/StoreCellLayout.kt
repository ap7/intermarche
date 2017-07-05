package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.tint

class StoreCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val storeNameTextView by bindView<TextView>(R.id.store_locator_store_cell_name)
    private val storeDetail by bindView<TextView>(R.id.store_locator_store_cell_detail)
    private val storeChoose by bindView<Button>(R.id.store_locator_store_cell_choose)

    var onStoreClickListener: OnStoreClickListener? = null

    fun bind(model: Model) {
        storeNameTextView.text = model.storeLabel
        storeDetail.text = model.storeDetail
        storeChoose.compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
        storeChoose.setOnClickListener { onStoreClickListener?.onStoreChosen(model.storeId) }
        setOnClickListener { onStoreClickListener?.onStoreClick(model.storeId) }
    }


    data class Model(val storeId: String,
                     val storeLabel: CharSequence,
                     val storeDetail: CharSequence,
                     val distance: Int,
                     val position: LatLon)

    interface OnStoreClickListener {
        fun onStoreChosen(storeId: String)
        fun onStoreClick(storeId: String)
    }
}