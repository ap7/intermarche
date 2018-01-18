package com.intermarche.moninter.ui.loyalty

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.loyalty.LoyaltyRepository
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.loyalty.LoyaltyState.BalanceReset
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel
import com.intermarche.moninter.ui.account.management.AppAuthConfig
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.now
import io.reactivex.Single
import io.reactivex.observers.TestObserver
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationService
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.CoreMatchers.notNullValue
import org.hamcrest.CoreMatchers.nullValue
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class LoyaltyViewModelTest {

    @Mock lateinit var loyaltyRepository: LoyaltyRepository
    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var authorizationService: AuthorizationService
    @Mock lateinit var currentState: AuthState
    lateinit var viewModel: LoyaltyViewModel
    private val context: Context = RuntimeEnvironment.application

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)

        val loyaltyCard = mock<LoyaltyCard>()
        BDDMockito.given(loyaltyCard.cardNumber).willReturn("1234567890")

        val account = mock<Account>()
        BDDMockito.given(account.firstName).willReturn("firstName")
        BDDMockito.given(account.lastName).willReturn("lastName")
        BDDMockito.given(account.loyaltyCard).willReturn(loyaltyCard)

        val userProfile = mock<UserProfile>()
        BDDMockito.given(userProfile.getAccount()).willReturn(account)

        viewModel = LoyaltyViewModel(loyaltyRepository, userProfile, AppAuthConfig(authStateManager, authorizationService))

        given(authStateManager.currentState).willReturn(currentState)
        given(currentState.needsTokenRefresh).willReturn(false)
    }

    @Test
    fun should_format_visits_title() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsTitle.toString() == context.getString(R.string.loyalty_visits_title, "Janvier")
        }

    }

    @Test
    fun should_format_loyalty_visits_0() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 0,
                               minVisitsForBonus = 4,
                               currentBonusRate = 2500)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsIcon == R.drawable.ic_cadis_0
                    && model.visits.visitsDescription == context.getString(R.string.loyalty_visits_description_0)
        }

    }

    @Test
    fun should_format_loyalty_visits_1() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 1,
                               minVisitsForBonus = 4,
                               currentBonusRate = 2500)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsIcon == R.drawable.ic_cadis_1
                    && model.visits.visitsDescription == context.getString(R.string.loyalty_visits_description_1, 25)
        }

    }

    @Test
    fun should_format_loyalty_visits_2() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 2,
                               minVisitsForBonus = 4,
                               currentBonusRate = 2500)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsIcon == R.drawable.ic_cadis_2
                    && model.visits.visitsDescription == context.getString(R.string.loyalty_visits_description_2, 25)
        }

    }

    @Test
    fun should_format_loyalty_visits_3() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 3,
                               minVisitsForBonus = 4,
                               currentBonusRate = 2500)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsIcon == R.drawable.ic_cadis_3
                    && model.visits.visitsDescription == context.getString(R.string.loyalty_visits_description_3, 25)
        }

    }

    @Test
    fun should_format_loyalty_visits_4() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 4,
                               minVisitsForBonus = 4,
                               currentBonusRate = 2500)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.visits.visitsIcon == R.drawable.ic_cadis_4
                    && model.visits.visitsDescription == context.getString(R.string.loyalty_visits_description_4, 25)
        }

    }

    @Test
    fun should_format_loyalty_bonus_nok() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 2,
                               minVisitsForBonus = 4,
                               dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                               currentBonusRate = 2500,
                               currentBonus = 420)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.bonus.bonusTitle.toString() == context.getString(R.string.loyalty_bonus_title_nok, "4,20 €")
                    && model.bonus.bonusIcon == R.drawable.ic_loyalty_bonus_gift
                    && model.bonus.bonusDescription == context.resources.getString(R.string.loyalty_bonus_description, 25, "Janvier")
        }

    }

    @Test
    fun should_format_loyalty_bonus_ok() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(visitsInProgress = 4,
                               minVisitsForBonus = 4,
                               dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                               currentBonusRate = 2500,
                               currentBonus = 420)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model ->
            model.bonus.bonusTitle.toString() == context.getString(R.string.loyalty_bonus_title_ok, "4,20 €")
                    && model.bonus.bonusIcon == R.drawable.ic_bonus_check
                    && model.bonus.bonusDescription == context.resources.getString(R.string.loyalty_bonus_description, 25, "Janvier")
        }

    }

    @Test
    fun should_format_loyalty_balance_value() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(balance = 420)
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now).subscribe(observer)
        observer.assertValue { model -> model.balance.value.toString() == "4,20 €" }
    }

    @Test
    fun should_format_loyalty_balance_timestamp() {
        val now = ZonedDateTime.now()
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any(now))).willReturn(Single.fromCallable {
            createLoyaltyState(dateTime = ZonedDateTime.parse("2017-01-01T11:59:59+01:00", DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        })

        val observer = TestObserver<LoyaltyViewModel.LoyaltyInfoModel>()
        viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now, ZONE_ID_PARIS).subscribe(observer)
        observer.assertValue { model ->
            model.balance.timeStamp.toString() == context.resources.getString(R.string.loyalty_balance_timestamp, "01/01/2017", "11h59")
        }
    }


    @Test
    fun should_map_reset_balance_when_reset_is_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = BalanceReset(1200, LocalDate.of(2018, 1, 5), LocalDate.of(2018, 1, 7)))
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        val infos = viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now(), ZONE_ID_PARIS).blockingGet()

        /* THEN */
        assertThat(infos.balance.resetSentence, notNullValue())
        assertThat(infos.balance.resetSentence.toString(), equalTo(context.getString(R.string.loyalty_reset_warn_sentence, "12,00 €", "07/01/2018", "05/01/2018")))
    }

    @Test
    fun should_map_reset_balance_with_US_locale_when_US_locale_is_provided() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = BalanceReset(1200, LocalDate.of(2018, 1, 5), LocalDate.of(2018, 1, 7)))
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        val infos = viewModel.observeLoyaltyInfos(context, Locale.US, now(), ZONE_ID_PARIS).blockingGet()

        /* THEN */
        assertThat(infos.balance.resetSentence, notNullValue())
        assertThat(infos.balance.resetSentence.toString(), equalTo(context.getString(R.string.loyalty_reset_warn_sentence, "EUR12.00", "07/01/2018", "05/01/2018")))
    }

    @Test
    fun should_set_reset_balance_to_null_when_reset_is_not_present() {
        /* GIVEN */
        val loyaltyState = createLoyaltyState(reset = null)
        BDDMockito.given(loyaltyRepository.getLoyaltyInfos(any(), any(), any(), any())).willReturn(Single.just(loyaltyState))

        /* WHEN */
        val infos = viewModel.observeLoyaltyInfos(context, Locale.FRANCE, now(), ZONE_ID_PARIS).blockingGet()

        /* THEN */
        assertThat(infos.balance.resetSentence, nullValue())
    }

    private fun createLoyaltyState(loyaltyNumber: String = "1234567890123456789",
                                   storeId: String = "12345",
                                   visitsInProgress: Int = 0,
                                   minVisitsForBonus: Int = 4,
                                   dateTime: ZonedDateTime = ZonedDateTime.now(),
                                   currentBonusRate: Int = 2500,
                                   currentBonus: Int = 420,
                                   balance: Long = 374,
                                   reset: BalanceReset? = null): LoyaltyState {
        return LoyaltyState(infos = LoyaltyState.Infos(loyaltyNumber = loyaltyNumber,
                                                       storeId = storeId,
                                                       visitsInProgress = visitsInProgress,
                                                       minVisitsForBonus = minVisitsForBonus,
                                                       dateTime = dateTime,
                                                       currentBonusRate = currentBonusRate,
                                                       currentBonus = currentBonus,
                                                       balance = balance,
                                                       balanceReset = reset),
                            status = LoyaltyState.Status.OK)
    }
}

