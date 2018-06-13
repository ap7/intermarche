package com.intermarche.moninter.ui.checkout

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
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.ZonedDateTime

class DeliverySlotsView(private val view: RecyclerView,
                        private val deliveryMethod: AccessMode,
                        days: List<DeliveryMethod.Day>,
                        private val loyaltyBenefitExpirationDate: ZonedDateTime?,
                        onDeliverySlotSelected: (UiDeliverySlotItem) -> Unit) {

    private val adapter by unsafeLazy {
        val itemViewCallbacks = object : DeliverySlotItemView.Callbacks {
            override fun onSlotClick(item: UiDeliverySlotItem) = onDeliverySlotSelected(item)
        }
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiDeliverySlotDesc>(R.id.type_delivery_slot_desc,
                                                 R.layout.delivery_slot_desc,
                                                 { view -> DeliverySlotDescView(view) }),

                Binder<Item, UiDeliverySlotItem>(R.id.type_delivery_slot_item,
                                                 R.layout.delivery_slot_list_item,
                                                 { view -> DeliverySlotItemView(view, itemViewCallbacks) }
                ),
                Binder<Item, Header>(R.id.type_delivery_slot_header,
                                     R.layout.delivery_slot_list_header,
                                     { view -> HeaderView(view) }
                ),
                Binder<Item, TimeSlotErrorMessage>(R.id.type_delivery_slot_bonus_expiration,
                                                   R.layout.delivery_slots_error_message,
                                                   { view -> DeliverySlotErrorView(view) }
                )
        )).also { view.adapter = it }
    }

    init {
        view.apply {
            layoutManager = GridLayoutManager(context, 3).apply {
                spanSizeLookup = object : SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int =
                            when (adapter.getItemViewType(position)) {
                                R.id.type_delivery_slot_item -> 1
                                else -> 3
                            }
                }
            }
        }
        setData(days)
    }

    private fun setData(items: Collection<DeliveryMethod.Day>) {
        var isLoyaltyWarningAlreadyShown = false
        val listItems = items.fold(mutableListOf<Item>()) { acc, day ->
            acc.apply {
                add(Header(day.format(), computeHeaderCount(day.availableSlots.size, day.timeSlots.size)))
                loyaltyBenefitExpirationDate?.let {
                    if (!isLoyaltyWarningAlreadyShown && it.toLocalDate().isBefore(day.date) && day.availableSlots.isNotEmpty()) {
                        this.add(TimeSlotErrorMessage())
                        isLoyaltyWarningAlreadyShown = true
                    }
                }
                day.availableSlots.takeIf { it.isNotEmpty() }?.forEach { slot -> add(UiDeliverySlotItem(slot)) }
            }
        }
        listItems.add(0, UiDeliverySlotDesc(deliveryMethod))
        adapter.setItems(listItems, notifyChanges = false)
    }

    /* ***************** */
    /*       Header      */
    /* ***************** */

    private fun computeHeaderCount(availableSlotsCount: Int, totalSlotsCount: Int): String {
        if (availableSlotsCount == 0) return view.context.getString(R.string.delivery_slot_picker_list_header_full)
        return view.context.resources.getQuantityString(R.plurals.delivery_slot_picker_list_header_count, availableSlotsCount, availableSlotsCount, totalSlotsCount)
    }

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

    class TimeSlotErrorMessage : Item {
        override val viewType = R.id.type_delivery_slot_bonus_expiration
    }

    class DeliverySlotErrorView(override val view: View) : ViewHolderDelegate<TimeSlotErrorMessage> {
        override fun bindItem(item: TimeSlotErrorMessage) {
        }
    }

}