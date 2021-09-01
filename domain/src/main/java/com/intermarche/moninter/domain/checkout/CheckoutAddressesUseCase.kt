package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class CheckoutAddressesUseCase(
        private val checkoutInfosRepository: CheckoutInfosRepository,
        private val userAddressesRepository: UserAddressesRepository,
        private val userLocalStoreRepository: UserLocalStoreRepository
) {

    private val data get() = checkoutInfosRepository.checkoutData

    // Local var to minimize loading duration.
    var pickedShippingAddress: UserAddress? = null
    val isItmOnly = data.isItmOnly

    fun isShippingMode(): Boolean {
        //panier itm en mode livraison ou au moins un des packages mkp en mode livraison.
        return data.chosenAccessMode == Store.AccessMode.SHIPPING
                || isMkpShippingMode()
    }

    private fun isMkpShippingMode() = data.pickedPackages.values.any { packages ->
        packages.any {
            it.pickedShippingType?.let { shippingType -> shippingType.type != ShippingTypeEnum.RETPDV } ?: false
        }
    }

    fun isDriveMode(): Boolean {
        return data.chosenAccessMode != null && data.chosenAccessMode != Store.AccessMode.SHIPPING
                || data.pickedPackages.values.any { packages ->
            packages.any { it.pickedShippingType?.type == ShippingTypeEnum.RETPDV }
        }
    }

    fun isEditAddressRestrictedToStore(): Boolean {
        return  data.chosenAccessMode == Store.AccessMode.SHIPPING
    }

    fun getStore(): Store? {
        return userLocalStoreRepository.getLocalStore()
    }

    fun getCandidatesShippingAddresses(): Single<Pair<List<CandidateUserAddress>, BillingAddress?>> {
        return userAddressesRepository.getShippableAddressesForCurrentStore()
                .flatMap { addresses ->
                    if (addresses.isNotEmpty()) {
                        Single.just(addresses to null)
                    } else {
                        val billingAddress = userAddressesRepository.getBillingAddress()
                                ?: return@flatMap Single.just(addresses to null)
                        userAddressesRepository.isAvailableForCurrentStore(
                                billingAddress.city, billingAddress.zipCode)
                        .map { available ->
                            addresses to if (available) billingAddress else null
                        }
                    }
                }
    }

    fun loadShippingAddress(): Single<UserAddress> {
        return if (pickedShippingAddress != null) {
            Single.just(pickedShippingAddress)
        } else {
            userAddressesRepository.getShippableAddressesForCurrentStore()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .map {
                        if (it.isEmpty()) {
                            throw EmptyAddressesException()
                        } else {
                            pickedShippingAddress = it[0].userAddress
                            pickedShippingAddress!!
                        }
                    }
        }
    }

    fun getBillingAddress(): BillingAddress? {
        return userAddressesRepository.getBillingAddress()
    }

    /**
     * Return the triple billingAddress, shippingAddress, pickupAddress.
     * shippingAddress or pickupAddress can be null if they should not be displayed.
     */
    fun getCheckoutAddresses(): Single<Triple<BillingAddress, UserAddress?, Store?>> {
        val billingAddress = getBillingAddress() ?: return Single.error(EmptyAddressesException())

        val storeAddress = if (isDriveMode()) getStore() else null

        return if (isShippingMode()) {
            loadShippingAddress().map { Triple(billingAddress, it, storeAddress) }
        } else {
            Single.just(Triple(billingAddress, null as UserAddress?, storeAddress))
        }
    }

    class EmptyAddressesException : Exception()
}
