package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

interface ProspectusRepository {
    fun getHomeProspectuses(storeId: String, forceLoad: Boolean = false): Single<List<HomeProspectus>>
    fun getProspectus(prospectusId: Int, forceLoad: Boolean = false): Single<Prospectus>
    fun getProspectusProductsAndFilters(prospectusId: Int, forceLoad: Boolean = false): Single<ProspectusProducts>
}