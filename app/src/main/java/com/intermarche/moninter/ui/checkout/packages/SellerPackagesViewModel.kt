package com.intermarche.moninter.ui.checkout.packages

import androidx.databinding.ObservableArrayList
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.R
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.DividerViewHolder
import com.intermarche.moninter.utils.SingleLiveEvent
import com.intermarche.moninter.utils.isNullOrEmpty
import java.util.*

class SellerPackagesViewModelFactory(private val seller: SynchronizedItems.CartSeller, private val packages: List<Package>, private val cartItems: Collection<ShoppingCart.Item>, val cartNumber: Int, val sellerTotal: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return SellerPackagesViewModel(seller, packages, cartItems, cartNumber, sellerTotal) as T
    }

}

class SellerPackagesViewModel(seller: SynchronizedItems.CartSeller, private val packages: List<Package>, private val cartItems: Collection<ShoppingCart.Item>, private val cartNumber: Int, private val sellerTotal: Int) : ViewModel(),LifecycleObserver {
    val packsPicked: SingleLiveEvent<List<Package>> = SingleLiveEvent()
    val onAllPackedPicked: MutableLiveData<Boolean> = MutableLiveData(false)

    private val packageChosenMap: MutableMap<Int, Package> = mutableMapOf()
    val autoBindedViewModels = ObservableArrayList<AutobindedViewModel>()
    private val allItemsPackagesCount = packages.count()

    init {
        autoBindedViewModels.add(CartHeaderViewModel(sellerId = seller.id, sellerName = seller.name
                ?: "", cartNumber = cartNumber, cartsCount = sellerTotal, price = seller.amount
                ?: 0.0, productCount = cartItems.size,clearCart = null))
        packages.filter { !it.allowedShippingTypes.isNullOrEmpty() }.forEachIndexed { index, pack ->
            autoBindedViewModels.add(SellerPackageHeader(index + 1))
            pack.items.forEach { packageProductItem ->
                cartItems.firstOrNull { item: ShoppingCart.Item -> item.product.itemId == packageProductItem.id }?.let { item ->
                    autoBindedViewModels.add(SellerPackageProductItem(
                            label = item.product.decorateLabel,
                            image = item.product.imageUrl,
                            quantity = packageProductItem.quantity
                                    ?: item.getQuantityLabel(Locale.getDefault())))
                    autoBindedViewModels.add(DividerViewHolder(colorBackground = R.color.grey_border))

                }
            }

            pack.allowedShippingTypes?.forEach {
                autoBindedViewModels.add(ShippingPackageChoosePackageItemViewModel(packId = index,
                                                                                   timeToShip = pack.leadTimeToShip,
                                                                                   shippingType = it,
                                                                                   onPackageChosen = { packId, shippingType ->
                             autoBindedViewModels.filterIsInstance(ShippingPackageChoosePackageItemViewModel::class.java)
                                    .filter { item -> item.packId == packId && shippingType.type != item.shippingType.type }
                                    .forEach { viewModel ->
                                        viewModel.checked.set(false)
                                    }
                            packages[index].let{ packageItem ->
                                packageChosenMap[packId] = packageItem.copy(pickedShippingType= shippingType)
                                packageChosenMap.values.toList().let { chosenPacks ->
                                    packsPicked.value = chosenPacks
                                    onAllPackedPicked.postValue(chosenPacks.size == allItemsPackagesCount)
                                }
                            }


                        }))
                autoBindedViewModels.add(DividerViewHolder(colorBackground = R.color.white))
            }
        }
    }
    @OnLifecycleEvent(ON_RESUME)
    fun updatePickedPackages(){
        autoBindedViewModels.filterIsInstance(ShippingPackageChoosePackageItemViewModel::class.java)
                .filter { it.checked.get() }
                .forEach {
                    packageChosenMap[it.packId]= packages[it.packId].copy(pickedShippingType= it.shippingType)
                    packageChosenMap.values.toList().let { chosenPacks ->
                        packsPicked.value = chosenPacks
                        onAllPackedPicked.postValue(chosenPacks.size == allItemsPackagesCount)
                    }
                }

    }

}


