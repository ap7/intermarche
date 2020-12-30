package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.view.View
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.store.delivery.Amount
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.PriceFormatter
import java.util.Locale

class DeliveryServicesProvidersViewModel(
        private val checkoutViewModel: CheckoutViewModel
        ) : ViewModel() {
    private val selectedDeliveryProviderId: MutableLiveData<String> = MutableLiveData()
    val items = MediatorLiveData<List<AutobindedViewModel>>()
    init {
        items.addSource(selectedDeliveryProviderId) { items.postValue(buildItems()) }
        items.postValue(buildItems())
    }

    val chosenPartnerLabel: String?
        get() = checkoutViewModel.getDeliveryServicesProvidersMetaDatas()
            .firstOrNull { it.idServiceProvider == selectedDeliveryProviderId.value }?.label

    val isCartFooterVisible = FeatureFlippingConfig.isMarketplacev2Enabled()
    val isCartHeaderVisible = FeatureFlippingConfig.isMarketplacev2Enabled()

    var cartHeaderViewModel: CartHeaderViewModel = CartHeaderViewModel(
            sellerId = ITM_SELLER_ID,
            sellerName = ITM_SELLER_NAME,
            cartsCount = checkoutViewModel.shoppingCart.getSellerCount(),
            cartNumber = 1,
            productCount = checkoutViewModel.shoppingCart.countUniqueItm,
            price = checkoutViewModel.shoppingCart.totalPriceItm,
            clearCart = null)

    val isLoading = MutableLiveData<Boolean>(false)

    var cartFooterViewModel: CartFooterViewModel = CartFooterViewModel(
            price = checkoutViewModel.totalPayableObservable,
            count = MutableLiveData<Int>(checkoutViewModel.productCount),
            savings = MutableLiveData<Double>(checkoutViewModel.totalDiscountCartBenefit),
            nextTextId = R.string.next,
            isValid = Transformations.map(selectedDeliveryProviderId) { it != null },
            isLoading = isLoading,
            clickAction = ::goToNextActivity)

    private fun buildItems(): List<AutobindedViewModel> {
        val serviceProviderList = checkoutViewModel.getDeliveryServiceProvidersOfSlotPicked()

        val list = ArrayList<AutobindedViewModel>()
        list.add(DeliveryServiceProviderHeaderViewModel())

        list.addAll(
            checkoutViewModel.getDeliveryServicesProvidersMetaDatas()
            .filter { serviceProviderMetaData ->
                serviceProviderMetaData.idServiceProvider in serviceProviderList.map { it.id }
            }.map { serviceProviderMetaData ->
                val serviceProvider = serviceProviderList.first {
                it.id == serviceProviderMetaData.idServiceProvider
            }

            DeliveryServicesProviderItemViewModel(
                    providerMetaData = serviceProviderMetaData,
                    totalFees = serviceProvider.deliveryCost.totalCost,
                    onDeliveryServiceProviderPicked = ::onClickItem,
                    locationFee = checkoutViewModel.getLocationFeeAmount(),
                    volumeFee = checkoutViewModel.getVolumeFeeAmount(),
                    isSelected = serviceProvider.id == selectedDeliveryProviderId.value)
        })

        list.add(DeliverServiceProviderFooterViewModel(
                shippingExtraCostViewModel = checkoutViewModel.getShippingExtraCostViewModel()))
        return list
    }

    private fun onClickItem(partnerId: String) {
        selectedDeliveryProviderId.postValue(partnerId)
        checkoutViewModel.setDeliveryServiceProviderPicked(partnerId)

        if (!FeatureFlippingConfig.isMarketplacev2Enabled()) {
            goToNextActivity()
        }
    }


    enum class NextActivityType {
        CHECKOUT_RECAP_ACTIVITY,
        MKP_PACKAGES_SELLER
    }
    val nextActivityToDisplay = MutableLiveData<NextActivityType>()
    private fun goToNextActivity() {
        val next: NextActivityType
        if (FeatureFlippingConfig.isMarketplacev2Enabled()) {
            if (checkoutViewModel.hasMkpDeliveries) {
                next = NextActivityType.MKP_PACKAGES_SELLER
            } else {
                next = NextActivityType.CHECKOUT_RECAP_ACTIVITY
            }
        } else {
            next = NextActivityType.CHECKOUT_RECAP_ACTIVITY
        }
        nextActivityToDisplay.postValue(next)
    }

}

class DeliveryServicesProvidersViewModelFactory(
        private val checkoutViewModel: CheckoutViewModel) {
    fun supply() = DeliveryServicesProvidersViewModel(checkoutViewModel)
}

class DeliveryServicesProviderItemViewModel(
        val providerMetaData: ServiceProviderMetaData,
        val totalFees: Double?,
        override val layout: Int = R.layout.delivery_service_provider_item_layout,
        override val variable: Int = BR.model,
        val onDeliveryServiceProviderPicked: (String) -> Unit,
        val volumeFee: Amount?,
        val locationFee: Amount?,
        val isSelected: Boolean): AutobindedViewModel {

    fun onClick(view: View?) {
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

class DeliverServiceProviderFooterViewModel(override val layout: Int = R.layout.delivery_service_provider_fees_info_layout, override val variable: Int = BR.model,
                                            private val shippingExtraCostViewModel: ShippingExtraCostViewModel?
                                            ) : AutobindedViewModel {
    fun getText(context: Context): String {
        return shippingExtraCostViewModel?.getLabel(context.resources) ?: ""
    }
}
