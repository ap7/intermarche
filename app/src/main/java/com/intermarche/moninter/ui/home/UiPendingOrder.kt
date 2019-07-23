package com.intermarche.moninter.ui.home

import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.pickupDateTime
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM 'à' HH:mm")

data class UiPendingOrder(val order: OrderPlaced,
                          val title: String,
                          val pickUpDateTime: String,
                          val accessModeImageRes: Int,
                          val status: String,
                          val statusColorRes: Int)

fun OrderPlaced.toUiPendingOrder(androidResources: AndroidResources,
                                 firstName: String?,
                                 locale: Locale = Locale.getDefault()) = UiPendingOrder(order = this,
                                                                                        title = androidResources.getString(R.string.home_hello_title, firstName?.let { it } ?: ""),
                                                                                        pickUpDateTime = toPickUpDateTimeLabel(androidResources, locale),
                                                                                        accessModeImageRes = deliveryMethod.toImageRes(),
                                                                                        status = toStatusLabel(androidResources),
                                                                                        statusColorRes = toStatusColorRes())


private fun OrderPlaced.toPickUpDateTimeLabel(androidResources: AndroidResources, locale: Locale = Locale.getDefault()): String {
    return when (this.deliveryMethod) {
        SHIPPING -> {
            if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) {
                androidResources.getString(R.string.home_pending_order_info_livraison, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
            } else androidResources.getString(R.string.home_pending_order_info_livraison_legacy, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
        }
        else -> {
            if (LocalFeatureFlipping.isFeatureActivated(HOME_V2)) {
                androidResources.getString(R.string.home_pending_order_info_drive, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
            } else androidResources.getString(R.string.home_pending_order_info_drive_legacy, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
        }
    }
}