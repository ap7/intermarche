package com.intermarche.moninter.ui.checkout.recap

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.core.toImageRes
import com.intermarche.moninter.core.toLabel
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.PartnerType.INTERNE
import com.intermarche.moninter.domain.store.delivery.formatDay
import com.intermarche.moninter.domain.store.delivery.formattedSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.delivery.DeliveryPartnerDescriptionDialogFragment
import com.intermarche.moninter.ui.checkout.orderrecap.SellerOrderRecapViewHolder
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.addEventToCalendar

class RecapDeliveryItemItm(
    val timeSlot: TimeSlot?,
    val accessMode: AccessMode?,
    private val pickedPartner: ServiceProviderMetaData?,
    private val shippingExtraCostViewModel: ShippingExtraCostViewModel?,
    val details: SellerOrderRecapViewHolder? = null,
    val isEnabled: Boolean = true,
    val isOrderRecap: Boolean = false,
    private val storeName: String? = null,
    private val tagManager: TagManager,
) : AutobindedViewModel {
    override val layout: Int = R.layout.recap_delivery_item
    override val variable: Int = BR.model

    fun getTitle(context: Context): String {
        return accessMode?.toLabel(AndroidResources(context)) ?: ""
    }

    fun isPartnerVisible(): Boolean {
        return pickedPartner?.partnerType?.let {
            it != INTERNE
        } ?: false
    }

    fun getPartnerImageUrl(): String? {
        return pickedPartner?.image
    }

    fun getDeliveryIconResource(): Int {
        return accessMode?.toImageRes() ?: -1
    }

    fun getDeliveryDate(): String {
        return timeSlot?.start?.formatDay() ?: ""
    }

    fun getMarginTop(context: Context): Float {
        return if (isOrderRecap) {
            context.resources.getDimension(R.dimen.value_4dp)
        } else {
            context.resources.getDimension(
                R.dimen.zero,
            )
        }
    }

    fun getDeliveryTime(): String {
        return timeSlot?.formattedSlot ?: ""
    }

    fun getDeliveryPrice(context: Context): String? {
        val partnerDeliveryCost = getPartnerDeliveryCost()
        return when {
            timeSlot == null || (timeSlot.fees == .0 && isOrderRecap && accessMode != SHIPPING) -> {
                null
            }
            timeSlot.fees == .0 && getPartnerDeliveryCost() == null -> {
                context.getString(R.string.free_fee)
            }
            partnerDeliveryCost != null -> {
                PriceFormatter.format(price = partnerDeliveryCost)
            }
            else -> {
                PriceFormatter.format(price = timeSlot.fees)
            }
        }
    }

    private fun getPartnerDeliveryCost(): Double? {
        return timeSlot
            ?.serviceProviders
            ?.firstOrNull { it.id == pickedPartner?.idServiceProvider }
            ?.deliveryCost
            ?.totalCost
    }

    fun getDeliveryColor(): Int {
        return if (isEnabled) {
            val fees = timeSlot?.fees ?: .0
            val partnerFees = getPartnerDeliveryCost() ?: .0
            if (fees == .0 && partnerFees == .0) {
                R.color.positive_color
            } else {
                R.color.red
            }
        } else {
            R.color.grey400
        }
    }

    fun onDeliveryPartnerClicked(context: Context) {
        if (context is AppCompatActivity) {
            pickedPartner?.let {
                shippingExtraCostViewModel?.let {
                    context.supportFragmentManager.let { manager ->
                        DeliveryPartnerDescriptionDialogFragment.newInstance(
                            pickedPartner = pickedPartner,
                            deliveryRule = shippingExtraCostViewModel.getLabel(context.resources),
                        )
                            .show(
                                manager,
                                DeliveryPartnerDescriptionDialogFragment.TAG_DELIVERY_PARTNER_DESC_DIALOG,
                            )
                    }
                }
            }
        }
    }

    fun onAddReminderClick(context: Context) {
        tagManager.tagEvent(
            context.getString(R.string.interaction_add_to_agenda),
            context.getString(R.string.interaction_success),
        )
        timeSlot?.let {
            context.addEventToCalendar(
                title = context.resources.getString(R.string.itm_order_reminder_event_title),
                startDate = it.start,
                endDate = it.end,
                location = storeName,
            )
        }
    }
}
