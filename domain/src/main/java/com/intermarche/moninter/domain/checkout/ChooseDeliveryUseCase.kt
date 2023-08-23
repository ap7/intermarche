package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.toSortedList
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.isNullOrEmpty

class ChooseDeliveryUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    private val localPreferences: LocalPreferences,
    private val localStoreRepository: UserLocalStoreRepository,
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

    fun resetSlot() {
        data.chosenAccessMode = null
        data.chosenSlotId = null
        data.chosenDeliveryProviderId = null
        data.needBag = null
        checkoutInfosRepository.updateData(data)
    }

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
    // END Choose ITM Delivery

    // Choose MKP packages
    val mkpSellers get() = data.deliveries.mkpDeliveries?.map { it.cart.seller }?.toSet()
        ?: emptySet()

    fun getSellerPackages(sellerId: String?): List<SynchronizedItems.Delivery.Package> {
        return data.getSellerPackages(sellerId) ?: emptyList()
    }

    fun getDeliveryServiceProviderMetadatas(): DeliveryMethod.ServiceProviderMetaData? {
        return getDeliveryServiceMetadatasById(data.chosenDeliveryProviderId)
    }

    fun selectPackageShippingType(
        sellerId: String,
        packagesWithShippingChosen: List<SynchronizedItems.Delivery.Package>,
    ) {
        val mkpDelivery = data.deliveries.mkpDeliveries?.find { it.cart.seller.id == sellerId }
        val pickedPackages = data.pickedPackages.toMutableMap()
        if (mkpDelivery != null) {
            pickedPackages.put(
                mkpDelivery.cart.seller,
                packagesWithShippingChosen,
            )
            checkoutInfosRepository.updateData(data.copy(pickedPackages = pickedPackages))
        }
    }

    fun clearCartSellerPickedPackage(cartSeller: SynchronizedItems.CartSeller) {
        val pickedPackages = data.pickedPackages.toMutableMap()
        pickedPackages.remove(cartSeller)
        checkoutInfosRepository.updateData(data.copy(pickedPackages = pickedPackages))
    }

    fun dropCartSellerPickedPackages() {
        checkoutInfosRepository.updateData(data.copy(pickedPackages = emptyMap()))
    }

    fun getCartSellerPickedPackages(cartSeller: SynchronizedItems.CartSeller): List<SynchronizedItems.Delivery.Package> {
        return data.pickedPackages.filter { it.key.id == cartSeller.id }.flatMap { it.value }
            ?: emptyList()
    }

    fun getPickedPackages() = data.pickedPackages

    fun isRecapForOneCart(): Boolean {
        val itmMethod = getSelectedMethod()
        val mkpPackages = getPickedPackages()
        return itmMethod == null && mkpPackages.size == 1 || itmMethod != null && mkpPackages.isEmpty()
    }

    fun zipWithCartItems(
        sellerId: String,
        packageItems: List<SynchronizedItems.Delivery.Package.PackageItem>,
    ): List<Pair<SynchronizedItems.Delivery.Package.PackageItem, ShoppingCart.Item>> {
        val cartItems = data.deliveries.mkpDeliveries?.find { it.cart.seller.id == sellerId }
            ?.cart?.items ?: emptyList()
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

    fun getDeliveryServiceMetadatasById(providerId: String?): DeliveryMethod.ServiceProviderMetaData? {
        return data.deliveries.itmDeliveryMethods?.deliveryMethods?.get(Store.AccessMode.SHIPPING)
            ?.serviceProvidersMetaData?.find { it.idServiceProvider == providerId }
    }

    val hasItmDeliveries get() = data.deliveries.itmDeliveryMethods != null

    val hasMkpDeliveries
        get() = !data.deliveries.mkpDeliveries.isNullOrEmpty()

    fun refreshDeliveries(newDeliveries: Deliveries) {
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

    fun getStoreAddress(): String {
        return localStoreRepository.getLocalStore()?.let { (it.address.toString()) } ?: ""
    }

    fun getStoreOpeningDays(): List<Store.OpeningDay>? {
        return localStoreRepository.getLocalStore()?.openingDays
    }
}
