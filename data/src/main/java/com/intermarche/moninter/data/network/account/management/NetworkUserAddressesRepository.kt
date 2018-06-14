package com.intermarche.moninter.data.network.account.management

import com.intermarche.moninter.data.network.account.util.GeolocationApi
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.account.UserAddresses
import com.intermarche.moninter.domain.account.UserAddressesRepository
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single

/**
 * Repository that holds user addresses (billing, delivery/shipping, ...)
 */
class NetworkUserAddressesRepository(private val accountApi: AccountApi,
                                     private val storeApi: StoreApi,
                                     private val geolocationApi: GeolocationApi,
                                     private val countries: List<Country>,
                                     private val onlinePreferences: OnlinePreferences) : UserAddressesRepository {


    override fun getUserAddresses(): Single<UserAddresses> = onlinePreferences.getAuthProfile()
            ?.let {
                accountApi.getUserAddresses(it.accountId).map { it.toUserAddresses(countries) }
            }
            ?: Single.error(IllegalStateException("An auth profile should be defined to fetch user addresses."))


    override fun upsertAddress(userAddress: UserAddress): Completable = onlinePreferences.getAuthProfile()?.let { authProfile ->
        if (userAddress.id == UserAddress.ID_ADDRESS_IN_CREATION) {
            accountApi.createUserAddress(authProfile.accountId, userAddress.toJson())
        } else {
            accountApi.updateUserAddress(authProfile.accountId, userAddress.id, userAddress.toJson())
        }
    } ?: Completable.error(IllegalStateException("An auth profile should be defined to fetch user addresses."))


    override fun getFirstShippingAddressForUserStore(): Maybe<UserAddress> {
        return getUserAddresses()
                .flatMapMaybe { addresses ->
                    val firstAddress = addresses.shippingAddresses.firstOrNull()
                    if (firstAddress == null) {
                        Maybe.empty<UserAddress>()
                    } else {
                        isAvailableForCurrentStore(firstAddress)
                                .flatMapMaybe { eligible -> if (eligible) Maybe.just(firstAddress) else Maybe.empty() }
                    }
                }
    }

    override fun isAvailableForCurrentStore(userAddress: UserAddress): Single<Boolean> {
        return onlinePreferences.getAccount()?.storeId
                ?.let { storeId ->
                    storeApi.getStoresShippingInCity(userAddress.addressInfo.cityName, userAddress.addressInfo.zipCode)
                            .flatMap { if (it.any { store -> store.storeId == storeId }) Single.just(true) else Single.just(false) }
                }
                ?: Single.error<Boolean>(IllegalStateException("A Store ID should be set at this point"))
    }

    override fun getCityNamesForZipcode(zipcode: String): Single<List<String>> = geolocationApi.getCities(zipcode).map { citiesJson ->
        citiesJson.map { it.name }
    }
}