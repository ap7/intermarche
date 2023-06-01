package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

interface ProspectusRepository {
    suspend fun getHomeProspectuses(
        storeId: String,
        forceLoad: Boolean = false
    ): Result<List<HomeProspectus>>

    fun getProspectus(
        prospectusId: Long,
        forceLoad: Boolean = false,
        storeId: String
    ): Single<Prospectus>

    fun getProspectusProductsAndFilters(
        prospectusId: Long,
        forceLoad: Boolean = false,
        query: String? = null,
        universes: List<Int> = emptyList(),
        brands: List<String> = emptyList(),
        storeId: String
    ): Single<ProspectusProducts>
}
