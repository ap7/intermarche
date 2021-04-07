package com.intermarche.moninter.domain.gasstation

import io.reactivex.Single

interface GasStationRepository {
    fun getPrices(storeId: String): Single<List<GasPrice>>
}
