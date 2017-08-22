package com.intermarche.moninter.ui.store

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
import com.intermarche.moninter.utils.Clock
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint
import java.util.Calendar


class StoreLayoutManager(private val rootView: View) {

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
                        compoundDrawables[1].tint(context.getColorCompat(R.color.light_grey))
                        setTextColor(context.getColorCompat(R.color.light_grey))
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
                        val accessModesLayout = LinearLayout(this.context).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                            setPadding(0, padding, 0, padding)
                        }

                        accessModesLayout.apply {
                            addView(View.inflate(rootView.context, R.layout.store_access_mode_header, null))
                            for ((first, second) in it.eCommerceServices) {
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
                        addView(accessModesLayout)
                    }

                    if (it.openingDays != null && it.openingDays.isNotEmpty()) {
                        val openingDaysLayout = LinearLayout(this.context)
                        openingDaysLayout.apply {
                            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                            orientation = LinearLayout.VERTICAL
                            setPadding(0, padding, 0, padding)
                        }
                        val header = rootView.context.inflate(R.layout.store_expandable_list_header, rootView as ViewGroup, false)
                        addView((header as StoreExpandableListHeaderLayout)
                                        .apply {
                                            bind(R.drawable.ic_access_time,
                                                 it.getOpeningHoursMsg(object : Clock {
                                                     override fun getCurrentTime() = Calendar.getInstance().timeInMillis
                                                 },
                                                                       it.openTill,
                                                                       context.getString(R.string.store_locator_cell_closed_msg),
                                                                       context.getString(R.string.store_locator_cell_open_till_msg)))
                                            setOnClickListener {
                                                onExpandableHeaderClick(openingDaysLayout)
                                            }
                                        })
                        openingDaysLayout.apply {
                            for ((day, slots) in it.openingDays) {
                                View.inflate(rootView.context, R.layout.store_opening_days_cell, null).apply {
                                    findViewById<TextView>(R.id.store_opening_days_cell_day)
                                            .apply { text = day.capitalize() }
                                    findViewById<TextView>(R.id.store_opening_days_cell_hours)
                                            .apply {
                                                val hours = (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
                                                    sb.apply {
                                                        slots[index].let {
                                                            if (it.from.isNotEmpty()
                                                                    && it.to.isNotEmpty()) add("${it.from} - ${it.to}")
                                                        }
                                                    }
                                                }.joinToString(" / ")
                                                text = hours
                                            }

                                    openingDaysLayout.addView(this)
                                }
                            }
                        }
                        addView(openingDaysLayout)
                        header.collapse(openingDaysLayout)
                    }

                    if (it.services != null && it.services.isNotEmpty()) {
                        val servicesLayout = LinearLayout(this.context)
                        servicesLayout.apply {
                            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                            orientation = LinearLayout.VERTICAL
                            setPadding(0, padding, 0, padding)
                        }
                        val header = View.inflate(rootView.context, R.layout.store_expandable_list_header, null)
                        addView((header as StoreExpandableListHeaderLayout)
                                        .apply {
                                            bind(R.drawable.ic_settings, resources.getString(R.string.store_detail_services_title))
                                            setOnClickListener {
                                                onExpandableHeaderClick(servicesLayout)
                                            }
                                        })
                        servicesLayout.apply {

                            for ((serviceCode, serviceName) in it.services) {
                                View.inflate(rootView.context, R.layout.store_services_cell, null).apply {
                                    findViewById<TextView>(R.id.store_services_cell_title)
                                            .apply { text = serviceName }
                                    findViewById<ImageView>(R.id.store_services_cell_icon)
                                            .apply {
                                                when (serviceCode) {
                                                    Services.FUEL.value -> setImageResource(R.drawable.ic_local_gas_station)
                                                    Services.RESTAURANT.value -> setImageResource(R.drawable.ic_restaurant)
                                                    Services.BAKERY.value -> setImageResource(R.drawable.ic_donut_small)
                                                    else -> visibility = View.GONE
                                                }
                                            }

                                    servicesLayout.addView(this)
                                }
                            }
                        }
                        addView(servicesLayout)
                        header.collapse(servicesLayout)
                    }

                }
            }
        }
    }
}