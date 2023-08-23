package com.intermarche.moninter.domain.stickers

import android.content.SharedPreferences
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingRepository
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type.FID_STICKERS
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemotePilotPdvRepo
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardInvalidException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardIsSenderException
import com.intermarche.moninter.domain.stickers.StickersUseCase.RecipientCardUnknownException
import com.intermarche.moninter.domain.stickers.StickersUseCase.StickerQuantityExceededException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate

@RunWith(MockitoJUnitRunner::class)
class StickersUseCaseTest {

    @Mock
    lateinit var pdvPilotRepo: RemotePilotPdvRepo

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var mobileLandingRepository: MobileLandingRepository

    @Mock
    lateinit var stickersOperationsRepository: StickersOperationsRepository

    @Mock
    lateinit var loyaltyRepository: LoyaltyRepository

    @Mock
    lateinit var remoteBannersRepository: RemoteBannersRepository

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    lateinit var useCase: StickersUseCase

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        useCase = StickersUseCase(
            pdvPilotRepo,
            onlinePreferences,
            mobileLandingRepository,
            stickersOperationsRepository,
            loyaltyRepository,
            remoteBannersRepository,
            userLocalStoreRepository,
        )
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(true)
    }

    @Test
    fun should_have_pilotpdv_flag() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("012345", "112345", "212345")

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(pilotList),
        )
        val store: Store = mock()
        given(store.id).willReturn(storeId)
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.isPilotPdv().test()

        // Then
        res.assertValue(true)
    }

    @Test
    fun should_have_pilotpdv_flag_when_no_pilote() {
        // Given
        val storeId = "012345"
        val pilotList = emptyList<String>()

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(pilotList),
        )

        // When
        val res = useCase.isPilotPdv().test()

        // Then
        res.assertValue(true)
    }

    @Test
    fun should_nothave_pilotpdv_flag() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("112345", "212345")

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(pilotList),
        )

        val store: Store = mock()
        given(store.id).willReturn(storeId)
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.isPilotPdv().test()

        // Then
        res.assertValue(false)
    }

    @Test
    fun should_get_pilote_landing_on_pilote_pdv() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("012345", "112345", "212345")

        val piloteManualContent = emptyList<MobileLandingItem>()
        val noPiloteManualContent = emptyList<MobileLandingItem>()

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(pilotList),
        )

        val store: Store = mock()
        given(store.id).willReturn(storeId)
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        given(mobileLandingRepository.getMobileLanding()).willReturn(
            Single.just(
                mapOf(
                    "fullinvesti_instructions_pilote" to piloteManualContent,
                    "fullinvesti_instructions_nopilote" to noPiloteManualContent,
                ),
            ),
        )

        // When
        val res = useCase.getManualContent().test()

        // Then
        res.assertValue(piloteManualContent)
    }

    @Test
    fun should_get_nonpilote_landing_on_nonpilote_pdv() {
        // Given
        val storeId = "012345"
        val pilotList = listOf("112345", "212345")

        val piloteManualContent = emptyList<MobileLandingItem>()
        val noPiloteManualContent = emptyList<MobileLandingItem>()

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key)).willReturn(
            Single.just(pilotList),
        )

        val store: Store = mock()
        given(store.id).willReturn(storeId)
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        given(mobileLandingRepository.getMobileLanding()).willReturn(
            Single.just(
                mapOf(
                    "fullinvesti_instructions_pilote" to piloteManualContent,
                    "fullinvesti_instructions_nopilote" to noPiloteManualContent,
                ),
            ),
        )

        // When
        val res = useCase.getManualContent().test()

        // Then
        res.assertValue(noPiloteManualContent)
    }

    @Test
    fun should_get_operations() {
        // Given
        val operations = listOf(Data.stickersOperation.copy(code = "OP1"))
        given(stickersOperationsRepository.getOperations()).willReturn(Single.just(operations))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), eq(false), any()))
            .willReturn(
                Single.just(
                    Data.loyaltyState.copy(
                        infos = Data.loyaltyInfos.copy(
                            stickersBalances = listOf(
                                Data.stickersBalance.copy(code = "OP1", balance = 12),
                            ),
                        ),
                    ),
                ),
            )

        given(onlinePreferences.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.accountFixture.copy(
                loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard,
            ),
        )

        // When
        val res = useCase.getOperations().test()

        // Then
        res.assertValue {
            it.size == 1 &&
                it[0].balance == 12
        }
    }

    @Test
    fun should_get_fresh_balance_when_refresh() {
        // Given
        val operations = listOf(Data.stickersOperation.copy(code = "OP1"))
        given(stickersOperationsRepository.getOperations()).willReturn(Single.just(operations))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), eq(true), any()))
            .willReturn(
                Single.just(
                    Data.loyaltyState.copy(
                        infos = Data.loyaltyInfos.copy(
                            stickersBalances = listOf(
                                Data.stickersBalance.copy(code = "OP1", balance = 12),
                            ),
                        ),
                    ),
                ),
            )

        given(onlinePreferences.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.accountFixture.copy(
                loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard,
            ),
        )

        // When
        val res = useCase.refreshBalances().test()

        // Then
        res.assertValue {
            it.size == 1 &&
                it[0].balance == 12
        }
    }

    @Test
    fun should_share_stickers_ok() {
        // Given
        val operation = Data.stickersOperation.copy(code = "OP1")
        val senderCardNumber = "1234567890123456789"
        val recipientCardNumber = "9876543210987654321"
        val stickersQty = 2
        val recipientOptIn = true
        given(
            stickersOperationsRepository.shareStickers(
                eq("OP1"),
                eq(senderCardNumber),
                eq(recipientCardNumber),
                eq(stickersQty),
                eq(recipientOptIn),
            ),
        )
            .willReturn(Completable.complete())

        given(onlinePreferences.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.accountFixture.copy(
                loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard.copy(
                    cardNumber = senderCardNumber,
                ),
            ),
        )

        // When
        val res = useCase.shareStickers(operation, recipientCardNumber, stickersQty, recipientOptIn)
            .test()

        // Then
        res.assertComplete()
    }

    @Test
    fun should_parse_share_stickers_errors() {
        // Given
        val operation = Data.stickersOperation.copy(code = "OP1")
        val senderCardNumber = "1234567890123456789"
        val recipientCardNumber = "9876543210987654321"
        val stickersQty = 2
        val recipientOptIn = true

        given(onlinePreferences.getAccount()).willReturn(
            com.intermarche.moninter.domain.account.accountFixture.copy(
                loyaltyCard = com.intermarche.moninter.domain.account.Data.loyaltyCard,
            ),
        )

        // Given
        given(stickersOperationsRepository.shareStickers(any(), any(), any(), any(), any()))
            .willReturn(
                Completable.error(
                    BadRequestException(
                        null,
                        Throwable(),
                        "",
                        "RECIPIENT_CARD_UNKNOWN",
                    ),
                ),
            )

        // When
        val res = useCase.shareStickers(operation, recipientCardNumber, stickersQty, recipientOptIn)
            .test()

        // Then
        res.assertError(RecipientCardUnknownException::class.java)
        res.assertError { (it as RecipientCardUnknownException).recipientCardNumber == recipientCardNumber }

        // Given
        given(stickersOperationsRepository.shareStickers(any(), any(), any(), any(), any()))
            .willReturn(
                Completable.error(
                    BadRequestException(
                        null,
                        Throwable(),
                        "",
                        "RECIPIENT_CARD_INVALID",
                    ),
                ),
            )

        // When
        val res2 =
            useCase.shareStickers(operation, recipientCardNumber, stickersQty, recipientOptIn)
                .test()

        // Then
        res2.assertError(RecipientCardInvalidException::class.java)
        res2.assertError { (it as RecipientCardInvalidException).recipientCardNumber == recipientCardNumber }

        // Given
        given(stickersOperationsRepository.shareStickers(any(), any(), any(), any(), any()))
            .willReturn(
                Completable.error(
                    BadRequestException(
                        null,
                        Throwable(),
                        "",
                        "STICKER_QTY_EXCEEDED",
                    ),
                ),
            )

        // When
        val res3 =
            useCase.shareStickers(operation, recipientCardNumber, stickersQty, recipientOptIn)
                .test()

        // Then
        res3.assertError(StickerQuantityExceededException::class.java)

        // Given
        given(stickersOperationsRepository.shareStickers(any(), any(), any(), any(), any()))
            .willReturn(
                Completable.error(
                    BadRequestException(
                        null,
                        Throwable(),
                        "",
                        "RECIPIENT_CARD_SENDER",
                    ),
                ),
            )

        // When
        val res4 =
            useCase.shareStickers(operation, recipientCardNumber, stickersQty, recipientOptIn)
                .test()

        // Then
        res4.assertError(RecipientCardIsSenderException::class.java)
    }

    @Test
    fun should_get_banner_when_available() {
        // Given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(true)

        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(
                Banner(
                    id = FID_STICKERS,
                    screen = "fid",
                    url = "banner.jpg",
                    target = "PYR",
                    startDate = null,
                    endDate = null,
                ),
            ),
        )

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key))
            .willReturn(
                Single.just(
                    emptyList(),
                ),
            )

        // When
        val res = useCase.getOperationBanner().test()

        // Then
        res.assertNoErrors()
        res.assertComplete()
        res.assertValue { it.url == "banner.jpg" && it.target == "PYR" }
    }

    @Test
    fun should_not_get_banner_when_ff_off() {
        // Given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(false)

        // When
        val res = useCase.getOperationBanner().test()

        // Then
        res.assertError(NoDataAvailableException::class.java)
    }

    @Test
    fun should_not_get_banner_when_no_pilot_pdv() {
        // Given
        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(true)

        val storeId = "012345"
        val pilotList = listOf("112345", "212345")

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key))
            .willReturn(Single.just(pilotList))

        val store: Store = mock()
        given(store.id).willReturn(storeId)
        given(userLocalStoreRepository.getLocalStore()).willReturn(store)

        // When
        val res = useCase.getOperationBanner().test()

        // Then
        res.assertError(NoDataAvailableException::class.java)
    }

    @Test
    fun should_not_get_banner_when_not_available() {
        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.error(NoDataAvailableException()),
        )

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(true)

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key))
            .willReturn(
                Single.just(
                    emptyList(),
                ),
            )

        // When
        val res = useCase.getOperationBanner().test()

        // Then
        res.assertError(NoDataAvailableException::class.java)
    }

    @Test
    fun should_not_get_banner_when_dates_mismatch() {
        // Given
        val today = LocalDate.now()

        val bannerBuilder = { startDate: LocalDate?, endDate: LocalDate? ->
            Banner(
                id = FID_STICKERS,
                screen = "fid",
                url = "banner.jpg",
                target = "PYR",
                startDate = startDate,
                endDate = endDate,
            )
        }

        val bannerOutDated = bannerBuilder(
            LocalDate.ofYearDay(today.year - 2, today.dayOfYear),
            LocalDate.ofYearDay(today.year - 1, today.dayOfYear),
        )
        val bannerOutDated2 = bannerBuilder(
            null,
            LocalDate.ofYearDay(today.year - 1, today.dayOfYear),
        )
        val bannerNotReady = bannerBuilder(
            LocalDate.ofYearDay(today.year + 1, today.dayOfYear),
            LocalDate.ofYearDay(today.year + 2, today.dayOfYear),
        )
        val bannerNotReady2 = bannerBuilder(
            LocalDate.ofYearDay(today.year + 1, today.dayOfYear),
            null,
        )

        val bannerMisformated = bannerBuilder(
            LocalDate.ofYearDay(today.year + 1, today.dayOfYear),
            LocalDate.ofYearDay(today.year - 1, today.dayOfYear),
        )

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getFullInvestiId()),
                any(),
            ),
        ).willReturn(true)

        given(pdvPilotRepo.getPilotPdvList(RemotePilotPdvRepo.PilotPdvListType.PILOT_STICKERS.key))
            .willReturn(Single.just(emptyList()))

        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(bannerOutDated),
        )

        // When -> Then
        useCase.getOperationBanner().test()
            .assertError(NoDataAvailableException::class.java)

        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(bannerOutDated2),
        )
        // When -> Then
        useCase.getOperationBanner().test()
            .assertError(NoDataAvailableException::class.java)

        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(bannerNotReady),
        )
        // When -> Then
        useCase.getOperationBanner().test()
            .assertError(NoDataAvailableException::class.java)

        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(bannerNotReady2),
        )
        // When -> Then
        useCase.getOperationBanner().test()
            .assertError(NoDataAvailableException::class.java)

        // Given
        given(remoteBannersRepository.getBannerById(FID_STICKERS)).willReturn(
            Single.just(bannerMisformated),
        )
        // When -> Then
        useCase.getOperationBanner().test()
            .assertError(NoDataAvailableException::class.java)
    }
}
