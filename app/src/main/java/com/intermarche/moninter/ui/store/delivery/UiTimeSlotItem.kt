package com.intermarche.moninter.ui.store.delivery

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.RayonTimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale


data class UiTimeSlotItem(val slot: TimeSlot, val closedRayons:List<RayonTimeSlot>, var selected: Boolean = false) : MixedDelegate.Item {
    override val viewType = R.id.type_delivery_slot_item

    val label = slot.formattedSlot
    val fees = if (!FeatureFlippingConfig.isLadEnabled()) "+${PriceFormatter.format(Locale.FRANCE, currency, slot.fees)}" else {
        if (slot.serviceProviders.size == 1) {
            "+${PriceFormatter.format(Locale.FRANCE, currency, slot.serviceProviders[0].deliveryCost.totalCost)}"
        } else ""
    }

    val multipleFees: String? = if (slot.serviceProviders.size > 1) {
        PriceFormatter.format(Locale.FRANCE, currency, slot.serviceProviders.minBy { it.deliveryCost.totalCost }?.deliveryCost?.totalCost ?: 0.0)
    } else null
 }
