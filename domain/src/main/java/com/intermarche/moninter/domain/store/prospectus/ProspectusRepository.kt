package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

interface ProspectusRepository {
    fun getHomeProspectuses(
        storeId: String,
        forceLoad: Boolean = false
    ): Single<List<HomeProspectus>>

    fun getProspectus(
        prospectusId: Int,
        forceLoad: Boolean = false,
        storeId: String
    ): Single<Prospectus>

    fun getProspectusProductsAndFilters(
        prospectusId: Int,
        forceLoad: Boolean = false,
        query: String? = null,
        universes: List<Int> = emptyList(),
        brands: List<String> = emptyList(),
        storeId: String
    ): Single<ProspectusProducts>
}
