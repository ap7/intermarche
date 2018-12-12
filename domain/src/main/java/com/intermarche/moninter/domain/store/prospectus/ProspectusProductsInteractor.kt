package com.intermarche.moninter.domain.store.prospectus

import io.reactivex.Single

class ProspectusProductsInteractor(private val prospectusRepository: ProspectusRepository) {

    fun getProductsAndFilters(prospectusId: Int, force: Boolean = false): Single<ProspectusProducts> = prospectusRepository.getProspectusProductsAndFilters(prospectusId, force)

}