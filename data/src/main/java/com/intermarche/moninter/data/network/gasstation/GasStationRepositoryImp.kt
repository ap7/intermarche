package com.intermarche.moninter.data.network.gasstation

import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasStationRepository
import io.reactivex.Single

class GasStationRepositoryImp(
        private val gasStationApi: GasStationApi
): GasStationRepository {
    override fun getPrices(storeId: String): Single<List<GasPrice>> {
        return gasStationApi.getPrices(storeId).map { it.toDomain() }
    }
}
