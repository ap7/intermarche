package com.intermarche.moninter.tools.analytics.partner

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.tools.analytics.partner.PepsPartnerTrackingContextCollector.Companion.LAST_PAGE_KEY
import com.intermarche.moninter.tools.analytics.partner.PepsPartnerTrackingContextCollector.Companion.ORIGIN_TYPE_KEY
import com.intermarche.moninter.tools.analytics.partner.PepsPartnerTrackingContextCollector.Companion.PAGE_KEY
import com.intermarche.moninter.tools.analytics.partner.PepsPartnerTrackingContextCollector.Companion.PRODUCT_SW_KEY
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Purposes
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.times
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions
import java.util.UUID

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class PepsPartnerTrackingContextCollectorTest {

    private val pageIdFixture = "38400000-8cf0-11bd-b23e-10b96e4ef00d"
    private val pageIdFixture2 = "38400000-8cf0-11bd-b25e-10b96e4ef00d"

    private val testScope = TestScope()
    private val testDispatcher = StandardTestDispatcher(testScope.testScheduler)

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    private lateinit var closeable: AutoCloseable

    @Mock
    lateinit var consentManager: ConsentManager

    @Mock
    lateinit var uuidProvider: () -> UUID
    private lateinit var trackingContextCollector: PepsPartnerTrackingContextCollector
    private val userConsentStateFlow = MutableStateFlow(false)

    @Before
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        trackingContextCollector = PepsPartnerTrackingContextCollector(
            consentManager = consentManager,
            backgroundDispatcher = testDispatcher,
            coroutineScope = testScope,
            uuidProvider = uuidProvider,
        )

        given(uuidProvider.invoke()).willReturn(
            UUID.fromString(pageIdFixture),
            UUID.fromString(pageIdFixture2),
        )
        given(consentManager.observePurpose(Purposes.CREATE_CONTENT_PROFILE)).willReturn(
            userConsentStateFlow,
        )
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(uuidProvider)
        closeable.close()
    }

    @Test
    fun whenConsentManagerChangeShouldUpdateConsent() = runTest {
        // Given
        launch {
            userConsentStateFlow.update { false }
            delay(100L)
            userConsentStateFlow.update { true }
            delay(100L)
            userConsentStateFlow.update { false }
        }
        given(consentManager.observePurpose(Purposes.CREATE_CONTENT_PROFILE)).willReturn(
            userConsentStateFlow,
        )
        testScheduler.runCurrent()
        // WHEN
        trackingContextCollector.generateTrackingData()
        // THEN
        verify(uuidProvider, never()).invoke()

        // WHEN
        testScheduler.advanceTimeBy(110L)
        trackingContextCollector.generateTrackingData()
        // THEN
        verify(uuidProvider).invoke()

        // WHEN
        testScheduler.advanceUntilIdle()
        trackingContextCollector.generateTrackingData()
        // THEN
        verifyNoMoreInteractions(uuidProvider)
    }

    @Test
    fun shouldNotGenerateTrackingDataForNewPageWhenConsentDisabled() {
        // Given
        userConsentStateFlow.update { false }
        testScope.testScheduler.advanceUntilIdle()
        // WHEN
        trackingContextCollector.generateTrackingData()
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        assertThat(result.isEmpty())
        verifyNoInteractions(uuidProvider)
    }

    @Test
    fun shouldGenerateTrackingDataWithSwTagWhenPassed() {
        // Given
        val expectedTag = "swTag"
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        // WHEN
        trackingContextCollector.generateTrackingData(
            originType = OriginType.ListProduct,
            sponsorShipTag = expectedTag,
        )
        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        verify(uuidProvider).invoke()
        assertThat(result.isNotEmpty())
        assertThat(result.containsKey(PAGE_KEY))
        assertThat(result[PAGE_KEY]).isEqualTo(pageIdFixture)
        assertThat(result.containsKey(ORIGIN_TYPE_KEY))
        assertThat(result[ORIGIN_TYPE_KEY]).isEqualTo(OriginType.ListProduct.key)
        assertThat(result.containsKey(LAST_PAGE_KEY)).isFalse()
        assertThat(result.containsKey(PRODUCT_SW_KEY)).isTrue()
        assertThat(result[PRODUCT_SW_KEY]).isEqualTo(expectedTag)
    }

    @Test
    fun shouldDeleteOldTagWhenRecycle() {
        // Given
        val expectedTag = "swTag"
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        // WHEN
        trackingContextCollector.generateTrackingData(
            originType = OriginType.ListProduct,
            sponsorShipTag = expectedTag,
        )
        trackingContextCollector.recycle()

        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        verify(uuidProvider).invoke()
        assertThat(result.isEmpty())
    }

    @Test
    fun shouldSaveLastPageWhenRecycle() {
        // Given
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        // WHEN
        trackingContextCollector.generateTrackingData(
            originType = OriginType.ListProduct,
            sponsorShipTag = "tag",
        )
        trackingContextCollector.recycle()
        trackingContextCollector.generateTrackingData(originType = OriginType.Search)

        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        verify(uuidProvider, times(2)).invoke()
        assertThat(result.isNotEmpty())
        assertThat(result.containsKey(PAGE_KEY))
        assertThat(result[PAGE_KEY]).isEqualTo(pageIdFixture2)
        assertThat(result.containsKey(ORIGIN_TYPE_KEY))
        assertThat(result[ORIGIN_TYPE_KEY]).isEqualTo(OriginType.Search.key)
        assertThat(result.containsKey(LAST_PAGE_KEY)).isTrue()
        assertThat(result[LAST_PAGE_KEY]).isEqualTo(pageIdFixture)
        assertThat(result.containsKey(PRODUCT_SW_KEY)).isFalse()
    }

    @Test
    fun shouldGenerateTrackingDataForNewPageWhenConsentEnabled() {
        // Given
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        // WHEN
        trackingContextCollector.generateTrackingData(originType = OriginType.ListProduct)
        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        verify(uuidProvider).invoke()
        assertThat(result.isNotEmpty())
        assertThat(result.containsKey(PAGE_KEY))
        assertThat(result[PAGE_KEY]).isEqualTo(pageIdFixture)
        assertThat(result.containsKey(ORIGIN_TYPE_KEY))
        assertThat(result[ORIGIN_TYPE_KEY]).isEqualTo(OriginType.ListProduct.key)
        assertThat(result.containsKey(LAST_PAGE_KEY)).isFalse()
    }

    @Test
    fun shouldProvideLastOriginAndPageIdTrackingDataForNewPageWhenConsentEnabledAndOriginNull() {
        // Given
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        trackingContextCollector.generateTrackingData(originType = OriginType.Search)
        // WHEN
        trackingContextCollector.generateTrackingData(originType = null)
        // THEN
        val result = trackingContextCollector.retrieveTrackingValues()
        verify(uuidProvider, times(2)).invoke()
        assertThat(result.isNotEmpty())
        assertThat(result.containsKey(PAGE_KEY))
        assertThat(result[PAGE_KEY]).isEqualTo(pageIdFixture2)

        assertThat(result.containsKey(LAST_PAGE_KEY))
        assertThat(result[LAST_PAGE_KEY]).isEqualTo(pageIdFixture)

        assertThat(result.containsKey(ORIGIN_TYPE_KEY))
        assertThat(result[ORIGIN_TYPE_KEY]).isEqualTo(OriginType.Search.key)
    }

    @Test
    fun shouldRetrieveTrackingValuesWhenConsentEnabled() {
        // Given
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        trackingContextCollector.generateTrackingData(originType = OriginType.Search)
        verify(uuidProvider).invoke()

        // WHEN
        val result = trackingContextCollector.retrieveTrackingValues()
        // THEN
        assertThat(result.isNotEmpty())
    }

    @Test
    fun shouldNotRetrieveTrackingValuesWhenConsentDisabled() {
        // Given
        userConsentStateFlow.update { true }
        testScope.testScheduler.advanceUntilIdle()
        trackingContextCollector.generateTrackingData(originType = OriginType.Search)
        userConsentStateFlow.update { false }
        testScope.testScheduler.advanceUntilIdle()
        verify(uuidProvider).invoke()

        // WHEN
        val result = trackingContextCollector.retrieveTrackingValues()
        // THEN
        assertThat(result.isEmpty())
    }
}
