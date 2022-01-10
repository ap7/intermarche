package com.intermarche.moninter.ui.checkout.packages

import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Delivery.Package
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.TotalCommandUseCase
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.CartHeaderViewModel
import com.intermarche.moninter.utils.DividerViewHolder
import com.intermarche.moninter.utils.isNullOrEmpty

class SellerPackagesViewModel(
    private val seller: SynchronizedItems.CartSeller,
    mainViewModel: PackagesSellerMainViewModel,
    totalCommandUseCase: TotalCommandUseCase,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase
) : ViewModel(), LifecycleObserver {
    private val packages = chooseDeliveryUseCase.getSellerPackages(seller.id)

    val onAllPackedPicked: MutableLiveData<Boolean> = MutableLiveData(false)

    private val packageChosenMap: MutableMap<Int, Package> = mutableMapOf()
    val autoBindedViewModels = ObservableArrayList<AutobindedViewModel>()
    private val allItemsPackagesCount = packages.count()

    var isMessageExpanded = ObservableBoolean(false)
    var isMessageVisible = ObservableBoolean(!chooseDeliveryUseCase.isDeliveryMessageAccepted())

    init {
        autoBindedViewModels.add(
            CartHeaderViewModel(
                sellerId = seller.id,
                sellerName = seller.name ?: "",
                cartNumber = mainViewModel.getCurrentCartIndex(),
                cartsCount = totalCommandUseCase.sellerCount,
                price = seller.amount ?: 0.0,
                productCount = totalCommandUseCase.getProductCount(seller.id),
                clearCart = null
            )
        )

        packages.filter { !it.allowedShippingTypes.isNullOrEmpty() }.forEachIndexed { index, pack ->
            autoBindedViewModels.add(SellerPackageHeader(index + 1))

            chooseDeliveryUseCase.zipWithCartItems(seller.id, pack.items)
                .forEach { (packageItem, cartItem) ->
                    autoBindedViewModels.add(
                        SellerPackageProductItem(
                            label = cartItem.product.decorateLabel,
                            image = cartItem.product.imageUrl,
                            quantity = packageItem.quantity
                        )
                    )

                    autoBindedViewModels.add(DividerViewHolder(colorBackground = R.color.grey200))
                }

            pack.allowedShippingTypes?.forEach {
                autoBindedViewModels.add(
                    ShippingPackageChoosePackageItemViewModel(
                        packId = index,
                        timeToShip = pack.leadTimeToShip,
                        shippingType = it,
                        onPackageChosen = { packId, shippingType ->
                            autoBindedViewModels
                                .filterIsInstance(ShippingPackageChoosePackageItemViewModel::class.java)
                                .filter { item ->
                                    item.packId == packId && shippingType.type != item.shippingType.type
                                }
                                .forEach { viewModel ->
                                    viewModel.checked.set(false)
                                }
                            packages[index].let { packageItem ->
                                packageChosenMap[packId] =
                                    packageItem.copy(pickedShippingType = shippingType)
                                packageChosenMap.values.toList().let { chosenPacks ->
                                    chooseDeliveryUseCase.selectPackageShippingType(
                                        seller.id,
                                        chosenPacks
                                    )
                                    onAllPackedPicked.postValue(chosenPacks.size == allItemsPackagesCount)
                                }
                            }

                            mainViewModel.updateRecapItems()
                        }, days = resources.getString(R.string.days)
                        )
                    )
                    autoBindedViewModels.add(DividerViewHolder(colorBackground = R.color.white))
                }
            }
        }

        fun onExpanded() {
            isMessageExpanded.set(true)
        }

        fun onClose() {
            isMessageVisible.set(false)
        }

        fun onAccept() {
            isMessageVisible.set(false)
            chooseDeliveryUseCase.setDeliveryMessageAccepted()
        }

        @OnLifecycleEvent(ON_RESUME)
        fun updatePickedPackages() {
            autoBindedViewModels.filterIsInstance(ShippingPackageChoosePackageItemViewModel::class.java)
                .filter { it.checked.get() }
                .forEach {
                    packageChosenMap[it.packId] =
                        packages[it.packId].copy(pickedShippingType = it.shippingType)
                    packageChosenMap.values.toList().let { chosenPacks ->
                        chooseDeliveryUseCase.selectPackageShippingType(seller.id, chosenPacks)
                        onAllPackedPicked.postValue(chosenPacks.size == allItemsPackagesCount)
                    }
                }
        }
    }
    