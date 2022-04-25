package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.data.network.store.GetCitiesShippedByStoreRequestJson
import com.intermarche.moninter.data.network.store.ShippedCityJson
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.toDomain
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.account.CandidateUserAddress
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import com.intermarche.moninter.domain.store.City
import io.reactivex.Completable
import io.reactivex.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.rx2.rxSingle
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
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserAddressesRepository {

    override fun getUserAddresses(): Single<UserAddresses> = onlinePreferences.getAuthProfile()
        ?.let {
            accountApi.getUserAddresses(it.accountId).map { it.toUserAddresses(countries) }
        }
        ?: Single.error(IllegalStateException("An auth profile should be defined to fetch user addresses."))

    override fun upsertAddress(userAddress: UserAddress): Completable =
        onlinePreferences.getAuthProfile()?.let { authProfile ->
            if (userAddress.id == UserAddress.ID_ADDRESS_IN_CREATION) {
                accountApi.createUserAddress(authProfile.accountId, userAddress.toJson())
            } else {
                accountApi.updateUserAddress(
                    authProfile.accountId,
                    userAddress.id,
                    userAddress.toJson()
                )
            }
        }
            ?: Completable.error(IllegalStateException("An auth profile should be defined to fetch user addresses."))

    override fun deleteShippingAddress(accountId: String, addressId: Int): Completable =
        accountApi.deleteUserAddress(accountId, addressId)

    override fun isAvailableForCurrentStore(cityName: String, zipcode: String): Single<Boolean> {
        return onlinePreferences.getAccount()?.storeId
            ?.let { storeId ->
                storeApi.getStoresShippingInCity(cityName, zipcode)
                    .onErrorReturn {
                        if (it is ServiceNotFoundException) emptyList() else throw it
                    }
                    .flatMap {
                        if (it.any { store -> store.storeId == storeId }) Single.just(true) else Single.just(
                            false
                        )
                    }
            }
            ?: Single.error<Boolean>(IllegalStateException("A Store ID should be set at this point"))
    }

    override fun getCityNamesForZipcode(zipcode: String): Single<List<String>> =
        geolocationApi.getCities(zipcode).map { citiesJson ->
            citiesJson.map { it.name }
        }

    override fun getShippableAddressesForCurrentStore(): Single<List<CandidateUserAddress>> {
        val storeId = onlinePreferences.getAccount()?.storeId
            ?: return Single.error(IllegalStateException("A store id should be set at that point"))
        return getUserAddresses()
            .flatMap { (_, shippingAddresses) ->
                if (shippingAddresses.isEmpty()) {
                    Single.just(emptyList())
                } else {
                    rxSingle(backgroundDispatcher) {
                        storeApi.getCitiesShippedByStore(
                            storeId,
                            GetCitiesShippedByStoreRequestJson(
                                shippingAddresses.map {
                                    ShippedCityJson(it.addressInfo.zipCode, it.addressInfo.cityName)
                                }
                            )
                        )
                    }.map {
                        shippingAddresses.toShippableAddresses(it)
                    }
                }
            }
    }

    override fun getBillingAddress(): BillingAddress? = onlinePreferences.getAccount()?.address

    override suspend fun getShippedCities(storeId: String, addresses: List<UserAddress>): Result<List<City>> =
        withContext(backgroundDispatcher) {
            executeSafeApiCall {
                storeApi.getCitiesShippedByStore(
                    storeId,
                    GetCitiesShippedByStoreRequestJson(
                        addresses.map {
                            ShippedCityJson(it.addressInfo.zipCode, it.addressInfo.cityName)
                        }
                    )
                )
            }.mapCatching { it.map { it.toDomain() } }
        }

    private fun List<UserAddress>.toShippableAddresses(shippedCities: List<ShippedCityJson>): List<CandidateUserAddress> =
        map { shippingAddress ->
            CandidateUserAddress(
                shippingAddress,
                shippedCities.any {
                    it.zipCode == shippingAddress.addressInfo.zipCode && it.city.equals(
                        shippingAddress.addressInfo.cityName,
                        ignoreCase = true
                    )
                }
            )
        }
}
