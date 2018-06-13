package com.intermarche.moninter.ui.checkout

import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

class UiDeliverySlotDesc(deliveryMethod: AccessMode) : MixedDelegate.Item {
    override val viewType: Int
        get() = R.id.type_delivery_slot_desc

    @StringRes val titleRes = when (deliveryMethod) {
        PICKUP -> R.string.delivery_pickup_fragment_subtitle
        DRIVE -> R.string.delivery_drive_fragment_subtitle
        DRIVE24 -> R.string.delivery_drive24_fragment_subtitle
        SHIPPING -> R.string.delivery_shipping_fragment_subtitle
    }

    @StringRes val descRes = when (deliveryMethod) {
        PICKUP -> R.string.delivery_pickup_fragment_desc
        DRIVE -> R.string.delivery_drive_fragment_desc
        DRIVE24 -> R.string.delivery_drive24_fragment_desc
        SHIPPING -> R.string.delivery_shipping_fragment_desc
    }

    @DrawableRes val imgRes = when (deliveryMethod) {
        PICKUP -> R.drawable.ic_pickup
        DRIVE -> R.drawable.ic_drive
        DRIVE24 -> R.drawable.ic_drive_24
        SHIPPING -> R.drawable.ic_shipping
    }
}
