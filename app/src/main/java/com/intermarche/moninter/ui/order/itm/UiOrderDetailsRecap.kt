package com.intermarche.moninter.ui.order.itm

import com.intermarche.moninter.R
import com.intermarche.moninter.core.fullAddress
import com.intermarche.moninter.core.postCodeCity
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.PaymentOption
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.widget.MixedDelegate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

data class UiOrderDetailsRecap(
    val recapItem: OrderPlaced,
    val orderNumber: String,
    val statusLabel: String,
    val statusColorRes: Int,
    val pickUpDateTime: String,
    val accessModeLabel: String,
    val accessModeImageRes: Int,
    val storeLabel: String,
    val storeAddress: String?,
    val paymentLabel: String,
    val cartDetails: String,
    val shouldShowCancellationStatus: Boolean,
    val isCancelable: Boolean,
    val canHaveEventReminder: Boolean,
    val canDisplayInvoice: Boolean,
    val canDisplayBarcode: Boolean,
    val canDisplayRelaunchOrder: Boolean = false,
    val invoiceUrl: String?,
) : MixedDelegate.Item {
    override val viewType = R.id.type_order_details_recap_item
}

private fun dateTimeFormatter(at: String) = DateTimeFormatter.ofPattern(
    "EEEE dd/MM/YYYY '$at' HH:mm",
)

internal fun OrderPlaced.toPickUpDateTimeLabel(locale: Locale = countryLocale, at: String): String {
    return pickupTimeSlot?.start?.format(dateTimeFormatter(at).withLocale(locale))?.capitalize()
        ?: ""
}

internal fun OrderPlaced.toPaymentLabel(androidResources: AndroidResources): String =
    when (paymentOption.type) {
        PaymentOption.Type.TERMINAL -> androidResources.getString(R.string.payment_type_terminal)
        PaymentOption.Type.ONLINE -> androidResources.getString(R.string.payment_type_online)
        PaymentOption.Type.PICKUP -> androidResources.getString(R.string.payment_type_pickup)
        PaymentOption.Type.DELIVERY -> androidResources.getString(R.string.payment_type_delivery)
    }

internal fun OrderPlaced.toUiOrderInformations(
    androidResources: AndroidResources,
    locale: Locale = countryLocale,
    isInList: Boolean = false,
): String {
    return totalPaid?.let {
        val formattedPrice = PriceFormatter.format(
            locale,
            currency,
            it,
        )
        if (isInList) {
            if (itemCount == 0) {
                androidResources.getString(
                    R.string.account_orders_item_detail_list_item_zero_products,
                    orderNumber,
                    formattedPrice,
                )
            } else {
                androidResources.getString(
                    R.string.account_orders_item_detail_list_item,
                    orderNumber,
                    androidResources.getPluralString(
                        R.plurals.shopping_cart_item_count,
                        itemCount,
                        itemCount,
                    ),
                    formattedPrice,
                )
            }
        } else {
            if (itemCount == 0) {
                androidResources.getString(
                    R.string.account_orders_item_detail_zero_products,
                    formattedPrice,
                )
            } else {
                androidResources.getString(
                    R.string.account_orders_item_detail,
                    androidResources.getPluralString(
                        R.plurals.shopping_cart_item_count,
                        itemCount,
                        itemCount,
                    ),
                    formattedPrice,
                )
            }
        }
    } ?: ""
}

fun OrderPlaced.getStoreLabel(resources: AndroidResources): String {
    val name = fullStoreName(store?.model, store?.city)
    return if (name.trim().isEmpty()) {
        resources.getString(R.string.store_label, storeName)
    } else {
        name
    }
}

val OrderPlaced.storeAddress: String?
    get() = fullAddress(store?.address, postCodeCity(store?.zipCode, store?.city))

val OrderPlaced.canDisplayBarcode: Boolean
    get() = when (status) {
        OrderPlaced.Status.READY -> true
        else -> false
    }
