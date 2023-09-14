package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.store.GetCitiesShippedByStoreRequestJson
import com.intermarche.moninter.data.network.store.ShippedCityJson
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toDomain
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.account.address.UserAddresses
import com.intermarche.moninter.domain.account.address.UserAddressesRepository
import com.intermarche.moninter.domain.store.City
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository that holds user addresses (billing, delivery/shipping, ...)
 */
class NetworkUserAddressesRepository(
    private val accountApi: AccountApi,
    private val storeApi: StoreApi,
    private val geolocationApi: GeolocationApi,
    private val countries: List<Country>,
    private val onlinePreferences: OnlinePreferences,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : UserAddressesRepository {

    override fun getUserAddresses(fromCheckout: Boolean): Single<UserAddresses> =
        onlinePreferences.getAuthProfile()
            ?.let {
                accountApi.getUserAddresses(it.accountId, fromCheckout.takeIf { it })
                    .map { addresses -> addresses.toUserAddresses(countries) }
            }
            ?: Single.error(
                IllegalStateException("An auth profile should be defined to fetch user addresses."),
            )

    override suspend fun upsertAddress(userAddress: UserAddress): Result<Unit> =
        executeSafeApiCall {
            onlinePreferences.getAuthProfile()?.let { authProfile ->
                if (userAddress.id == UserAddress.ID_ADDRESS_IN_CREATION) {
                    accountApi.createUserAddress(authProfile.accountId, userAddress.toAddressJson())
                } else {
                    accountApi.updateUserAddress(
                        authProfile.accountId,
                        userAddress.id,
                        userAddress.toAddressJson(isUpdate = true),
                    )
                }
            } ?: throw IllegalStateException(
                "An auth profile should be defined to fetch user addresses.",
            )
        }

    override suspend fun updateBillingAddress(billingAddress: BillingAddress): Result<Unit> {
        return executeSafeApiCall {
            onlinePreferences.getAuthProfile()?.let { authProfile ->
                if (billingAddress.id == UserAddress.ID_ADDRESS_IN_CREATION) {
                    accountApi.createUserAddress(
                        authProfile.accountId,
                        billingAddress.toAddressJson(),
                    )
                } else {
                    accountApi.updateUserAddress(
                        authProfile.accountId,
                        billingAddress.id,
                        billingAddress.toAddressJson(isUpdate = true),
                    )
                }
            } ?: throw IllegalStateException(
                "An auth profile should be defined to fetch user addresses.",
            )
        }
    }

    override suspend fun deleteShippingAddress(accountId: String, addressId: Int): Result<Unit> {
        return executeNoBodyApiResponse {
            accountApi.deleteUserAddress(accountId, addressId)
        }
    }

    override fun isAvailableForCurrentStore(cityName: String, zipcode: String): Single<Boolean> {
        return onlinePreferences.getAccount()?.storeId
            ?.let { storeId ->
                storeApi.getStoresShippingInCity(cityName, zipcode)
                    .onErrorReturn {
                        if (it is ServiceNotFoundException) emptyList() else throw it
                    }
                    .flatMap {
                        if (it.any { store -> store.storeId == storeId }) {
                            Single.just(true)
                        } else {
                            Single.just(
                                false,
                            )
                        }
                    }
            }
            ?: Single.error<Boolean>(
                IllegalStateException("A Store ID should be set at this point"),
            )
    }

    override fun getCityNamesForZipcode(zipcode: String): Single<List<String>> =
        geolocationApi.getCities(zipcode).map { citiesJson ->
            citiesJson.map { it.name }
        }

    override fun getBillingAddress(): BillingAddress? = onlinePreferences.getAccount()?.address

    override suspend fun getShippedCities(
        storeId: String,
        addresses: List<UserAddress>,
    ): Result<List<City>> =
        withContext(backgroundDispatcher) {
            executeSafeApiCall {
                storeApi.getCitiesShippedByStore(
                    storeId,
                    GetCitiesShippedByStoreRequestJson(
                        addresses.map {
                            ShippedCityJson(it.addressInfo.zipCode, it.addressInfo.cityName)
                        },
                    ),
                )
            }.mapCatching { it.map { it.toDomain() } }
        }
}
