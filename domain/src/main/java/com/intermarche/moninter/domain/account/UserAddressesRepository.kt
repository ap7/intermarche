package com.intermarche.moninter.domain.account

import io.reactivex.Maybe
import io.reactivex.Single

/**
 * Repository that holds user addresses (billing, delivery/shipping, ...)
 */
interface UserAddressesRepository {
    /**
     * Get all user configured addresses.
     */
    fun getUserAddresses(): Single<UserAddresses>

    /**
     * Maybe get the user's favorite address, if available for the current store.
     */
    fun getFirstShippingAddressForUserStore(): Maybe<UserAddress>

    /**
     * Check if the provided address is available for current store.
     */
    fun isAvailableForCurrentStore(userAddress: UserAddress): Single<Boolean>

}