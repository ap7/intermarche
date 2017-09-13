package com.intermarche.moninter.ui.store

import android.animation.LayoutTransition
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.Store.AccessMode
import com.intermarche.moninter.data.store.Store.Services
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint
import java.util.Calendar


class StoreDetailLayoutManager(private val rootView: View) {

    interface OnCtaClickListener {
        fun onCallClick(tel: String)
        fun onStoreChosen(store: Store)
        fun onItineraryClick(address: Store.Address)
    }

    var onCtaClickListener: OnCtaClickListener? = null
        set(value) {
            field = value
        }

    private fun fillView(resourceId: Int, label: String, detail: String?, view: View) {
        view.findViewById<TextView>(R.id.store_access_mode_cell_title).text = label
        view.findViewById<TextView>(R.id.store_access_mode_cell_detail).apply {
            if (detail.isNullOrEmpty()) visibility = View.GONE
            else text = detail
        }
        view.findViewById<ImageView>(R.id.store_access_mode_cell_icon).setImageResource(resourceId)
    }

    fun bind(store: Store, isMyStore: Boolean) {
        store.let {
            val tel = it.contact?.tel
            val address = it.address
            rootView.apply {
                findViewById<TextView>(R.id.store_label).setText(context.getString(R.string.store_detail_label, it.modelLabel, it.tradeNameLabel, it.address.townLabel))
                findViewById<TextView>(R.id.store_address).setText(it.address.toString())
                findViewById<TextView>(R.id.store_tel).setText(tel)
                findViewById<Button>(R.id.store_cta_call).apply {
                    if (tel != null && tel.isNotEmpty()) {
                        visibility = View.VISIBLE
                        compoundDrawables[1].tint(context.getColorCompat(R.color.accent))

                        setOnClickListener {
                            onCtaClickListener?.onCallClick(tel)
                        }
                    } else {
                        visibility = View.GONE
                    }
                }
                findViewById<Button>(R.id.store_cta_choose).apply {
                    if (isMyStore) {
                        compoundDrawables[1].tint(context.getColorCompat(R.color.grey_border))
                        setTextColor(context.getColorCompat(R.color.grey_border))
                        setText(R.string.store_locator_cell_chosen_label)
                    } else {
                        compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                        setTextColor(context.getColorCompat(R.color.accent))
                        setOnClickListener {
                            onCtaClickListener?.onStoreChosen(store)
                        }
                    }
                }
                findViewById<Button>(R.id.store_cta_goto).apply {
                    compoundDrawables[1].tint(context.getColorCompat(R.color.accent))
                    setOnClickListener {
                        onCtaClickListener?.onItineraryClick(address)
                    }
                }

                findViewById<LinearLayout>(R.id.store_details_view).apply {
                    val dpValue = 8
                    val d = context.resources.displayMetrics.density
                    val padding = (dpValue * d).toInt()

                    if (it.eCommerceServices != null && it.eCommerceServices.isNotEmpty()) {
                        val accessModesLayout = LinearLayout(this.context)
                        setExpandableHeaderParam(accessModesLayout, padding)
                        setEcommerceServices(this, accessModesLayout, store)
                    }

                    if (it.openingDays != null && it.openingDays.isNotEmpty()) {
                        val openingDaysLayout = LinearLayout(this.context)
                        setExpandableHeaderParam(openingDaysLayout, padding)
                        setOpeningDays(this, openingDaysLayout, padding, store)
                    }

                    if (it.services != null && it.services.isNotEmpty()) {
                        val servicesLayout = LinearLayout(this.context)
                        setExpandableHeaderParam(servicesLayout, padding)
                        setServices(this, servicesLayout, padding, store)
                    }

                }
            }
        }
    }

    private fun setExpandableHeaderParam(linearlayout: LinearLayout, padding: Int) {
        linearlayout.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        linearlayout.orientation = LinearLayout.VERTICAL
        linearlayout.setPadding(0, padding, 0, padding)
    }

    private fun setEcommerceServices(parentView: LinearLayout, targetLinearlayout: LinearLayout, store: Store) {
        targetLinearlayout.apply {
            parentView.addView(View.inflate(rootView.context, R.layout.store_access_mode_header, null))
                for ((first, second) in store.eCommerceServices!!) {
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
        }
        parentView.addView(targetLinearlayout)
    }

    private fun setOpeningDays(parentView: LinearLayout, targetLinearlayout: LinearLayout, padding: Int, store: Store) {
        val header = rootView.context.inflate(R.layout.store_expandable_list_header, rootView as ViewGroup, false)
        parentView.addView((header as StoreExpandableListHeaderLayout)
                                   .apply {
                                       bind(R.drawable.ic_access_time,
                                            store.getOpeningHoursMsg(Calendar.getInstance().timeInMillis,
                                                                     context.getString(R.string.store_locator_cell_closed_msg),
                                                                     context.getString(R.string.store_locator_cell_open_till_msg)))
                                       setOnClickListener {
                                           onExpandableHeaderClick(targetLinearlayout)
                                       }
                                   })
        for ((day, slots) in store.openingDays!!) {
            View.inflate(rootView.context, R.layout.store_opening_days_cell, null)?.apply {
                findViewById<TextView>(R.id.store_opening_days_cell_day)?.setText(day.capitalize())
                findViewById<TextView>(R.id.store_opening_days_cell_hours)?.setText(store.getTimeSlotsMsg(slots))
                targetLinearlayout.addView(this)
            }
        }
        parentView.addView(targetLinearlayout)
        header.collapse(targetLinearlayout)
    }

    private fun setServices(parentView: LinearLayout, targetLinearlayout: LinearLayout, padding: Int, store: Store) {
        val header = View.inflate(rootView.context, R.layout.store_expandable_list_header, null)
        parentView.addView((header as StoreExpandableListHeaderLayout)
                                   .apply {
                                       bind(R.drawable.ic_settings, resources.getString(R.string.store_detail_services_title))
                                       setOnClickListener {
                                           onExpandableHeaderClick(targetLinearlayout)
                                       }
                                   })

            for ((serviceCode, serviceName) in store.services!!) {
                View.inflate(rootView.context, R.layout.store_services_cell, null).apply {
                    findViewById<TextView>(R.id.store_services_cell_title)?.setText(serviceName)
                    targetLinearlayout.addView(this)
                }
            }

        parentView.addView(targetLinearlayout)
        header.collapse(targetLinearlayout)
    }
}