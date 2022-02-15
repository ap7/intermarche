package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class ImpDataLayerRepository(
    private val dataLayerApi: DataLayerApi,
    private val onlinePreferences: OnlinePreferences,
    private val userStoresManager: UserStoresManager
) : DataLayerRepository {

    override fun getDataLayer(): Single<DataLayer> {
        return userStoresManager.getStoreOrError()
            .flatMap { store ->
                val account = onlinePreferences.getAccount()
                dataLayerApi.getDataLayerUser(
                    pdvId = store.id,
                    userId = onlinePreferences.getAuthProfile()?.accountId
                )
                    .map {
                        it.toDomain(store, account)
                    }
                    .onErrorReturn {
                        return@onErrorReturn DataLayer(
                            storeName = store.fullStoreName,
                            storeIdITM = store.id,
                            storeItmRegion = store.geoIdentity?.region,
                            storePostalcode = store.address.postCode,
                            storeVocation = store.modelLabel,
                            storeOrderServices = store.eCommerceServices
                                .joinToString("::") {
                                    it.accessMode.value
                                },
                            storeEcommerceStatus = if (store.eCommerceIsAvailable()) 1 else 0,
                            storeCity = store.address.townLabel,
                            userLogin = if (account != null) "1" else "0",
                            userId = onlinePreferences.getAuthProfile()?.accountId,
                            userCardHolder = if (account?.loyaltyCard != null) 1 else 0,
                            userEmail = account?.email,
                            userBirthdate = account?.birthDate,
                            userFirstname = account?.firstName
                        )
                    }
            }
    }
}
