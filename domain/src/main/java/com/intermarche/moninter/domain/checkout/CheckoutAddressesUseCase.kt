package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single

class CheckoutAddressesUseCase(
    private val checkoutInfosRepository: CheckoutInfosRepository,
    val userAddressesRepository: UserAddressesRepository) {

    var pickedShippingAddress: UserAddress? = null

    fun loadShippingAddress(): Single<UserAddress?> {
        return if (pickedShippingAddress != null) {
            Single.just(pickedShippingAddress)
        } else {
            userAddressesRepository.getShippableAddressesForCurrentStore()
                    .subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
                    .flatMap {
                        if (it.isNotEmpty()) {
                            pickedShippingAddress = it[0].userAddress
                            Single.just(pickedShippingAddress)
                        } else {
                            Single.error(EmptyAddressesException())
                        }
                    }
        }
    }

    fun getBillingAddress(): BillingAddress? {
        return userAddressesRepository.getBillingAddress()
    }

    /**
     * Return the tripple billingAddress, shippingAddress, pickupAddress.
     * shippingAddress or pickupAddress can be null if they should not be displayed.
     */
    fun getCheckoutAddresses(): Single<Triple<BillingAddress, UserAddress?, UserAddress?>> {
        // TODO: when is some address shown or not ?
        val billingAddress = getBillingAddress()
        if (billingAddress == null) {
            return Single.error(EmptyAddressesException())
        }

        return loadShippingAddress()
                .map { Triple(billingAddress, it as UserAddress?, null as UserAddress?)}
                // TODO: temporary hack.
                .onErrorReturn { Triple(billingAddress, null, null) }
    }

    class EmptyAddressesException : Exception()
}
