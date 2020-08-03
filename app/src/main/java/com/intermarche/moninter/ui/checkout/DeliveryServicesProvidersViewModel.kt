package com.intermarche.moninter.ui.checkout

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

class DeliveryServicesProvidersViewModel : ViewModel() {
    val items: ObservableArrayList<AutobindedViewModel> = ObservableArrayList()

    val onDeliveryServiceProviderPicked: MutableLiveData<String> = MutableLiveData()

    fun setItems(deliveryServiceProviderMetaDataList: List<ServiceProviderMetaData>, serviceProviderList: List<ServiceProvider>, volumeFee: Amount?, locationFee: Amount?) {
        items.add(DeliveryServiceProviderHeaderViewModel())
        items.addAll(deliveryServiceProviderMetaDataList.filter { serviceProviderMetaData -> serviceProviderMetaData.idServiceProvider in serviceProviderList.map { it.id } }
                             .map { serviceProviderMetaData ->
                                 val serviceProvider = serviceProviderList.first { it.id == serviceProviderMetaData.idServiceProvider }
                                 DeliveryServicesProviderItemViewModel(providerMetaData = serviceProviderMetaData,
                                                                       totalFees = serviceProvider.deliveryCost.totalCost,
                                                                       onDeliveryServiceProviderPicked = {
                                                                           onDeliveryServiceProviderPicked.value = it
                                                                       }
                                                                       , volumeFee = volumeFee
                                                                       , locationFee = locationFee
                                 )
                             })

        volumeFee?.let {
            if (!volumeFee.isFree) {
                items.add(DeliverServiceProviderFooterViewModel(volumeFee = volumeFee.value, locationFee = locationFee?.value))
            }
        } ?: locationFee?.let {
            if (!locationFee.isFree) {
                items.add(DeliverServiceProviderFooterViewModel(volumeFee = null, locationFee = locationFee.value))
            }
        }

    }
}

class DeliveryServicesProviderItemViewModel(val providerMetaData: ServiceProviderMetaData, val totalFees: Double?, override val layout: Int = R.layout.delivery_service_provider_item_layout, override val variable: Int = BR.model, val onDeliveryServiceProviderPicked: (String) -> Unit, val volumeFee: Amount?, val locationFee: Amount?) : AutobindedViewModel {
    fun onDeliveryServiceProviderPicked() {
        onDeliveryServiceProviderPicked.invoke(providerMetaData.idServiceProvider)
    }

    fun getSpecialMentionText(context: Context): String {
        return if (volumeFee != null && !volumeFee.isFree) {
            if (locationFee != null && !locationFee.isFree) context.getString(R.string.delivery_services_provider_fees_remak_all_fees, PriceFormatter.format(Locale.FRANCE, currency, locationFee.value), PriceFormatter.format(Locale.FRANCE, currency, volumeFee.value)) else context.getString(R.string.delivery_services_provider_fees_remak_volume_fees_only, PriceFormatter.format(Locale.FRANCE, currency, volumeFee.value))
        } else {
            if (locationFee != null) context.getString(R.string.delivery_services_provider_fees_remak_location_fees_only, PriceFormatter.format(Locale.FRANCE, currency, locationFee.value)) else ""
        }
    }

    val hasSpecialMention = (volumeFee != null && !volumeFee.isFree) || (locationFee != null && !locationFee.isFree)
    val hasDescription = providerMetaData.description?.isNotEmpty() ?: false
}

class DeliveryServiceProviderHeaderViewModel(override val layout: Int = R.layout.delivery_service_provider_header_view, override val variable: Int = BR.model) : AutobindedViewModel

class DeliverServiceProviderFooterViewModel(override val layout: Int = R.layout.delivery_service_provider_fees_info_layout, override val variable: Int = BR.model, val volumeFee: Double?, val locationFee: Double?) : AutobindedViewModel {
    fun getText(context: Context): String {
        return context.getFeeInfoDeliveryServices(volumeFee,locationFee)
    }

}

fun Context.getFeeInfoDeliveryServices(volumeFee: Double?, locationFee: Double?): String {
    return if (volumeFee != null && volumeFee != 0.0) {
        if (locationFee != null && locationFee != 0.0) getString(R.string.delivery_services_provider_fees_description_all_fees, PriceFormatter.format(Locale.FRANCE, currency, locationFee), PriceFormatter.format(Locale.FRANCE, currency, volumeFee)) else getString(R.string.delivery_services_provider_fees_description_volume_fees_only, PriceFormatter.format(Locale.FRANCE, currency, volumeFee))
    } else {
        if (locationFee != null && locationFee != 0.0) getString(R.string.delivery_services_provider_fees_description_location_fees_only, PriceFormatter.format(Locale.FRANCE, currency, locationFee)) else ""
    }
}
