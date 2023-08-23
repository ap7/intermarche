package com.intermarche.moninter.domain.datalayer

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.store.Store

interface DataLayerRepository {
    suspend fun getDataLayer(
        store: Store,
        account: Account?,
        accountId: String?,
    ): Result<DataLayer>
}
