package com.intermarche.moninter.ui.loyalty

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.domain.loyalty.currentAdvantagePercent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.onlineAccount
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.Listener
import com.intermarche.moninter.ui.store.Data.Domain
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

@RunWith(MockitoJUnitRunner::class)
class LoyaltyViewModelTest {

    @Mock lateinit var loyaltyRepository: LoyaltyRepository
    @Mock lateinit var userProfile: UserProfile
    lateinit var viewModel: LoyaltyViewModel

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        Locale.setDefault(Locale.FRANCE)

        val loyaltyCard = mock<LoyaltyCard>()
        given(loyaltyCard.cardNumber).willReturn("1234567890")

        val account = mock<Account>()
        given(account.firstName).willReturn("firstName")
        given(account.lastName).willReturn("lastName")
        given(account.loyaltyCard).willReturn(loyaltyCard)
        given(userProfile.getAccount()).willReturn(account)

        viewModel = LoyaltyViewModel(loyaltyRepository, userProfile)
    }

    @Test
    fun should_get_an_empty_state_when_service_call_failed() {
        // Given
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.error(RuntimeException("Test error !")))

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
    }

    @Test
    fun should_format_loyalty_bonus() {
        val now = ZonedDateTime.now()
        val loyaltyState = createLoyaltyState(visitsInProgress = 2,
                                              minVisitsForBonus = 4,
                                              dateTime = ZonedDateTime.of(2017, 3, 1, 11, 59, 0, 0, ZoneId.systemDefault()),
                                              balance = 5010)
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.just(loyaltyState))

        viewModel.refreshData()

        assertThat(viewModel.nbVisits.get()).isEqualTo(2)
        assertThat(viewModel.updateDate.get()).isEqualTo("01/03/2017")
        assertThat(viewModel.updateTime.get()).isEqualTo("11h59")
        assertThat(viewModel.loyaltyDiscountPercent.get()).isEqualTo(loyaltyState.infos!!.currentAdvantagePercent)
        assertThat(viewModel.balance.get()).isEqualTo("50,10 €")
        assertThat(viewModel.reset.get()).isNull()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_map_reset_balance_when_reset_is_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = BalanceReset(1250, LocalDate.of(2018, 1, 5), LocalDate.of(2018, 1, 7)))
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        viewModel.refreshData()

        /* THEN */
        val reset = viewModel.reset.get()
        assertThat(reset).isNotNull()
        assertThat(reset.balance).isEqualTo("12,50 €")
        assertThat(reset.updateDate).isEqualTo("05/01/2018")
        assertThat(reset.ceilingDate).isEqualTo("07/01/2018")
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_set_reset_balance_to_null_when_reset_is_not_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = null)
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        viewModel.refreshData()

        /* THEN */
        assertThat(viewModel.reset.get()).isNull()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_show_pro_empty_state_when_account_is_pro() {
        // Given
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(isPro = true))
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_pro_not_available)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_pro_not_available_explanation)
    }

    @Test
    fun should_show_fidInProgress_empty_state_when_fidelity_is_pending() {
        // Given
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(isLoyaltyPending = true))

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_pending_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_pending_msg)
    }

    @Test
    fun should_show_create_emptyState_when_fidelity_is_absent() {
        // Given
        given(userProfile.getAccount()).willReturn(onlineAccount.copy(loyaltyCard = null))
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.refreshData()

        // Then
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState.titleRes).isEqualTo(R.string.loyalty_setup_title)
        assertThat(emptyState.infoRes).isEqualTo(R.string.loyalty_setup_text)
        assertThat(emptyState.actions).hasSize(2)

        verify(listener, never()).onLinkLoyalty()
        emptyState.actions[0].onClick()
        verify(listener, once()).onLinkLoyalty()

        verify(listener, never()).onCreateLoyalty()
        emptyState.actions[1].onClick()
        verify(listener, once()).onCreateLoyalty()

        verifyNoMoreInteractions(listener)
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
        given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now()))).willReturn(Single.just(loyaltyState))
        val listener = mock<Listener>()
        viewModel.listener = listener

        // When
        viewModel.refreshData()

        // Then
        val storeSummary = viewModel.storeSummary.get()
        assertThat(storeSummary).isNotNull()

        storeSummary.onShowMoreDetails()
        verify(listener).onGotoStoreSummary(eq(store))
    }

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
                                                       balanceReset = reset),
                            status = LoyaltyState.Status.OK)
    }
}

