package com.intermarche.moninter.ui.checkout.shipping

import android.content.res.Resources
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale

class ShippingExtraCostViewModel(private val deliveryMethod: DeliveryMethod) {

    fun isServiceProviderAvailable(): Boolean {
        return !deliveryMethod.serviceProvidersMetaData.isNullOrEmpty()
    }

    fun getLabel(resources: Resources): String {
        var res = resources.getString(R.string.delivery_services_provider_fees_description_base)

        if (deliveryMethod.hasLocationExtraCost) {
            res += resources.getString(
                R.string.delivery_services_provider_fees_location,
                PriceFormatter.format(
                    countryLocale,
                    currency,
                    deliveryMethod.locationExtraCostAmount,
                ),
                deliveryMethod.floorType.toString(),
            )
        }

        if (deliveryMethod.hasVolumeExtraCost) {
            res += resources.getString(
                R.string.delivery_services_provider_fees_volume,
                PriceFormatter.format(
                    countryLocale,
                    currency,
                    deliveryMethod.volumeExtraCostAmount,
                ),
                deliveryMethod.volumeExtraCost.toString(),
            )
        }

        res += resources.getString(R.string.delivery_services_provider_fees_partner)
        return res
    }
}
