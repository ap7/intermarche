package com.intermarche.moninter.domain.stickers

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import java.lang.Exception

private const val MOBILE_LANDING_KEY_MANUAL_PDV_PILOTE = "fullinvesti_instructions_pilote"

private const val MOBILE_LANDING_KEY_MANUAL_PDV_NON_PILOTE = "fullinvesti_instructions_nopilote"

class StickersUseCase(
        private val pdvPilotRepo: RemotePilotPdvRepo,
        private val onlinePreferences: OnlinePreferences,
        private val mobileLandingRepository: MobileLandingRepository,
        private val stickersOperationsRepository: StickersOperationsRepository,
        private val loyaltyRepository: LoyaltyRepository
        ) {

    fun getManualContent(): Single<List<MobileLandingItem>> {
        return isPilotPdv().flatMap { isPilotPdv ->
            mobileLandingRepository.getMobileLanding()
                .map {
                    it[if (isPilotPdv) MOBILE_LANDING_KEY_MANUAL_PDV_PILOTE
                       else MOBILE_LANDING_KEY_MANUAL_PDV_NON_PILOTE]
                            ?: throw Exception("No content")
                }
            }
    }

    fun getOperations(): Single<List<StickersOperation>> {
        val loyaltyIdentifiers = onlinePreferences.getAccount()?.toLoyaltyIdentifiers()
                ?: return Single.error(IllegalStateException(
                        "Loyalty identifiers should be present at this point !"))

        return loyaltyRepository.getLoyaltyInfos(loyaltyIdentifiers = loyaltyIdentifiers)
            .zipWith(stickersOperationsRepository.getOperations(),
                 BiFunction<LoyaltyState, List<StickersOperation>, List<StickersOperation>> {
                     loyaltyState, operations ->
                         operations.forEach { operation ->
                             operation.balance = loyaltyState.infos?.stickersBalances
                                     ?.find { it.code == operation.code }?.balance ?: 0
                         }
                         operations
                     })
    }

    private fun isPilotPdv(): Single<Boolean> {
        return pdvPilotRepo.getPilotPdvList().map {
            onlinePreferences.getAccount()?.storeId in it.fullInvestiPilotPdvList
        }
    }
}
