package com.intermarche.moninter.domain.gasstation

interface GasStationRepository {
    suspend fun getPrices(storeId: String): Result<GasPricesForStation>
}
