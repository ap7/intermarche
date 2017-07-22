package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.StoreLight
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
        storeChoose.setTextColor(context.getColorCompat(R.color.light_grey))
        storeChoose.setText(R.string.store_locator_cell_choose_label)
        storeChoose.setOnClickListener { onStoreClickListener?.onStoreChosen(model.storeId) }
        setOnClickListener { onStoreClickListener?.onStoreClick(model) }
    }

    fun storeSelected() {
        storeChoose.compoundDrawables[1].tint(context.getColorCompat(R.color.light_grey))
        storeChoose.setTextColor(context.getColorCompat(R.color.light_grey))
        storeChoose.setText(R.string.store_locator_cell_chosen_label)
        storeChoose.setOnClickListener(null)
    }

    data class Model(val store: StoreLight,
                     val storeLabel: CharSequence,
                     val storeDetail: CharSequence,
                     val distance: Int) {

        val storeId = store.pos
        val position = store.address.latLon

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other?.javaClass != javaClass) return false

            other as Model

            if (storeId != other.storeId) return false
            if (position != other.position) return false

            return true
        }

        override fun hashCode(): Int {
            var result = storeId.hashCode()
            result = 31 * result + position.hashCode()
            return result
        }
    }

    interface OnStoreClickListener {
        fun onStoreChosen(storeId: String)
        fun onStoreClick(store: Model)
    }
}