package com.intermarche.moninter.ui.checkout.payment

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.domain.store.delivery.Fee
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import com.intermarche.moninter.domain.store.delivery.PartnerType.INTERNE
import com.intermarche.moninter.ui.checkout.delivery.DeliveryPartnerDescriptionDialogFragment
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter

class PaymentDeliveryFeesViewModel : AutobindedViewModel {
    override val layout: Int = R.layout.payment_delivery_fees
    override val variable: Int = BR.viewModel

    val lines: List<AutobindedViewModel>

    constructor(pkgs: List<SynchronizedItems.Delivery.Package>) {
        lines = listOf(
            PaymentDeliveryFeesLineViewModel(
                null,
                pkgs.sumOf { it.pickedShippingType?.price ?: 0.0 }
            )
        )
    }

    constructor(
        pickedPartner: ServiceProviderMetaData?,
        shippingExtraCostViewModel: ShippingExtraCostViewModel?,
        fees: List<Fee>
    ) {
        val models = ArrayList<AutobindedViewModel>()

        pickedPartner?.let {
            models.add(PaymentDeliveryPartnerDetailModel(pickedPartner, shippingExtraCostViewModel))
        }

        listOf(PREPARATION, DELIVERY, VOLUME, LOCATION).forEach { type ->
            val fee = fees.find { it.type == type }
            if (fee != null) {
                when (type) {
                    PREPARATION,
                    DELIVERY -> models.add(
                        PaymentDeliveryFeesLineViewModel(
                            type, fee.amount.value, fee.amount.isFree
                        )
                    )
                    VOLUME,
                    LOCATION -> if (fee.amount.value > 0)
                        models.add(PaymentDeliveryFeesLineViewModel(type, fee.amount.value))
                }
            }
        }

        this.lines = models
    }
}

class PaymentDeliveryPartnerDetailModel(
    private val pickedPartner: ServiceProviderMetaData,
    private val shippingExtraCostViewModel: ShippingExtraCostViewModel?
) : AutobindedViewModel {

    override val layout: Int = R.layout.delivery_partner_details
    override val variable: Int = BR.model

    fun getPartnerImageUrl(): String? {
        return pickedPartner.image
    }

    fun isPartnerVisible(): Boolean {
        return pickedPartner.partnerType?.let {
            it != INTERNE
        } ?: false
    }

    fun onDeliveryPartnerClicked(context: Context) {
        if (context is AppCompatActivity) {
            shippingExtraCostViewModel?.let {
                context.supportFragmentManager.let { manager ->
                    DeliveryPartnerDescriptionDialogFragment.newInstance(
                        pickedPartner = pickedPartner,
                        deliveryRule = shippingExtraCostViewModel.getLabel(context.resources)
                    )
                        .show(
                            manager,
                            DeliveryPartnerDescriptionDialogFragment.TAG_DELIVERY_PARTNER_DESC_DIALOG
                        )
                }
            }
        }
    }
}

class PaymentDeliveryFeesLineViewModel(
    val type: Fee.Type?,
    price: Double?,
    offered: Boolean = false
) : AutobindedViewModel {
    override val layout: Int = R.layout.payment_delivery_fees_line
    override val variable: Int = BR.model

    val label = when (type) {
        PREPARATION -> R.string.payment_fees_preparation
        DELIVERY -> R.string.payment_fees_shipping
        VOLUME -> R.string.payment_fees_liquid
        LOCATION -> R.string.payment_fees_floor
        else -> R.string.payment_fees_shipping_mkp
    }

    val isFree = offered || (price ?: 0.0) == 0.0
    val freeRes = if (offered || type == PREPARATION) R.string.given_fee else R.string.free_fee

    val priceFormatted = PriceFormatter.format(price = price ?: 0.0)
}
