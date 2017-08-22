package com.intermarche.moninter.ui.store

import android.content.Context
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.utils.Clock
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.tint
import java.util.Calendar

class StoreCellLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val storeNameTextView by bindView<TextView>(R.id.store_locator_store_cell_name)
    private val storeDetail by bindView<TextView>(R.id.store_locator_store_cell_detail)
    private val storeChoose by bindView<Button>(R.id.store_locator_store_cell_choose)
    private val drive by bindView<ImageView>(R.id.store_locator_store_cell_drive)
    private val drivePedestrian by bindView<ImageView>(R.id.store_locator_store_cell_drive_pedestrian)
    private val delivery by bindView<ImageView>(R.id.store_locator_store_cell_delivery)
    private val drive24 by bindView<ImageView>(R.id.store_locator_store_cell_drive_24)
    private val gas by bindView<ImageView>(R.id.store_locator_store_cell_gas)

    var onStoreClickListener: OnStoreClickListener? = null

    fun bind(model: Model, isMyStore: Boolean) {
        storeNameTextView.text = model.storeLabel

        storeDetail.text = context.getString(R.string.store_locator_cell_detail, model.storeDetail,
                                             model.store.getOpeningHoursMsg(object : Clock {
                                                 override fun getCurrentTime() = Calendar.getInstance().timeInMillis
                                             },
                                                                            model.store.openTill,
                                                                            context.getString(R.string.store_locator_cell_closed_msg),
                                                                            context.getString(R.string.store_locator_cell_open_till_msg)))
        setOnClickListener { onStoreClickListener?.onStoreClick(model) }
        if (!isMyStore) {
            storeChoose.compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
            storeChoose.setTextColor(context.getColorCompat(R.color.accent))
            storeChoose.setText(R.string.store_locator_cell_choose_label)
            storeChoose.setOnClickListener { onStoreClickListener?.onStoreChosen(model.storeId) }
        } else storeSelected()
        toggleServices(StoreService.from(model.store))
    }

    private fun toggleServices(servicesArray: Int) {
        if (StoreService.DRIVE.isAvailable(servicesArray)) drive.visibility = View.VISIBLE else drive.visibility = View.GONE
        if (StoreService.DRIVE_PEDESTRIAN.isAvailable(servicesArray)) drivePedestrian.visibility = View.VISIBLE else drivePedestrian.visibility = View.GONE
        if (StoreService.DELIVERY.isAvailable(servicesArray)) delivery.visibility = View.VISIBLE else delivery.visibility = View.GONE
        if (StoreService.DRIVE24.isAvailable(servicesArray)) drive24.visibility = View.VISIBLE else drive24.visibility = View.GONE
        if (StoreService.FUEL.isAvailable(servicesArray)) gas.visibility = View.VISIBLE else gas.visibility = View.GONE
    }

    private fun storeSelected() {
        storeChoose.compoundDrawables[1].tint(context.getColorCompat(R.color.light_grey))
        storeChoose.setTextColor(context.getColorCompat(R.color.light_grey))
        storeChoose.setText(R.string.store_locator_cell_chosen_label)
        storeChoose.setOnClickListener(null)
    }

    data class Model(val store: Store,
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