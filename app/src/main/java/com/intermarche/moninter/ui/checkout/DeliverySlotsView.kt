package com.intermarche.moninter.ui.checkout

import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.GridLayoutManager
import android.support.v7.widget.GridLayoutManager.SpanSizeLookup
import android.support.v7.widget.RecyclerView
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.availableSlots
import com.intermarche.moninter.domain.store.delivery.format
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.widget.ArrayAdapter
import com.intermarche.moninter.ui.shared.widget.Binder
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.ui.shared.widget.MixedDelegate.Item
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.store.delivery.TimeSlotItemView
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView.Header
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView.HeaderView
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.ui.store.delivery.toSlotsAvailableCount
import com.intermarche.moninter.ui.widget.TimeSlotDividerItemDecoration
import com.intermarche.moninter.utils.unsafeLazy
import org.threeten.bp.ZonedDateTime

class DeliverySlotsView(private val view: RecyclerView,
                        private val deliveryMethod: AccessMode,
                        days: List<DeliveryMethod.Day>,
                        private val benefitExpirationDate: ZonedDateTime? = null,
                        onDeliverySlotSelected: ((UiTimeSlotItem) -> Unit)? = null) {

    private val adapter by unsafeLazy {
        ArrayAdapter<Item>(MixedDelegate(
                Binder<Item, UiDeliverySlotDesc>(R.id.type_delivery_slot_desc,
                                                 R.layout.delivery_slot_desc,
                                                 { view -> DeliverySlotDescView(view) }),
                Binder<Item, UiTimeSlotItem>(R.id.type_delivery_slot_item,
                                             R.layout.delivery_slot_list_item,
                                             { view -> TimeSlotItemView(view, onDeliverySlotSelected) }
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
            addItemDecoration(TimeSlotDividerItemDecoration(context))
        }
        setData(days)
    }

    private fun setData(items: Collection<DeliveryMethod.Day>) {
        var isLoyaltyWarningAlreadyShown = false
        val listItems = items.fold(mutableListOf<Item>()) { acc, day ->
            acc.apply {
                //                if (acc.isNotEmpty()) add(Divider())
                add(Header(day.format(), day.toSlotsAvailableCount(AndroidResources(view.context))))
                benefitExpirationDate?.let {
                    if (!isLoyaltyWarningAlreadyShown && it.toLocalDate().isBefore(day.date) && day.availableSlots.isNotEmpty()) {
                        this.add(TimeSlotErrorMessage())
                        isLoyaltyWarningAlreadyShown = true
                    }
                }
                day.availableSlots.takeIf { it.isNotEmpty() }?.let {
                    it.forEach { slot -> add(UiTimeSlotItem(slot)) }
                }
            }
        }
        listItems.add(0, UiDeliverySlotDesc(deliveryMethod))
        adapter.setItems(listItems, notifyChanges = false)
    }

    /* ***************** */
    /*       VIEWS      */
    /* ***************** */

    class TimeSlotErrorMessage : Item {
        override val viewType = R.id.type_delivery_slot_bonus_expiration
    }

    class DeliverySlotErrorView(override val view: View) : ViewHolderDelegate<TimeSlotErrorMessage> {
        override fun bindItem(item: TimeSlotErrorMessage) {
        }
    }

}