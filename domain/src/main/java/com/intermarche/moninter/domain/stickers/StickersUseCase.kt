package com.intermarche.moninter.domain.stickers

import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.toLoyaltyIdentifiers
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type.FID_STICKERS
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.remoteconfig.remotePilotPdv.GetRemotePilotPdvUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import org.threeten.bp.LocalDate

private const val MOBILE_LANDING_KEY_MANUAL_PDV_PILOTE = "fullinvesti_instructions_pilote"

private const val MOBILE_LANDING_KEY_MANUAL_PDV_NON_PILOTE = "fullinvesti_instructions_nopilote"

class StickersUseCase(
    private val pdvPilotRepo: RemotePilotPdvRepo,
    private val onlinePreferences: OnlinePreferences,
    private val mobileLandingRepository: MobileLandingRepository,
    private val stickersOperationsRepository: StickersOperationsRepository,
    private val loyaltyRepository: LoyaltyRepository,
    private val remoteBannersRepository: RemoteBannersRepository,
    private val userLocalStoreRepository: UserLocalStoreRepository,
) {

    fun getManualContent(): Single<List<MobileLandingItem>> {
        return isPilotPdv().flatMap { isPilotPdv ->
            mobileLandingRepository.getMobileLanding()
                .map {
                    it[
                        if (isPilotPdv) {
                            MOBILE_LANDING_KEY_MANUAL_PDV_PILOTE
                        } else {
                            MOBILE_LANDING_KEY_MANUAL_PDV_NON_PILOTE
                        },
                    ]
                        ?: throw Exception("No content")
                }
        }
    }

    fun getOperations(): Single<List<StickersOperation>> = getOperations(false)

    fun refreshBalances(): Single<List<StickersOperation>> = getOperations(true)

    fun shareStickers(
        operation: StickersOperation,
        recipientCardNumber: String,
        stickersQty: Int,
        recipientOptIn: Boolean,
    ): Completable {
        val senderCardNumber = onlinePreferences.getAccount()?.loyaltyCard?.cardNumber
            ?: return Completable.error(
                IllegalStateException(
                    "Loyalty identifiers should be present at this point !",
                ),
            )

        return stickersOperationsRepository.shareStickers(
            operation.code,
            senderCardNumber,
            recipientCardNumber,
            stickersQty,
            recipientOptIn,
        )
            .onErrorResumeNext {
                Completable.error(
                    if (it is BadRequestException) {
                        when (it.code) {
                            "RECIPIENT_CARD_UNKNOWN" -> RecipientCardUnknownException(
                                recipientCardNumber,
                            )
                            "RECIPIENT_CARD_INVALID" -> RecipientCardInvalidException(
                                recipientCardNumber,
                            )
                            "RECIPIENT_CARD_SENDER" -> RecipientCardIsSenderException()
                            "STICKER_QTY_EXCEEDED" -> StickerQuantityExceededException()
                            else -> it
                        }
                    } else {
                        it
                    },
                )
            }
    }

    class RecipientCardUnknownException(val recipientCardNumber: String) : Exception()
    class RecipientCardInvalidException(val recipientCardNumber: String) : Exception()
    class RecipientCardIsSenderException() : Exception()
    class StickerQuantityExceededException : Exception()

    private fun getOperations(forceLoad: Boolean): Single<List<StickersOperation>> {
        val loyaltyIdentifiers = onlinePreferences.getAccount()?.toLoyaltyIdentifiers()
            ?: return Single.error(
                IllegalStateException(
                    "Loyalty identifiers should be present at this point !",
                ),
            )

        return loyaltyRepository.getLoyaltyInfos(
            loyaltyIdentifiers = loyaltyIdentifiers,
            forceLoad = forceLoad,
        )
            .zipWith(
                stickersOperationsRepository.getOperations(),
                BiFunction<LoyaltyState, List<StickersOperation>, List<StickersOperation>> { loyaltyState, operations ->
                    operations.forEach { operation ->
                        operation.balance = loyaltyState.infos?.stickersBalances
                            ?.find { it.code == operation.code }?.balance ?: 0
                    }
                    operations
                },
            )
    }

    fun isPilotPdv(): Single<Boolean> {
        return pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)
            .flatMap {
                GetRemotePilotPdvUseCase.isPilotPdv(
                    pdvPilotRepo,
                    userLocalStoreRepository,
                    RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key,
                    FeatureFlippingConfig.isFullInvestiEnabled(),
                    // No pilot FF for full investi, all pdv activated when list is empty.
                    !it.isEmpty(),
                )
            }
    }

    fun getOperationBanner(): Single<Banner> {
        if (!FeatureFlippingConfig.isFullInvestiEnabled()) {
            return Single.error(NoDataAvailableException())
        }

        return isPilotPdv().flatMap {
            if (it) {
                remoteBannersRepository.getBannerById(FID_STICKERS)
                    .map { banner ->
                        val today = LocalDate.now()
                        if ((banner.startDate == null || banner.startDate <= today) &&
                            (banner.endDate == null || banner.endDate >= today)
                        ) {
                            banner
                        } else {
                            throw NoDataAvailableException()
                        }
                    }
            } else {
                throw NoDataAvailableException()
            }
        }
    }
}
