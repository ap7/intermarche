package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.AVAILABLE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.FULL
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.UNAVAILABLE
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

/**
 * View Model that describes e-commerce services for a given Store
 */
class StoreECommerceServicesViewModel(
    eCommerceServices: List<ECommerceService>,
    nextTimeSlots: List<NextTimeSlot>? = null,
    onTimesSlotsRequested: ((AccessMode) -> Unit)? = null,
) {
    val isShown = eCommerceServices.isNotEmpty()
    val accessModes = eCommerceServices.map { service ->
        nextTimeSlots?.let {
            it.firstOrNull { nextTimeSlot ->
                nextTimeSlot.accessMode == service.accessMode
            }?.let { nextTimeSlot ->
                StoreAccessModeViewModel(service, nextTimeSlot, onTimesSlotsRequested)
            } ?: StoreAccessModeViewModel(service, onTimesSlotsRequested = onTimesSlotsRequested)
        } ?: StoreAccessModeViewModel(service, onTimesSlotsRequested = onTimesSlotsRequested)
    }
}

class StoreAccessModeViewModel(
    ecService: ECommerceService,
    val nextTimeSlot: NextTimeSlot? = null,
    private val onTimesSlotsRequested: ((AccessMode) -> Unit)?,
) {

    val accessModeDrawable = when (ecService.accessMode) {
        AccessMode.DRIVE -> R.drawable.ic_drive
        AccessMode.PICKUP -> R.drawable.ic_drive_pieton
        AccessMode.SHIPPING -> R.drawable.ic_mode_de_livraison
        AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    }

    private val accessMode = ecService.accessMode

    fun getAccessModeLabel(context: Context) = accessMode.toLabel(AndroidResources(context))

    fun onAccessModeClick() {
        onTimesSlotsRequested?.invoke(accessMode)
    }

    val accessModeSlot = ecService.nextSlot ?: ""

    fun getTimeSlotValue(context: Context): String {
        return nextTimeSlot?.generateTimeSlotValue(context)
            ?: context.getString(R.string.store_detail_service_not_available_time_slot)
    }
}

private fun NextTimeSlot.generateTimeSlotValue(context: Context): String {
    return when (this.timeSlot.status) {
        AVAILABLE -> context.getString(
            R.string.store_detail_service_available_time_slot,
            this.timeSlot.start.toDateFormat("EEEE dd MMMM"),
            this.timeSlot.start.toDateFormat("HH:mm"),
            this.timeSlot.end.toDateFormat("HH:mm"),
        )
        UNAVAILABLE -> context.getString(R.string.store_detail_service_not_available_time_slot)
        FULL -> context.getString(R.string.store_detail_service_full_time_slot)
        else -> context.getString(R.string.store_detail_service_not_available_time_slot)
    }
}

private fun ZonedDateTime.toDateFormat(format: String): String =
    this.format(DateTimeFormatter.ofPattern(format, countryLocale)).capitalize()
