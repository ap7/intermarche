package com.intermarche.moninter.ui.home

import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.pickupDateTime
import com.intermarche.moninter.system.AndroidResources
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter = DateTimeFormatter.ofPattern("EEEE dd/MM 'à' HH:mm")

data class UiPendingOrder(val order: OrderPlaced,
                          val pickUpDateTime: String,
                          val accessModeImageRes: Int,
                          val status: String,
                          val statusColorRes: Int)

fun OrderPlaced.toUiPendingOrder(androidResources: AndroidResources,
                                 locale: Locale = Locale.getDefault()) = UiPendingOrder(order = this,
                                                                                        pickUpDateTime = toPickUpDateTimeLabel(locale),
                                                                                        accessModeImageRes = deliveryMethod.toImageRes(),
                                                                                        status = toStatusLabel(androidResources),
                                                                                        statusColorRes = toStatusColorRes())


private fun OrderPlaced.toPickUpDateTimeLabel(locale: Locale = Locale.getDefault()): String {
    return pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize()
}