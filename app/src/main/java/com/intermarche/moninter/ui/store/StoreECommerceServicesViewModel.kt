package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.system.AndroidResources

/**
 * View Model that describes e-commerce services for a given Store
 */
class StoreECommerceServicesViewModel(eCommerceServices: List<ECommerceService>, onTimesSlotsRequested: ((AccessMode) -> Unit)? = null) {
    val isShown = eCommerceServices.isNotEmpty()
    val accessModes = eCommerceServices.map { StoreAccessModeViewModel(it, onTimesSlotsRequested) }
}

class StoreAccessModeViewModel(ecService: ECommerceService, private val onTimesSlotsRequested: ((AccessMode) -> Unit)?) {

    val accessModeDrawable = when (ecService.accessMode) {
        AccessMode.DRIVE -> R.drawable.ic_drive
        AccessMode.PICKUP -> R.drawable.ic_pickup
        AccessMode.SHIPPING -> R.drawable.ic_shipping
        AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    }

    private val accessMode = ecService.accessMode

    fun getAccessModeLabel(context: Context) = accessMode.toLabel(AndroidResources(context))

    fun onAccessModeClick() {
        onTimesSlotsRequested?.invoke(accessMode)
    }

    val accessModeSlot = ecService.nextSlot ?: ""

}
