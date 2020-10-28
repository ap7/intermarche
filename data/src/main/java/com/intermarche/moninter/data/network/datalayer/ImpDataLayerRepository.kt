package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class ImpDataLayerRepository(private val dataLayerApi: DataLayerApi, private val onlinePreferences: OnlinePreferences, private val userStoresManager: UserStoresManager) : DataLayerRepository {

    override fun getDataLayer(): Single<DataLayer> {
        return userStoresManager.getStoreOrError()
                .flatMap { store ->
                    dataLayerApi.getDataLayerUser(pdvId = store.id, userId = onlinePreferences.getAuthProfile()?.accountId)
                            .map {
                                it.toDomain(store, onlinePreferences.getAccount())
                            }
                            .onErrorReturn {
                                return@onErrorReturn DataLayer(
                                        storeName = store.fullStoreName,
                                        storeIdITM = store.id,
                                        storeItmRegion = store.geoIdentity?.region,
                                        storePostalcode = store.address.postCode,
                                        storeVocation = store.modelLabel,
                                        storeOrderServices = store.eCommerceServices.map { it.accessMode.value }.joinToString("::"),
                                        storeEcommerceStatus = if (store.eCommerceIsAvailable()) 1 else 0,
                                        storeCity = store.address.townLabel,
                                        userLogin = if (onlinePreferences.getAccount() != null) "1" else "0",
                                        userId = onlinePreferences.getAuthProfile()?.accountId,
                                        userCardHolder = if (onlinePreferences.getAccount()?.loyaltyCard != null) 1 else 0,
                                        userEmail = onlinePreferences.getAccount()?.email)
                            }
                }
    }
}