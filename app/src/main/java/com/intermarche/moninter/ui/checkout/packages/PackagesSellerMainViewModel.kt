package com.intermarche.moninter.ui.checkout.packages

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProviderMetaData
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.recap.RecapDeliveryItemItm
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartFooterViewModel

class PackagesSellerMainViewModel(private val cartSellers: Set<CartSeller>, private val checkoutViewModel: CheckoutViewModel) : ViewModel() {
    private var currentIndex: Int = 0

    private val priceLiveData = MutableLiveData<Double>(checkoutViewModel.cartAmount)
    val isRecapExpanded :ObservableBoolean = ObservableBoolean(true)
    val isRecapVisible : ObservableBoolean = ObservableBoolean(false)
    val nextEnabled: MutableLiveData<Boolean> = MutableLiveData(false)
    val recapItems : ObservableArrayList<AutobindedViewModel> = ObservableArrayList()
    val nextRedirection: MutableLiveData<NextPackagesSellerRedirection> = MutableLiveData(if (!cartSellers.isEmpty()) NextSellerRedirection(cartSellers.first(), isFirst = true) else Finish)
    var pickedPackages: List<Package> = emptyList()
        set(value) {
            field = value
            updateCartPrice()
        }

    private fun updateRecapItems(){
        recapItems.clear()
        checkoutViewModel.form.pickedSlot?.let {
            recapItems.add(RecapDeliveryItemItm(it.timeSlot,
                                                checkoutViewModel.form.pickedDeliveryMethod?.accessMode,
                                                checkoutViewModel.deliveryServiceProviderPicked?.second,
                                                checkoutViewModel.getShippingExtraCostViewModel()))
        }

        cartSellers.forEach {
            val sellerPickedPackages = checkoutViewModel.getCartSellerPickedPackages(it)
            if (sellerPickedPackages.isNotEmpty()){
                recapItems.add(SellerRecapDeliveryItemViewHolder(it.name?:""))
                sellerPickedPackages.filter {item-> item.pickedShippingType!=null }.forEachIndexed { index, packages ->
                    recapItems.add(ShippingPackageItemViewModel(packId = index+1, timeToShip = packages.leadTimeToShip, shippingType = packages.pickedShippingType!!))
                }

            }
        }
        isRecapVisible.set(recapItems.isNotEmpty())

    }

    init {
        updateRecapItems()
    }
    fun toggleRecapVisibility(){
        isRecapExpanded.set(!isRecapExpanded.get())
    }
    private fun updateCartPrice() {
        priceLiveData.value = checkoutViewModel.totalPayable + pickedPackages.sumByDouble {
            it.pickedShippingType?.price ?: 0.0
        }
    }

    val cartFooterViewModel = CartFooterViewModel(price = priceLiveData,
                                                  count = MutableLiveData<Int>(checkoutViewModel.productCount),
                                                  isLoading = MutableLiveData(false),
                                                  isValid = nextEnabled,
                                                  savings = MutableLiveData(checkoutViewModel.totalDiscountCartBenefit),
                                                  clickAction = {
                                                      onNextClicked()
                                                  })

    fun getCurrentCartIndex() = currentIndex + if (checkoutViewModel.isItmCartPresent()) 2 else 1

    private fun onNextClicked() {
        checkoutViewModel.setCartSellerPickedPackage(cartSellers.elementAt(currentIndex), pickedPackages)
        pickedPackages = emptyList()
        currentIndex++
        updateRecapItems()
        nextRedirection.value = if (currentIndex < cartSellers.size) {
            NextSellerRedirection(seller = cartSellers.elementAt(currentIndex), isFirst = false)
        } else {
            currentIndex--
            ContinueCheckout
        }

    }

    fun onBack() {
          currentIndex--
        if (currentIndex < 0) {
            checkoutViewModel.dropCartSellerPickedPackages()
            nextRedirection.value = Finish
        } else {
            val sellerPackage = checkoutViewModel.getCartSellerPickedPackages(cartSellers.elementAt(currentIndex))
            checkoutViewModel.clearCartSellerPickedPackage(cartSellers.elementAt(currentIndex))
            updateRecapItems()
            pickedPackages = sellerPackage

        }

    }
}

class PackagesSellerMainViewModelFactory(private val cartSellers: Set<CartSeller>, private val viewModel: CheckoutViewModel) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return PackagesSellerMainViewModel(cartSellers, viewModel) as T
    }

}
