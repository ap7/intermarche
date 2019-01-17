package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

class ProspectusProductsInteractor(private val prospectusRepository: ProspectusRepository) {

    fun getProductsAndFilters(prospectusId: Int,
                              query: String? = null,
                              universes: List<Int> = emptyList(),
                              brands: List<String> = emptyList(),
                              force: Boolean = false): Single<ProspectusProducts> =
            prospectusRepository.getProspectusProductsAndFilters(prospectusId, force, query, universes, brands)

}