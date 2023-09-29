package com.intermarche.moninter.ui.offers

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.management.AdvantageTileTypeUI
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import io.reactivex.Single
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.willReturn
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountAdvantagesViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var useCase: AccountAdvantagesUseCase

    @Mock
    private lateinit var remoteUsecase: RemoteParamsUseCase

    @Mock
    private lateinit var account: Account

    @Mock
    private lateinit var loyaltyCard: LoyaltyStatus.Card

    private val loyaltyPro: LoyaltyStatus.Pro = LoyaltyStatus.Pro

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    private val testDispatcher = TestCoroutineDispatcher()

    private lateinit var viewModel: AccountAdvantagesViewModel

    private val baseBenefitsJson = BenefitsAdvantages(0, 0.0, 0.0, false, false, false, false)

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)
    }

    @Test
    fun should_show_stickers() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardVignettesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        operationSticker = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.STICKERS),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_stickers_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardVignettesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        operationSticker = false,
                    ),
                ),
            )
            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.STICKERS),
            ).isFalse()
        }
    }

    @Test
    fun should_show_default_stickers_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardVignettesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.STICKERS),
            ).isFalse()
        }
    }

    @Test
    fun should_hide_stickers_ff() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardVignettesId()),
                    any(),
                ),
            ).willReturn { false }
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        operationSticker = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.STICKERS),
            ).isFalse()
        }
    }

    @Test
    fun should_show_challenges() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getEvouchersId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getLoyaltyStatus(any())).willReturn(Single.just(loyaltyCard))
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.EVOUCHERS),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_pro_challenges() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getWinningChallengesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getLoyaltyStatus(any())).willReturn(Single.just(loyaltyPro))
            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.EVOUCHERS),
            ).isFalse()
        }
    }

    @Test
    fun should_hide_challenges_ff() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.EVOUCHERS),
            ).isFalse()
        }
    }

    @Test
    fun should_show_community() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardCommunautesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.COMMUNITIES),
            ).isFalse()
        }
    }

    @Test
    fun should_show_community_card() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardCommunautesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getLoyaltyStatus(any())).willReturn(Single.just(loyaltyCard))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.COMMUNITIES),
            ).isTrue()
        }
    }

    @Test
    fun should_show_community_budget() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCommunautePetitsBudgetsId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.COMMUNITY_BUDGET),
            ).isFalse()
        }
    }

    @Test
    fun should_show_community_budget_card() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCommunautePetitsBudgetsId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getLoyaltyStatus(any())).willReturn(Single.just(loyaltyCard))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.COMMUNITY_BUDGET),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_community_ff() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardCommunautesId()),
                    any(),
                ),
            ).willReturn { false }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.COMMUNITIES),
            ).isFalse()
        }
    }

    @Test
    fun should_show_vouchers() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        voucher = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.VOUCHERS),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_vouchers_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        discountCodes = false,
                    ),
                ),
            )
            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.VOUCHERS),
            ).isFalse()
        }
    }

    @Test
    fun should_show_discount() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        discountCodes = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.DISCOUNT_CODES),
            ).isTrue()
        }
    }

    @Test
    fun should_show_default_discount() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.DISCOUNT_CODES),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_discount_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        discountCodes = false,
                    ),
                ),
            )
            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.DISCOUNT_CODES),
            ).isFalse()
        }
    }

    @Test
    fun should_show_default_discount_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.DISCOUNT_CODES),
            ).isTrue()
        }
    }

    @Test
    fun should_show_offers() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardMesOffresPersonnaliseesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        personalizedOffers = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.CUSTOM_OFFERS),
            ).isTrue()
        }
    }

    @Test
    fun should_hide_offers_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardMesOffresPersonnaliseesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        personalizedOffers = false,
                    ),
                ),
            )

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.CUSTOM_OFFERS),
            ).isFalse()
        }
    }

    @Test
    fun should_show_default_offers_api() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardMesOffresPersonnaliseesId()),
                    any(),
                ),
            ).willReturn { true }
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.CUSTOM_OFFERS),
            ).isFalse()
        }
    }

    @Test
    fun should_hide_offers_ff() {
        runTest(testDispatcher) {
            // Given
            viewModel = AccountAdvantagesViewModel(useCase, remoteUsecase, "", null, testDispatcher)
            com.intermarche.moninter.utils.given(
                sharedPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getCardMesOffresPersonnaliseesId()),
                    any(),
                ),
            ).willReturn { false }
            given(useCase.getBenefits()).willReturn(
                Result.success(
                    baseBenefitsJson.copy(
                        personalizedOffers = true,
                    ),
                ),
            )
            given(useCase.getStoreVoucher()).willReturn(Result.failure(Throwable("No coupons")))

            // When
            viewModel.prepareAccountAdvantagesInfos()

            // Then
            Truth.assertThat(
                viewModel.advantageUiState.value.listAdvantagesTiles.contains(AdvantageTileTypeUI.CUSTOM_OFFERS),
            ).isFalse()
        }
    }
}
