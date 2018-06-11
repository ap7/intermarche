package com.intermarche.moninter.ui.checkout

import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

class UiDeliverySlotDesc(accessMode: AccessMode, isInSingleMode: Boolean = false, resources: AndroidResources) : MixedDelegate.Item {
    override val viewType: Int
        get() = R.id.type_delivery_slot_desc

    val title = if (!isInSingleMode) {
        resources.getString(accessMode.toSubtitle())
    } else {
        resources.getString(R.string.delivery_fragment_full_title,
                            accessMode.toLabel(resources),
                            resources.getString(accessMode.toSubtitle()))
    }

    @StringRes val descRes = when (accessMode) {
        PICKUP -> R.string.delivery_pickup_fragment_desc
        DRIVE -> R.string.delivery_drive_fragment_desc
        DRIVE24 -> R.string.delivery_drive24_fragment_desc
        SHIPPING -> R.string.delivery_shipping_fragment_desc
    }

    @DrawableRes val imgRes = accessMode.toImageRes()
}

private fun AccessMode.toSubtitle() = when (this) {
    Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_subtitle
    Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_subtitle
    Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_subtitle
    Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_subtitle
}
