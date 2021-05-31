package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig

class BagManagementManager(
        private val userLocalStoreRepository: UserLocalStoreRepository
) {
    fun isBagManagementActive(pilotPdv: PilotPdv?): Boolean {
        return if (FeatureFlippingConfig.isBagManagementEnabled()) {
            if (FeatureFlippingConfig.isBagManagementPilotEnabled()) {
                isStoreInPilotList(pilotPdv?.bagManagementPilotPdvList)
            } else true
        } else {
            false
        }
    }

    private fun isStoreInPilotList(pilotList: List<String>?): Boolean = pilotList?.firstOrNull { it == userLocalStoreRepository.getLocalStore()?.id }?.isBlank() == false
}