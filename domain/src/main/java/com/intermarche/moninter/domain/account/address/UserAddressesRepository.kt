package com.intermarche.moninter.domain.account.address

import com.intermarche.moninter.domain.store.City
import io.reactivex.Single

/**
 * Repository that holds user addresses (billing, delivery/shipping, ...)
 */
interface UserAddressesRepository {
    /**
     * Get all user configured addresses.
     */
    fun getUserAddresses(fromCheckout: Boolean = false): Single<UserAddresses>

    /**
     * Insert or update a user address
     */
    suspend fun upsertAddress(userAddress: UserAddress): Result<Unit>

    suspend fun updateBillingAddress(billingAddress: BillingAddress): Result<Unit>

    /**
     * delete a user address
     */
    suspend fun deleteShippingAddress(accountId: String, addressId: Int): Result<Unit>

    /**
     * Check if the provided address is available for current store.
     */
    fun isAvailableForCurrentStore(cityName: String, zipcode: String): Single<Boolean>

    /**
     * Check if zipcode is valid and get city names for the given code
     */
    fun getCityNamesForZipcode(zipcode: String): Single<List<String>>

    /**
     * Get the billing address
     */
    fun getBillingAddress(): BillingAddress?

    suspend fun getShippedCities(storeId: String, addresses: List<UserAddress>): Result<List<City>>
}
