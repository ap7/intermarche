package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

class ProspectusProviderUseCase(private val prospectusRepository: ProspectusRepository) {

    fun getHomeProspectuses(storeId: String, forceLoad: Boolean = false): Single<List<HomeProspectus>> {
        return prospectusRepository.getHomeProspectuses(storeId, forceLoad)
    }

    fun getProspectus(storeId: String, prospectusId: Int, forceLoad: Boolean = false): Single<Prospectus> {
        return prospectusRepository.getProspectus(prospectusId, forceLoad,storeId)
    }

    fun getProspectusProductsAndFilters(storeId: String, prospectusId: Int, forceLoad: Boolean = false, query: String? = null, universes: List<Int> = emptyList(), brands: List<String> = emptyList()): Single<ProspectusProducts> {
        return prospectusRepository.getProspectusProductsAndFilters(prospectusId, forceLoad, query, universes, brands, storeId = storeId)
    }
}
