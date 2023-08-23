package com.intermarche.moninter.ui.checkout.packages

import android.content.Context
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageResource
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package.ShippingType
import com.intermarche.moninter.domain.store.delivery.formatDeliveryDatePackages
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

open class ShippingPackageItemViewModel(
    val packId: Int,
    val timeToShip: Int?,
    val shippingType: ShippingType,
    val isEnabled: Boolean = true,
    override val layout: Int = R.layout.seller_picked_deliviery_item,
    override val variable: Int = BR.model,
    val fullDate: Boolean = true,
    val isOrderRecapView: Boolean = false,
    val days: String,
) : AutobindedViewModel {
    val isFree = shippingType.price == 0.0
    val priceFormatted = PriceFormatter.format(price = shippingType.price ?: 0.0)
    val name: String? = shippingType.name
    val minDateDelivery: String? =
        formatDeliveryDatePackages(shippingType.totalDeliveryTime ?: timeToShip, fullDate, days = days)
    val minDateDeliveryVisibility: ObservableBoolean =
        ObservableBoolean(shippingType.totalDeliveryTime != null || timeToShip != null)

    val iconResource: Int = shippingType.type?.toImageResource() ?: -1

    fun getTextColorRes(): Int {
        return if (isEnabled) {
            if (isFree) R.color.positive_color else R.color.primary
        } else {
            R.color.grey400
        }
    }

    fun getFeeTitle(context: Context): String {
        return if (shippingType.type == RETPDV) {
            context.getString(if (isOrderRecapView) R.string.order_recap_mkp_drive_fee_title else R.string.recap_mkp_drive_fee_title)
        } else {
            context.getString(if (isOrderRecapView) R.string.order_recap_mkp_shipping_fee_title else R.string.recap_mkp_shipping_fee_title)
        }
    }
}

class ShippingPackageChoosePackageItemViewModel(
    packId: Int,
    timeToShip: Int?,
    shippingType: ShippingType,
    override val layout: Int = R.layout.seller_package_delivery_item,
    private val onPackageChosen: ((Int, ShippingType) -> Unit)?,
    fullDate: Boolean = false,
    days: String,
) : ShippingPackageItemViewModel(
    packId = packId,
    shippingType = shippingType,
    timeToShip = timeToShip,
    layout = R.layout.seller_package_delivery_item,
    fullDate = fullDate,
    days = days,
) {
    val checked: ObservableBoolean = ObservableBoolean(false)
    fun onClick() {
        if (!checked.get()) {
            checked.set(true)
        }
        onPackageChosen?.invoke(packId, shippingType)
    }
}
