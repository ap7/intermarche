package com.intermarche.moninter.domain.account

import io.reactivex.Completable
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
     * Insert or update a user address
     */
    fun upsertAddress(userAddress: UserAddress): Completable

    /**
     * delete a user address
     */
    fun deleteShippingAddress(accountId: String, addressId: Int): Completable

    /**
     * Maybe get the user's favorite address, if available for the current store.
     */
    fun getFirstShippingAddressForUserStore(): Maybe<UserAddress>

    /**
     * Check if the provided address is available for current store.
     */
    fun isAvailableForCurrentStore(cityName: String, zipcode: String): Single<Boolean>

    /**
     * Get user addresses compatible with current store
     */
    fun getShippableAddressesForCurrentStore(): Single<List<CandidateUserAddress>>

    /**
     * Check if zipcode is valid and get city names for the given code
     */
    fun getCityNamesForZipcode(zipcode: String): Single<List<String>>

    /**
     * Get the billing address
     */
    fun getBillingAddress(): BillingAddress?
}
