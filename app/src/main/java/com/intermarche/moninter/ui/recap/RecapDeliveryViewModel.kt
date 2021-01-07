package com.intermarche.moninter.ui.recap

import androidx.databinding.ObservableArrayList
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.packages.SellerRecapDeliveryItemViewHolder
import com.intermarche.moninter.ui.checkout.packages.ShippingPackageItemViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class RecapDeliveryViewModel(val checkoutViewModel: CheckoutViewModel) : RecapBaseViewModel(checkoutViewModel) {

    val deliveryRecap = ObservableArrayList<AutobindedViewModel>()

    init {
        initPackages()
    }

    private fun initPackages() {
        deliveryRecap.add(RecapDeliveryItemItm(checkoutViewModel.form.pickedSlot?.timeSlot,
                                               checkoutViewModel.form.pickedDeliveryMethod?.accessMode,
                                               checkoutViewModel.deliveryServiceProviderPicked?.second,
                                               checkoutViewModel.getShippingExtraCostViewModel()))

        checkoutViewModel.form.pickedPackages.forEach {
            deliveryRecap.add(SellerRecapDeliveryItemViewHolder(it.key.name ?: ""))
            it.value.forEachIndexed { index, packages ->
                deliveryRecap.add(ShippingPackageItemViewModel(packId = index + 1, timeToShip = packages.leadTimeToShip, shippingType = packages.pickedShippingType!!))
            }
        }
    }

    override fun saveRecap() {}

}

class RecapDeliveryViewModelFactory(private val checkoutViewModel: CheckoutViewModel) {
    fun supply(): RecapDeliveryViewModel {
        return RecapDeliveryViewModel(checkoutViewModel)
    }
}