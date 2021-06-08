package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.toSortedList
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Completable

class ChooseDeliveryUseCase(
        private val checkoutInfosRepository: CheckoutInfosRepository,
        private val shoppingCart: ShoppingCart,
        private val storeRepository: StoreRepository,
        private val storesManager: UserStoresManager,
        private val localPreferences: LocalPreferences
) {

    private val data get() = checkoutInfosRepository.checkoutData

    val sortedDeliveryMethods
        get() = data.deliveries.itmDeliveryMethods?.toSortedList() ?: emptyList()

    fun getSelectedMethod(): DeliveryMethod? = data.getMethod()

    fun getSelectedSlot(): DeliveryMethod.TimeSlot? = data.getSlot()

    fun getChosenAccessMode() = data.chosenAccessMode

    // Choose ITM Delivery
    fun getSlot(id: Int?, am: Store.AccessMode?) = data.getSlot(id, am)

    fun getMethod(am: Store.AccessMode?) = data.getMethod(am)

    fun updateSlot(accessMode: Store.AccessMode, slotId: Int) {
        data.chosenAccessMode = accessMode
        data.chosenSlotId = slotId

        data.getSlot(slotId, accessMode)?.let { slot ->
            if (slot.serviceProviders.size == 1) {
                data.chosenDeliveryProviderId = slot.serviceProviders.first().id
            }
        }
        checkoutInfosRepository.updateData(data)
    }

    fun setDeliveryServiceProvider(providerId: String) {
        data.chosenDeliveryProviderId = providerId
        checkoutInfosRepository.updateData(data)
    }

    fun updateNeedBag(needBag: Boolean) {
        data.needBag = needBag
        checkoutInfosRepository.updateData(data)
    }
    // END Choose ITM Delivery

    // Choose MKP packages
    val mkpSellers get() = data.deliveries.mkpDeliveryMethods?.keys ?: emptySet()

    fun getSellerPackages(sellerId: String?): List<SynchronizedItems.Delivery.Package> {
        return data.getSellerPackages(sellerId) ?: emptyList()
    }

    fun getDeliveryServiceProviderMetadatas(): DeliveryMethod.ServiceProviderMetaData? {
        return getDeliveryServiceMetadatasById(data.chosenDeliveryProviderId)
    }

    fun selectPackageShippingType(sellerId: String, packagesWithShippingChosen: List<SynchronizedItems.Delivery.Package>) {
        val seller = data.deliveries.mkpDeliveryMethods?.keys?.find { it.id == sellerId }
        if (seller != null) {
            data.pickedPackages.put(seller,
                                    packagesWithShippingChosen)
            checkoutInfosRepository.updateData(data)
        }
    }

    fun clearCartSellerPickedPackage(cartSeller: SynchronizedItems.CartSeller) {
        data.pickedPackages.remove(cartSeller)
        checkoutInfosRepository.updateData(data)
    }

    fun dropCartSellerPickedPackages() {
        data.pickedPackages.clear()
        checkoutInfosRepository.updateData(data)
    }

    fun getCartSellerPickedPackages(cartSeller: SynchronizedItems.CartSeller): List<SynchronizedItems.Delivery.Package> {
        return data.pickedPackages.filter { it.key.id == cartSeller.id }.flatMap { it.value } ?: emptyList()
    }

    fun getPickedPackages() = data.pickedPackages

    fun zipWithCartItems(sellerId: String, packageItems: List<SynchronizedItems.Delivery.Package.PackageItem>): List<Pair<SynchronizedItems.Delivery.Package.PackageItem, ShoppingCart.Item>> {
        val cartItems = shoppingCart.getItems(sellerId = sellerId)
        return packageItems.mapNotNull { packageItem ->
            cartItems.firstOrNull { it.product.itemId == packageItem.id }
                    ?.let {
                        Pair(packageItem, it)
                    }
        }
    }
    // END Choose MKP packages

    fun getDeliveryServiceProviders(): List<DeliveryMethod.ServiceProvider> {
        return getSelectedSlot()?.serviceProviders ?: emptyList()
    }

    fun getSelectedDeliveryServiceProvider(): DeliveryMethod.ServiceProvider? {
        return data.chosenDeliveryProviderId?.let { id ->
            getDeliveryServiceProviders().firstOrNull { it.id == id }
        }
    }

    fun getDeliveryServiceMetadatasById(providerId: String?): DeliveryMethod.ServiceProviderMetaData? {
        return data.deliveries.itmDeliveryMethods?.deliveryMethods?.get(Store.AccessMode.SHIPPING)
                ?.serviceProvidersMetaData?.find { it.idServiceProvider == providerId }
    }

    val hasItmDeliveries get() = data.deliveries.itmDeliveryMethods != null

    val hasMkpDeliveries
        get() = !data.deliveries.mkpDeliveryMethods.isNullOrEmpty()
                && shoppingCart.countUniqueMkp > 0

    fun refreshItmDeliveries(): Completable {
        return storesManager.getStoreOrError()
                .flatMap { storeRepository.storeTimeSlots(it.id) }
                .map { refreshDeliveries(data.deliveries.copy(itmDeliveryMethods = it)) }
                .toCompletable()
    }

    fun refreshDeliveries(newDeliveries: GetDeliveriesUseCase.Deliveries) {
        data.deliveries = newDeliveries
        checkoutInfosRepository.updateData(data)
    }

    fun isDeliveryMessageAccepted(): Boolean {
        return localPreferences.isDeliveryMessageAccepted()
    }

    fun setDeliveryMessageAccepted() {
        localPreferences.setDeliveryMessageAccepted()
    }

    fun clearData() {
        checkoutInfosRepository.reset()
    }
}
