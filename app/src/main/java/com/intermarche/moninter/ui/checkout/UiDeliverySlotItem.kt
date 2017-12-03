package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.checkout.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.checkout.formattedSlot
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale


data class UiDeliverySlotItem(val slot: TimeSlot) : MixedDelegate.Item {
    override val viewType = R.id.type_delivery_slot_item

    val slotFormatted = slot.formattedSlot
    val feesFormatted = "+${PriceFormatter.format(Locale.FRANCE, currency, slot.fees.toDouble())}"
}