package com.intermarche.moninter.ui.store.delivery

import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.databinding.DeliverySlotListItemBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.widget.ViewHolderDelegate
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class TimeSlotItemView(
    override val view: View,
    private val onTimeSlotSelected: ((UiTimeSlotItem) -> Unit)? = null,
    private val tagManager: TagManager
) : ViewHolderDelegate<UiTimeSlotItem> {

    private val timeSlotView = view.findViewById<TextView>(R.id.delivery_slot_picker_time)
    private val timeSlotFeesView = view.findViewById<TextView>(R.id.delivery_slot_picker_fees)
    private val bindings = DeliverySlotListItemBinding.bind(view)

    init {
        bindings.selected = false
    }

    override fun bindItem(item: UiTimeSlotItem) {
        bindings.selected = item.selected
        timeSlotView.wording = item.label

        if (item.slot.freeShipping) {
            timeSlotFeesView.go()
        } else {
            if (FeatureFlippingConfig.isLadEnabled()) {
                item.slot.minFees?.let {
                    if (it > 0) {
                        val fees = PriceFormatter.format(countryLocale, currency, it)
                        timeSlotFeesView.show()
                        if (item.slot.serviceProviders.size > 1) {
                            timeSlotFeesView.wording = view.context.getString(
                                R.string.delivery_shipping_slots_from_price,
                                fees
                            )
                        } else {
                            timeSlotFeesView.wording = fees
                        }
                    } else timeSlotFeesView.go()
                } ?: run {
                    if (item.slot.fees > 0) {
                        timeSlotFeesView.show()
                        timeSlotFeesView.wording = item.fees
                    } else timeSlotFeesView.go()
                }
            } else {
                if (item.slot.fees > 0) {
                    timeSlotFeesView.show()
                    timeSlotFeesView.wording = item.fees
                } else timeSlotFeesView.go()
            }
        }
        onTimeSlotSelected?.let {
            view.context?.let {
                GlobalScope.launch(Dispatchers.IO) {
                    tagManager.tagEvent(
                        appellant = it.getString(R.string.interaction_checkout_choose_time_slot),
                        DateFormatter.formatSlotTag(item.slot.start)
                    )
                }
            }
            view.setOnClickListener { it(item) }
        }

        bindings.executePendingBindings()
    }
}
