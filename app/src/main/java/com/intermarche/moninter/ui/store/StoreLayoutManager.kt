package com.intermarche.moninter.ui.store

import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.OpeningHour
import com.intermarche.moninter.data.store.StoreLight
import com.intermarche.moninter.utils.findView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.tint

class StoreLayoutManager(private val rootView: View) {


    enum class AccessMode(val value: Int, val label: String) {
        DRIVE(1, "Drive Auto"),
        DRIVE24(2, "Drive 24"),
        DRIVE_PEDESTRIAN(3, "Retrait"),
        DELIVERY(4, "Livraison");

        override fun toString() = label
    }

    private fun fillView(resourceId: Int, label: String, detail: String, view: View) {
        view.findView<TextView>(R.id.store_access_mode_cell_title).text = label
        view.findView<TextView>(R.id.store_access_mode_cell_detail).text = detail
        view.findView<ImageView>(R.id.store_access_mode_cell_icon).setImageResource(resourceId)
    }

    fun  bind(store: StoreLight) {
        store.let {
            rootView.apply {
                (findViewById(R.id.store_label) as TextView).text = "Intermarché ${it.tradeNameLabel}"
                (findViewById(R.id.store_address) as TextView).text = it.address.toString()
                (findViewById(R.id.store_tel) as TextView).text = it.tel
                (findViewById(R.id.store_cta_call) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                (findViewById(R.id.store_cta_choose) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                (findViewById(R.id.store_cta_goto) as Button).compoundDrawables[1].tint(context.getColorCompat(R.color.accent))

                (findViewById(R.id.store_details_view) as LinearLayout).apply {
                    if (it.eCommerceServices.hasAtLeastAService()) {
                        addView(View.inflate(rootView.context, R.layout.store_access_mode_header, null))
                        for ((first, second) in it.eCommerceServices.toArray()) {
                            View.inflate(rootView.context, R.layout.store_access_mode_cell, null).apply {

                                when (first) {
                                    AccessMode.DRIVE -> fillView(R.drawable.ic_directions_car, AccessMode.DRIVE.label, second, this)
                                    AccessMode.DRIVE_PEDESTRIAN -> fillView(R.drawable.ic_directions_walk, AccessMode.DRIVE_PEDESTRIAN.label, second, this)
                                    AccessMode.DELIVERY -> fillView(R.drawable.ic_local_shipping, AccessMode.DELIVERY.label, second, this)
                                    AccessMode.DRIVE24 -> fillView(R.drawable.ic_local_convenience_store, AccessMode.DRIVE24.label, second, this)
                                }

                                addView(this)
                            }
                        }
                    } else {
                        visibility = View.GONE
                    }

                }
                (findViewById(R.id.store_opening_hours_list) as NonScrollExpandableListView).apply {
                    if (it.openingHours.isNotEmpty()) {
                        visibility = View.VISIBLE
                        dividerHeight = 0

                        val map = HashMap<Int, List<OpeningHour>>()
                        map.put(0, it.openingHours)
                        setAdapter(NonScrollExpandableListViewAdapter(rootView.context, mutableListOf("Ouvert jusqu'à 20:00"), map))
                    } else {
                        visibility = View.GONE
                    }
                }
            }
        }
    }
}