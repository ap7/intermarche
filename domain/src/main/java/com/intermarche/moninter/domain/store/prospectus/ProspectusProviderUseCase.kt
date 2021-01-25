package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single

class ProspectusProviderUseCase(private val prospectusRepository: ProspectusRepository,
                                private val pdvPilotRepo: RemotePilotPdvRepo) {

    fun getHomeProspectuses(storeId: String, forceLoad: Boolean = false): Single<List<HomeProspectus>> {
        return pdvPilotRepo.getPilotPdvList()
                .map {
                    val isPilotPdv = storeId in it.cacomPilotPdvList
                    getValueForFF(isPilotPdv)
                }.flatMap { isCaCom ->
                    prospectusRepository.getHomeProspectuses(storeId, forceLoad, isCaCom)
                }
    }

    fun getProspectus(storeId: String, prospectusId: Int, forceLoad: Boolean = false): Single<Prospectus> {
        return pdvPilotRepo.getPilotPdvList()
                .map {
                    val isPilotPdv = storeId in it.cacomPilotPdvList
                    getValueForFF(isPilotPdv)
                }.flatMap { isCaCom ->
                    prospectusRepository.getProspectus(prospectusId, forceLoad, isCaCom)
                }
    }

    fun getProspectusProductsAndFilters(storeId: String, prospectusId: Int, forceLoad: Boolean = false, query: String? = null, universes: List<Int> = emptyList(), brands: List<String> = emptyList()): Single<ProspectusProducts> {
        return pdvPilotRepo.getPilotPdvList()
                .map {
                    val isPilotPdv = storeId in it.cacomPilotPdvList
                    getValueForFF(isPilotPdv)
                }.flatMap { isCaCom ->
                    prospectusRepository.getProspectusProductsAndFilters(prospectusId, forceLoad, query, universes, brands, isCaCom)
                }
    }

    private fun getValueForFF(isPilotPdv: Boolean): Boolean {
        return if (FeatureFlippingConfig.isCacomIsEnabledEnabled()) {
            if (FeatureFlippingConfig.isCacomPilotIsEnabledEnabled()) {
                isPilotPdv
            } else {
                true
            }
        } else {
            false
        }
    }

}