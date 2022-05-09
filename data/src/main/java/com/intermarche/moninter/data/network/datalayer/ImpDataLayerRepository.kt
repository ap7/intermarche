package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.datalayer.DataLayerRepository
import com.intermarche.moninter.domain.store.Store

class ImpDataLayerRepository(
    private val dataLayerApi: DataLayerApi,
) : DataLayerRepository {

    override suspend fun getDataLayer(
        store: Store,
        account: Account?,
        accountId: String?
    ): Result<DataLayer> {
        return executeSafeApiCall {
            dataLayerApi.getDataLayerUser(pdvId = store.id, userId = accountId)
        }.mapCatching { it.toDomain(store, account) }
    }
}
