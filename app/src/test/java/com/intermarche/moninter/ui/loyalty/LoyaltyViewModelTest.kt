package com.intermarche.moninter.ui.loyalty

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.loyalty.LoyaltyIdentifiers
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.domain.loyalty.LoyaltyState.Status
import com.intermarche.moninter.domain.loyalty.currentAdvantagePercent
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVouchers
import com.intermarche.moninter.domain.loyalty.voucher.GetUserVouchersInteractor
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type.FID_STICKERS
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.LOYALTY_CTA_CREATE_CARD
import com.intermarche.moninter.ui.LOYALTY_SETUP_LINKING_CTA
import com.intermarche.moninter.ui.account.Data.authProfile
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel
import com.intermarche.moninter.ui.store.Data.Domain
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.*


@RunWith(MockitoJUnitRunner.Silent::class)
class LoyaltyViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock lateinit var loyaltyRepository: LoyaltyRepository
    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var accountService: AccountService
    @Mock lateinit var storeRepository: StoreRepository
    @Mock lateinit var getUserVouchersInteractor: GetUserVouchersInteractor
    @Mock lateinit var localPreferences: LocalPreferences
    @Mock lateinit var userSession: UserSession
    @Mock lateinit var stickersUseCase: StickersUseCase
    @Mock lateinit var mockPrefs: SharedPreferences
    @Mock lateinit var storesManager: UserStoresManager


    lateinit var viewModel: LoyaltyViewModel

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        Locale.setDefault(Locale.FRANCE)
        val account = mock<Account>()
        FeatureFlippingLocal.init(mockPrefs)
        given(userProfile.getAccount()).willReturn(account)
        given(storeRepository.getStoreDetails(any(), any())).willReturn(Single.error(RuntimeException("Test error : mock it yourself !")))
        given(getUserVouchersInteractor.getUserVouchers(any())).willReturn(Single.just(DownloadableVouchers(emptyList(), emptyList(), emptyList(), emptyList())))
        given(localPreferences.isLSUpdateRequested()).willReturn(false)
        given(stickersUseCase.getOperationBanner()).willReturn(Single.error(NoDataAvailableException()))
        WordingServiceImp.wordingRepository = mock()
        given(WordingServiceImp.wordingRepository.getStringByName(LOYALTY_CTA_CREATE_CARD)).willReturn("Créer ma carte")
        given(WordingServiceImp.wordingRepository.getStringByName(LOYALTY_SETUP_LINKING_CTA)).willReturn("Activer ma carte")
        viewModel = LoyaltyViewModel(loyaltyRepository, userProfile, accountService, storeRepository, getUserVouchersInteractor, localPreferences, userSession, stickersUseCase, storesManager)
    }

    @Test
    fun should_get_an_empty_state_with_create_car_has_card_when_not_authenticated() {
        //Given
        given(userSession.isSignedIn()).willReturn(false)
        // When
        viewModel.refresh()
        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(viewModel.hasData.get()).isFalse()
        assertThat(emptyState?.actions?.size).isEqualTo(2)
        assertThat(emptyState?.actions?.get(0)?.actionRes).isEqualTo(R.string.loyalty_cta_create_card)
        assertThat(emptyState?.actions?.get(1)?.actionRes).isEqualTo(R.string.loyalty_setup_linking_cta)
    }

    @Test
    fun should_get_an_empty_state_when_requesting_activation() {
        //Given
        given(localPreferences.isLSUpdateRequested()).willReturn(true)

        //When
        viewModel.refresh()

        //Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(viewModel.hasData.get()).isFalse()

    }

    @Test
    fun should_get_an_empty_state_when_service_call_failed() {
        // When
        given(userSession.isSignedIn()).willReturn(true)
        viewModel.refresh()

        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(viewModel.hasData.get()).isFalse()
    }

    @Test
    fun should_format_loyalty_bonus() {
        val now = ZonedDateTime.now()
        val loyaltyState = createLoyaltyState(visitsInProgress = 2,
                                              minVisitsForBonus = 4,
                                              dateTime = ZonedDateTime.of(2017, 3, 1, 11, 59, 0, 0, ZoneId.systemDefault()),
                                              balance = 5010)
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(now), any(), eq(false), any())).willReturn(Single.just(loyaltyState))
        given(userSession.isSignedIn()).willReturn(true)
        viewModel.refresh()

        assertThat(viewModel.nbVisits.get()).isEqualTo(2)
        assertThat(viewModel.updateDate.get()).isEqualTo("01 mars 2017")
        assertThat(viewModel.updateTime.get()).isEqualTo("11:59")
        assertThat(viewModel.loyaltyDiscountPercent.get()).isEqualTo(loyaltyState.infos!!.currentAdvantagePercent)
        assertThat(viewModel.balance.get()).isEqualTo("50,10 €")
        assertThat(viewModel.reset.get()).isNull()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_map_reset_balance_when_reset_is_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = BalanceReset(1250, LocalDate.of(2018, 1, 5), LocalDate.of(2018, 1, 7)))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount)
        given(userSession.isSignedIn()).willReturn(true)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), eq(true), eq(false), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        viewModel.refresh()

        /* THEN */
        val reset = viewModel.reset.get()!!
        assertThat(reset).isNotNull()
        assertThat(reset.balance).isEqualTo("12,50 €")
        assertThat(reset.updateDate).isEqualTo("05/01/2018")
        assertThat(reset.ceilingDate).isEqualTo("07/01/2018")
        assertThat(viewModel.emptyState.get()).isNull()
        assertThat(viewModel.actionDataChanged.getEventValue()).isTrue()
    }

    @Test
    fun should_set_reset_balance_to_null_when_reset_is_not_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = null)
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount)
        given(userSession.isSignedIn()).willReturn(true)

        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), eq(true), eq(false), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        viewModel.refresh()

        /* THEN */
        assertThat(viewModel.reset.get()).isNull()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_show_pro_empty_state_when_account_is_pro() {
        // Given

        given(userProfile.getAccount()).willReturn(onlineAccount.copy(isPro = true))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userSession.isSignedIn()).willReturn(true)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(eCommerceServices = listOf(mock())))))

        // When
        viewModel.refresh()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.conso_mieux_savings_pro_title_ecommerce)
        assertThat(emptyState.infoRes).isEqualTo(R.string.conso_mieux_savings_pro_message_ecommerce)
    }

    @Test
    fun should_show_fidInProgress_empty_state_when_fidelity_is_pending() {
        // Given
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(isLoyaltyPending = true))
        given(accountService.fetchAccount(any())).willReturn(Single.just(onlineAccount.copy(isLoyaltyPending = true)))
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(authProfile)

        // When
        viewModel.refresh()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_pending_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_pending_msg)
        assertThat(emptyState.infoArgs).isEqualTo(arrayOf(onlineAccount.email))
    }

    @Test
    fun should_show_create_emptyState_when_fidelity_is_absent() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(loyaltyCard = null))
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refresh()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_setup_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_setup_text)
        assertThat(emptyState.actions).hasSize(2)

        assertThat(viewModel.actionGoToCreateLoyalty.value).isNull()
        emptyState.actions[0].onClick()
        assertThat(viewModel.actionGoToCreateLoyalty.value).isNotNull()

        assertThat(viewModel.actionGoToLinkLoyalty.value).isNull()
        emptyState.actions[1].onClick()
        assertThat(viewModel.actionGoToLinkLoyalty.value).isNotNull()
        assertThat(viewModel.actionSendLoyaltyScreenTag.value).isNotNull()
    }

    fun should_show_create_emptyState_when_fidelity_is_absent_legacy() {
        // Given
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(loyaltyCard = null))
        given(userSession.isSignedIn()).willReturn(false)

        // When
        viewModel.refresh()

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_setup_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_setup_text)
        assertThat(emptyState.actions).hasSize(2)

        assertThat(viewModel.actionGoToLinkLoyalty.value).isNull()
        emptyState.actions[0].onClick()
        assertThat(viewModel.actionGoToLinkLoyalty.value).isNotNull()

        assertThat(viewModel.actionGoToCreateLoyalty.value).isNull()
        emptyState.actions[1].onClick()
        assertThat(viewModel.actionGoToCreateLoyalty.value).isNotNull()
    }

    @Test
    fun should_have_a_storeSummary_when_loyaltyStore_exists() {
        // Given
        val store = Domain().store
        given(userProfile.getLoyaltyStore()).willReturn(store)
        val loyaltyState = createLoyaltyState(visitsInProgress = 2,
                                              minVisitsForBonus = 4,
                                              dateTime = ZonedDateTime.parse("2017-03-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                                              balance = 5010)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(now()), eq(true), eq(false), any())).willReturn(Single.just(loyaltyState))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount)
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refresh()

        // Then
        val storeSummary = viewModel.storeSummary.get()!!
        assertThat(storeSummary).isNotNull()

        storeSummary.onShowMoreDetails()
        assertThat(viewModel.actionGotoStoreSummary.getEventValue()).isEqualTo(store)
    }


    @Test
    fun should_try_and_reload_data_when_data_is_already_present_but_for_another_account() {
        // Given
        val loyaltyIdentifier1 = LoyaltyIdentifiers("number1", "firstname", "lastname", LocalDate.now())
        val loyaltyIdentifier2 = LoyaltyIdentifiers("number2", "firstname", "lastname", LocalDate.now())

        val account1 = mock<Account>().apply {
            given(this.firstName).willReturn("firstname")
            given(this.lastName).willReturn("lastname")
            given(this.loyaltyCard).willReturn(LoyaltyCard("number1", "store1"))
            given(this.birthDate).willReturn(loyaltyIdentifier1.birthDate)
        }
        val account2 = mock<Account>().apply {
            given(this.firstName).willReturn("firstname")
            given(this.lastName).willReturn("lastname")
            given(this.loyaltyCard).willReturn(LoyaltyCard("number2", "store2"))
            given(this.birthDate).willReturn(loyaltyIdentifier2.birthDate)
        }
        val loyaltyState1 = createLoyaltyState(loyaltyNumber = "number1")
        val loyaltyState2 = createLoyaltyState(loyaltyNumber = "number2")
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(
                account1, // First call
                account2 // Second call
        )


        given(loyaltyRepository.getLoyaltyInfos(eq(loyaltyIdentifier1), any(), any(), any(), any())).willReturn(Single.just(loyaltyState1))
        given(loyaltyRepository.getLoyaltyInfos(eq(loyaltyIdentifier2), any(), any(), any(), any())).willReturn(Single.just(loyaltyState2))

        // When 1
        viewModel.refresh()
        viewModel.refresh()

        // Then 2
        assertThat(viewModel.hasData.get()).isTrue()
        assertThat(viewModel.emptyState.get()).isNull()
        verify(loyaltyRepository, once()).getLoyaltyInfos(eq(loyaltyIdentifier1), any(now()), any(), eq(false), any())
        verify(loyaltyRepository, once()).getLoyaltyInfos(eq(loyaltyIdentifier2), any(now()), any(), eq(false), any())
    }

    /* *********************************************
     * Rules on showing/not showing fullscreen card
     * *********************************************/

    @Test
    fun should_not_show_fullscreen_card_when_user_has_no_card() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(false)
        val isLandscape = true

        // When
        val should = viewModel.shouldShowFullScreenCardOnCreate(isLandscape)

        // Then
        assertThat(should).isFalse()
    }

    @Test
    fun should_not_show_fullscreen_card_when_it_is_not_landscape_and_not_even_check_profile() {
        // Given
        val isLandscape = false

        // When
        val should = viewModel.shouldShowFullScreenCardOnCreate(isLandscape)

        // Then
        assertThat(should).isFalse()
        verifyZeroInteractions(userProfile)
    }

    @Test
    fun should_show_fullscreen_card_when_it_is_landscape_and_user_has_card() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(true)
        val isLandscape = true

        // When
        val should = viewModel.shouldShowFullScreenCardOnCreate(isLandscape)

        // Then
        assertThat(should).isTrue()
    }

    @Test
    fun should_not_reshow_fullscreen_when_screen_was_shown_on_portrait_then_back_to_landscape() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(true)
        val isLandscape = true

        // When
        viewModel.onClickMiniatureCard()
        assertThat(viewModel.actionShowFullScreenCard.value).isNotNull()
        val should = viewModel.shouldShowFullScreenCardOnCreate(isLandscape)

        // Then
        assertThat(should).isFalse()
    }

    @Test
    fun should_reshow_fullscreen_when_screen_was_shown_on_landscape_then_portrait_then_landscape_again() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(true)

        // When
        val should1 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = true)
        val should2 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = false)
        val should3 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = true)

        // Then
        assertThat(should1).isTrue()
        assertThat(should2).isFalse()
        assertThat(should3).isTrue()
    }

    @Test
    fun should_reshow_fullscreen_when_screen_was_shown_after_click() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(true)

        // When
        val should1 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = false)
        viewModel.onClickMiniatureCard()
        val should2 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = false)
        val should3 = viewModel.shouldShowFullScreenCardOnCreate(isLandscape = true)

        // Then
        assertThat(should1).isFalse()
        assertThat(should2).isFalse()
        assertThat(should3).isTrue()
    }

    /* ****************************************
     * Other rules (loyalty store, initialize, ...)
     * ****************************************/

    @Test
    fun should_async_load_loyalty_store_when_not_present_in_local_storage() {
        // Given
        val loyaltyIdentifiers = LoyaltyIdentifiers("12345", "firstname", "lastname", LocalDate.now())
        val account = onlineAccount.copy(
                loyaltyCard = LoyaltyCard("12345", null),
                firstName = "firstname",
                lastName = "lastname",
                birthDate = loyaltyIdentifiers.birthDate)

        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(account)
        given(userProfile.getLoyaltyStore()).willReturn(null)
        given(userSession.isSignedIn()).willReturn(true)
        val loyaltyState = LoyaltyState(
                LoyaltyState.Infos("12345", 2, 4, 1200, "storeId", now(), null, null, true, emptyList()),
                Status.OK
        )
        given(loyaltyRepository.getLoyaltyInfos(eq(loyaltyIdentifiers), any(), any(), any(), any())).willReturn(Single.just(loyaltyState))
        given(storeRepository.getStoreDetails(eq("storeId"), any())).willReturn(Single.just(store.copy()))

        // When
        viewModel.refresh()
        val storeSummary = viewModel.storeSummary.get()

        // Then
        assertThat(storeSummary).isNotNull()
    }

    @Test
    fun should_forceLoad_when_force_refresh_data() {
        // Given
        val account = onlineAccount.copy(loyaltyCard = LoyaltyCard("12345", null))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(account)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(now()), any(), eq(false), any())).willReturn(Single.just(createLoyaltyState()))
        given(userSession.isSignedIn()).willReturn(true)
        given(userSession.isSignedIn()).willReturn(true)


        // When
        viewModel.refreshData(force = true)

        // Then
        verify(loyaltyRepository).getLoyaltyInfos(any(), any(now()), eq(true), eq(false), any())
        assertThat(viewModel.hasData.get()).isTrue()
    }

    @Test
    fun should_reload_fresh_account_when_loyalty_is_pending() {
        // Given
        val account = onlineAccount.copy(loyaltyCard = null, isLoyaltyPending = true)
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(account)
        given(accountService.fetchAccount(eq(authProfile.accountId))).willReturn(Single.just(account))
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refreshData(force = false)

        // Then
        val emptyState = viewModel.emptyState.get()!!
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_pending_title)
        verify(accountService).fetchAccount(eq(authProfile.accountId)) // To make sure that data did not change meanwhile
    }

    @Test
    fun should_load_vouchers_when_loyalty_is_available() {
        // Given
        val loyaltyState = createLoyaltyState(reset = BalanceReset(1250, LocalDate.of(2018, 1, 5), LocalDate.of(2018, 1, 7)))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(onlineAccount)
        given(loyaltyRepository.getLoyaltyInfos(
                any(), any(), eq(false), eq(false), any())).willReturn(Single.just(loyaltyState))
        given(getUserVouchersInteractor.getUserVouchers()).willReturn(Single.just(DownloadableVouchers(emptyList(), emptyList(), emptyList(), emptyList())))
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refreshData(false)

        // Then
        verify(getUserVouchersInteractor).getUserVouchers()
    }

    /* *********************************************
     * Helpers
     * *********************************************/

    private fun createLoyaltyState(loyaltyNumber: String = "1234567890123456789",
                                   storeId: String = "12345",
                                   visitsInProgress: Int = 0,
                                   minVisitsForBonus: Int = 4,
                                   dateTime: ZonedDateTime = ZonedDateTime.now(),
                                   balance: Long = 374,
                                   reset: BalanceReset? = null): LoyaltyState {
        return LoyaltyState(infos = LoyaltyState.Infos(loyaltyNumber = loyaltyNumber,
                                                       visitsInProgress = visitsInProgress,
                                                       minVisitsForBonus = minVisitsForBonus,
                                                       balance = balance,
                                                       storeId = storeId,
                                                       dateTime = dateTime,
                                                       bonusSentence = "Encore 2 visites !!!",
                                                       balanceReset = reset,
                                                       operational = true,
                                                       stickersBalances = emptyList()),
                            status = LoyaltyState.Status.OK)
    }

    @Test
    fun should_display_stickers_banners() {
        // Given
        given(stickersUseCase.getOperationBanner()).willReturn(
                Single.just(Banner(
                    id = FID_STICKERS,
                    screen = "fid",
                    url = "banner.png",
                    target = "PYR",
                    startDate = null,
                    endDate = null)))

        val account = onlineAccount.copy(loyaltyCard = LoyaltyCard("12345", null))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(account)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(now()), any(), eq(false), any())).willReturn(Single.just(createLoyaltyState()))
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refresh()

        // Then
        assertEquals("${BuildConfig.CDN_URL}banner.png", viewModel.stickersBanner.get())
    }

    @Test
    fun should_go_to_specific_stickers_operation_when_click() {
        // Given
        given(stickersUseCase.getOperationBanner()).willReturn(
                Single.just(Banner(
                        id = FID_STICKERS,
                        screen = "fid",
                        url = "banner.png",
                        target = "PYR",
                        startDate = null,
                        endDate = null)))

        val account = onlineAccount.copy(loyaltyCard = LoyaltyCard("12345", null))
        given(userProfile.getAuthProfile()).willReturn(authProfile)
        given(userProfile.getAccount()).willReturn(account)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(now()), any(), eq(false), any())).willReturn(Single.just(createLoyaltyState()))
        given(userSession.isSignedIn()).willReturn(true)

        // When
        viewModel.refresh()

        viewModel.onClickStickersBanner(null)

        // Then
        assertEquals("PYR", viewModel.actionGoToStickersActivity.getEventValue())
    }
}

