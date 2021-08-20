package com.intermarche.moninter.domain.remoteconfig.remotePilotPdv

import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import io.reactivex.Single

class GetRemotePilotPdvUseCase(private val remotePilotPdvRepo: RemotePilotPdvRepo) {
    companion object {
        /**
         * @param globalFF featureflipping around the whole feature
         * @param pilotEnabledFF true, check that the current pdv is in the pilot list,
         *        false, feature is enabled on all pdv.
         */
        fun isPilotPdv(
            remotePilotPdvRepo: RemotePilotPdvRepo,
            userLocalStoreRepository: UserLocalStoreRepository,
            pilotPdvListType: RemotePilotPdvRepo.PilotPdvListType,
            globalFF: Boolean,
            pilotEnabledFF: Boolean,
        ): Single<Boolean> {
            return if (globalFF) {
                if (pilotEnabledFF) {
                    remotePilotPdvRepo.getPilotPdvList(pilotPdvListType)
                        .map {
                            userLocalStoreRepository.getLocalStore()?.id in it
                        }
                        .onErrorReturn { false }
                } else Single.just(true)
            } else {
                Single.just(false)
            }
        }
    }
}