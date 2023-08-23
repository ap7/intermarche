package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.RayonTimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

data class UiTimeSlotItem(
    val slot: TimeSlot,
    val closedRayons: List<RayonTimeSlot>,
    var selected: Boolean = false,
) : MixedDelegate.Item {
    override val viewType = R.id.type_delivery_slot_item

    val label = slot.formattedSlot
    val fees = "+${PriceFormatter.format(countryLocale, currency, slot.fees)}"
}
