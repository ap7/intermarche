package com.intermarche.moninter.ui.home

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toStatusColorRes
import com.intermarche.moninter.core.toStatusLabel
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CANCELED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.CONTACT_STORE
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DELIVERED
import com.intermarche.moninter.domain.order.OrderPlaced.Status.DENIED
import com.intermarche.moninter.domain.order.pickupDateTime
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.RemoteOrderStatusConfig
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.system.AndroidResources
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale
import com.intermarche.moninter.utils.capitalize

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM 'à' HH:mm")

data class UiLastOrder(val order: OrderPlaced,
                       val title: String,
                       val pickUpDateTime: String,
                       val accessModeImageRes: Int,
                       val status: String,
                       val statusColorRes: Int)

fun OrderPlaced.toUiLastOrder(androidResources: AndroidResources,
                                 firstName: String?,
                                 locale: Locale = Locale.getDefault(),
                                 remoteOrderStatusConfig: RemoteOrderStatusConfig?) = UiLastOrder(order = this,
                                                                                                  title = getStringI18N(R.string.home_hello_title, firstName ?: ""),
                                                                                                  pickUpDateTime = toPickUpDateTimeLabel(locale),
                                                                                                  accessModeImageRes = deliveryMethod.toImageRes(),
                                                                                                  status = toStatusLabel(remoteOrderStatusConfig),
                                                                                                  statusColorRes = toStatusColorRes(androidResources, remoteOrderStatusConfig))


private fun OrderPlaced.toPickUpDateTimeLabel(locale: Locale = Locale.getDefault()): String {
    return when (this.status) {
        DELIVERED -> getStringI18N(R.string.home_delivered_order_info, deliveryDateTime?.format(dateTimeFormatter.withLocale(locale))?.capitalize() ?: "")
        CANCELED -> getStringI18N(R.string.home_canceled_order_info, cancellationDateTime?.format(dateTimeFormatter.withLocale(locale))?.capitalize() ?: "")
        DENIED, CONTACT_STORE -> getStringI18N(R.string.home_created_order_info, creationDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
        else -> return when (this.deliveryMethod) {
            SHIPPING -> {
                getStringI18N(R.string.home_pending_order_info_livraison, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
            }
            else -> {
                getStringI18N(R.string.home_pending_order_info_drive, pickupDateTime.format(dateTimeFormatter.withLocale(locale)).capitalize())
            }
        }
    }
}