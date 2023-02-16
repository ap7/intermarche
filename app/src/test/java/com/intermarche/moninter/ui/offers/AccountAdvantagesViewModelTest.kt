package com.intermarche.moninter.ui.offers

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountAdvantagesUseCase
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.domain.offers.CustomOffer
import com.intermarche.moninter.domain.offers.CustomOfferResponse
import com.intermarche.moninter.domain.offers.CustomOffersUseCase
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.stickers.StickersUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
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
    private lateinit var offersUsecase: CustomOffersUseCase

    @Mock
    private lateinit var remoteUsecase: RemoteParamsUseCase

    @Mock
    private lateinit var stickersUsecase: StickersUseCase

    @Mock
    private lateinit var account: Account

    @Mock
    private lateinit var loyaltyCard: Account.LoyaltyCard

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    @Mock
    private lateinit var offerResponse: CustomOfferResponse

    @Mock
    private lateinit var offer: CustomOffer

    private val testDispatcher = TestCoroutineDispatcher()

    private lateinit var viewModel: AccountAdvantagesViewModel

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)

        given(
            sharedPreferences.getBoolean(
                eq(FeatureFlippingConfig.getOffresPersonnaliseesId()),
                any()
            )
        ).willReturn(true)
    }

    private suspend fun prepareUsecase() {
        val accountId = "id"
        val cardNumber = "cardNumber"

        // Given
        viewModel = AccountAdvantagesViewModel(
            useCase,
            offersUsecase,
            remoteUsecase,
            stickersUsecase,
            testDispatcher
        )
        given(offersUsecase.getAccountID()).willReturn(accountId)
        given(account.loyaltyCard).willReturn(loyaltyCard)
        given(loyaltyCard.cardNumber).willReturn(cardNumber)
        given(offersUsecase.getCustomOffers(accountId, cardNumber)).willReturn(
            Result.success(offerResponse)
        )
    }

    @Test
    fun should_hide_custom_offers_tile() {
        runTest(testDispatcher) {
            // Given
            prepareUsecase()
            given(offerResponse.offersTotalNumber).willReturn(0)
            given(offerResponse.offers).willReturn(emptyList())

            // When
            viewModel.getCustomOffers(LoyaltyStatus.Card(account))

            // Then
            Truth.assertThat(viewModel.hasCustomOffers).isFalse()
        }
    }

    @Test
    fun should_show_custom_offers_tile() {
        runTest(testDispatcher) {
            // Given
            prepareUsecase()
            given(offerResponse.offersTotalNumber).willReturn(1)
            given(offerResponse.offers).willReturn(listOf(offer))
            given(offer.numberOfRemainingOffers).willReturn(1)
            given(offer.maxUsesReachedDate).willReturn(null)

            // When
            viewModel.getCustomOffers(LoyaltyStatus.Card(account))

            // Then
            Truth.assertThat(viewModel.hasCustomOffers).isTrue()
        }
    }

    @Test
    fun should_store_custom_offers_nb() {
        runTest(testDispatcher) {
            // Given
            prepareUsecase()
            given(offerResponse.offersTotalNumber).willReturn(5)
            given(offerResponse.offers).willReturn(emptyList())

            // When
            viewModel.getCustomOffers(LoyaltyStatus.Card(account))

            // Then
            Assert.assertEquals(5, viewModel.tilesDataHolder.customOffers?.nbOffers)
        }
    }
}
