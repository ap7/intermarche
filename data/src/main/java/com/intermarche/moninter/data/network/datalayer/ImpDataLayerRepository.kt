package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class ImpDataLayerRepository(private val dataLayerApi: DataLayerApi, private val onlinePreferences: OnlinePreferences, private val userStoresManager: UserStoresManager) : DataLayerRepository {
    override fun getDataLayer(): Single<DataLayer> {
        return userStoresManager.getStoreOrError()
                .flatMap { store ->
                    dataLayerApi.getDataLayerUser(pdvId = store.id, userId = onlinePreferences.getAuthProfile()?.accountId)
                            .map {
                                it.toDomain()
                            }
                            .onErrorReturn {
                                return@onErrorReturn DataLayer(
                                        storeIdITM = store.id,
                                        storePostalcode = store.address.postCode,
                                        storeVocation = store.modelLabel,
                                        storeOrderServices = store.services.map { it.serviceName }.joinToString("::"),
                                        storeEcommerceStatus = if (store.eCommerceIsAvailable()) 1 else 0,
                                        storeCity = store.address.townLabel,
                                        userLogin = if (onlinePreferences.getAccount() != null) "1" else "0",
                                        userId = onlinePreferences.getAuthProfile()?.accountId,
                                        userCardHolder = if (onlinePreferences.getAccount()?.loyaltyCard != null) 1 else 0)
                            }
                }

                .subscribeOn(Schedulers.io())

                .observeOn(AndroidSchedulers.mainThread())
    }

}