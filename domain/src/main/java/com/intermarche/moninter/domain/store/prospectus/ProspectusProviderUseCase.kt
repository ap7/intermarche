package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

class ProspectusProviderUseCase(
    private val prospectusRepository: ProspectusRepository
) {

    suspend fun getHomeProspectuses(
        storeId: String,
        forceLoad: Boolean = false
    ): Result<List<HomeProspectus>> {
        return prospectusRepository.getHomeProspectuses(storeId, forceLoad)
    }

    fun getProspectusProductsAndFilters(
        storeId: String,
        prospectusId: Long,
        forceLoad: Boolean = false,
        query: String? = null,
        universes: List<Int> = emptyList(),
        brands: List<String> = emptyList()
    ): Single<ProspectusProducts> {
        return prospectusRepository.getProspectusProductsAndFilters(
            prospectusId,
            forceLoad,
            query,
            universes,
            brands,
            storeId = storeId
        )
    }
}
