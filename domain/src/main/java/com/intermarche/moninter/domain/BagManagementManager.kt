package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.remoteconfig.PilotPdv
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import timber.log.Timber

class BagManagementManager(
        private val userStoresManager: UserStoresManager
) {
    fun isBagManagementActive(pilotPdv: PilotPdv?): Single<Boolean> {
        return if (FeatureFlippingConfig.isBagManagementEnabled()) {
            if (FeatureFlippingConfig.isBagManagementPilotEnabled()) {
                userStoresManager.getStoreOrError()
                        .flatMap {
                            val isActive = isStoreInPilotList(it.id, pilotPdv?.bagManagementPilotPdvList)
                            Single.just(isActive)
                        }.onErrorReturn {
                            false
                        }
            } else Single.just(true)
        } else {
            Single.just(false)
        }
    }

    private fun isStoreInPilotList(pdvId: String, pilotList: List<String>?): Boolean = pilotList?.firstOrNull { it == pdvId }?.isBlank() == false
}