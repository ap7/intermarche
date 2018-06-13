package com.intermarche.moninter.ui.store.delivery

import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.GridLayoutManager.SpanSizeLookup
import android.support.v7.widget.RecyclerView
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.availableSlots
import com.intermarche.moninter.domain.store.delivery.format
import com.intermarche.moninter.ui.checkout.DeliverySlotDescView
import com.intermarche.moninter.ui.checkout.UiDeliverySlotDesc
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.unsafeLazy

class TimeSlotsView(private val view: RecyclerView,
                    private val accessMode: AccessMode,
                    days: List<DeliveryMethod.Day>) {

    private val adapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiDeliverySlotDesc>(R.id.type_delivery_slot_desc,
                                                 R.layout.delivery_slot_desc,
                                                 { view -> DeliverySlotDescView(view) }),

                Binder<Item, UiTimeSlotItem>(R.id.type_delivery_slot_item,
                                             R.layout.delivery_slot_list_item,
                                             { view -> TimeSlotItemView(view) }
                ),
                Binder<Item, Header>(R.id.type_delivery_slot_header,
                                     R.layout.delivery_slot_list_header,
                                     { view -> HeaderView(view) }
                )
        )).also { view.adapter = it }
    }

    init {
        view.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int = when (adapter.getItemViewType(position)) {
                        R.id.type_delivery_slot_item -> 1
                        else -> 3
                    }
                }
            }
        }
        setData(days)
    }

    private fun setData(items: Collection<DeliveryMethod.Day>) {
        val listItems = items.fold(mutableListOf<Item>()) { acc, day ->
            acc.apply {
                add(Header(day.format(), computeHeaderCount(day.availableSlots.size, day.timeSlots.size)))
                day.availableSlots.takeIf { it.isNotEmpty() }?.forEach { slot -> add(UiTimeSlotItem(slot)) }
            }
        }
        listItems.add(0, UiDeliverySlotDesc(accessMode))
        adapter.setItems(listItems)
    }

    /* ***************** */
    /*       Header      */
    /* ***************** */

    private fun computeHeaderCount(availableSlotsCount: Int, totalSlotsCount: Int) =
            if (availableSlotsCount == 0) view.context.getString(R.string.delivery_slot_picker_list_header_full)
            else view.context.resources.getQuantityString(R.plurals.delivery_slot_picker_list_header_count, availableSlotsCount, availableSlotsCount, totalSlotsCount)

    data class Header(val day: CharSequence, val count: CharSequence) : Item {
        override val viewType = R.id.type_delivery_slot_header
    }

    class HeaderView(override val view: View) : ViewHolderDelegate<Header> {
        private val day = view.findViewById<TextView>(R.id.delivery_slot_picker_day)
        private val count = view.findViewById<TextView>(R.id.delivery_slot_picker_slots_count)
        override fun bindItem(item: Header) {
            day.text = item.day
            count.text = item.count
        }
    }
}