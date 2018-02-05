package com.intermarche.moninter.ui.store

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.ECommerceService

/**
 * View Model that describes e-commerce services for a given Store
 */
class StoreECommerceServicesViewModel(eCommerceServices: List<ECommerceService>?) {
    val isShown = eCommerceServices?.isNotEmpty() ?: false
    val accessModes = eCommerceServices?.map { StoreAccessModeViewModel(it) }
}

class StoreAccessModeViewModel(ecService: ECommerceService) {

    val accessModeDrawable = when (ecService.accessMode) {
        AccessMode.DRIVE -> R.drawable.ic_drive
        AccessMode.PICKUP -> R.drawable.ic_pickup
        AccessMode.SHIPPING -> R.drawable.ic_shipping
        AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    }

    val accessModeLabel = ecService.accessMode.label

    val accessModeSlot = ecService.nextSlot

}
