package com.intermarche.moninter.domain.account

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Data.orderPlacedPageResultFixture
import com.intermarche.moninter.domain.account.Data.orderPlacedV2CreatedFixture
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.cart.CatalogType.MKP
import com.intermarche.moninter.domain.order.PagedOrderPlacedRepository
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner

@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class OrderPlacedPageUseCaseTest {

    companion object {
        private const val ACCESS_TOKEN = "token"
        private const val ACCOUNT_ID = "accountId"
        private const val SUBORDER_ID = "subOrderId"
        private const val DAYS = "DAYS"
    }

    @Mock
    private lateinit var pagedOrderPlacedRepository: PagedOrderPlacedRepository

    @Mock
    private lateinit var userProfile: UserProfile

    @InjectMocks
    private lateinit var useCase: OrderPlacedPageUseCase
    private lateinit var closeable: AutoCloseable

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        given(userProfile.getAuthProfile()).willReturn(
            AuthProfile(ACCESS_TOKEN, ACCOUNT_ID)
        )
        given(
            pagedOrderPlacedRepository.getNextPage(
                accountId = any(),
                nextPage = any(),
                size = any(),
                catalogTypes = any(),
                orderStatus = any()
            )
        ).willReturn(
            Single.just(orderPlacedPageResultFixture)
        )
        given(
            pagedOrderPlacedRepository.getOrderInfos(
                customerID = ACCOUNT_ID,
                subOrderId = SUBORDER_ID,
                days = DAYS
            )
        ).willReturn(Single.just(orderPlacedV2CreatedFixture))
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(pagedOrderPlacedRepository, userProfile)
        closeable.close()
    }

    @Test
    fun testGetNextPageWhenLoggedOutShouldReturnNoAccountFound() {
        given(userProfile.getAuthProfile()?.accountId).willReturn(null)

        val testObserver = useCase.getNextPage(1, 10, listOf(MKP)).test()
        verify(pagedOrderPlacedRepository, never()).getNextPage(
            accountId = any(),
            nextPage = any(),
            size = any(),
            catalogTypes = any(),
            orderStatus = any()
        )

        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertError(NoAccountFound::class.java)
    }

    @Test
    fun testGetNextPageWhenRepositoryErrorShouldReturnError() {
        given(pagedOrderPlacedRepository.getNextPage(any(), any(), any(), any(), any())).willReturn(
            Single.error(IllegalStateException())
        )

        val testObserver = useCase.getNextPage(1, 10, listOf(MKP)).test()
        verify(pagedOrderPlacedRepository).getNextPage(
            accountId = ACCOUNT_ID,
            nextPage = 1,
            size = 10,
            catalogTypes = listOf(MKP),
            orderStatus = null
        )

        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertError(IllegalStateException::class.java)
    }

    @Test
    fun testGetNextPageWhenRepositorySuccessShouldReturnData() {

        val testObserver = useCase.getNextPage(1, 10, listOf(MKP)).test()
        verify(pagedOrderPlacedRepository).getNextPage(
            accountId = ACCOUNT_ID,
            nextPage = 1,
            size = 10,
            catalogTypes = listOf(MKP),
            orderStatus = null
        )

        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertNoErrors().assertComplete()
            .assertValue(orderPlacedPageResultFixture)
    }

    @Test
    fun testGetOrderMkpDetailsWhenLoggedOutShouldReturnNoAccountFound() {
        given(userProfile.getAuthProfile()?.accountId).willReturn(null)

        val testObserver = useCase.getOrderMkpDetails(SUBORDER_ID, DAYS).test()
        verifyNoInteractions(pagedOrderPlacedRepository)
        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertError(NoAccountFound::class.java)
    }

    @Test
    fun testGetOrderMkpDetailsWhenRepositoryErrorShouldReturnError() {
        given(pagedOrderPlacedRepository.getOrderInfos(any(), any(), any())).willReturn(
            Single.error(IllegalStateException())
        )

        val testObserver = useCase.getOrderMkpDetails(SUBORDER_ID, DAYS).test()
        verify(pagedOrderPlacedRepository).getOrderInfos(
            customerID = ACCOUNT_ID,
            subOrderId = SUBORDER_ID,
            days = DAYS
        )

        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertError(IllegalStateException::class.java)
    }

    @Test
    fun testGetOrderMkpDetailsWhenRepositorySuccessShouldReturnData() {

        val testObserver = useCase.getOrderMkpDetails(SUBORDER_ID, DAYS).test()
        verify(pagedOrderPlacedRepository).getOrderInfos(
            customerID = ACCOUNT_ID,
            subOrderId = SUBORDER_ID,
            days = DAYS
        )

        verify(userProfile).getAuthProfile()
        testObserver.assertSubscribed().assertNoErrors().assertComplete()
            .assertValue(orderPlacedV2CreatedFixture)
    }

    @Test
    fun testCancelMkpOrderSuccess() = runTest {
        given(
            pagedOrderPlacedRepository.cancelMkpOrder(
                any(),
                any(),
                any()
            )
        ).willReturn(Result.success(Unit))
        Truth.assertThat(useCase.cancelMkpOrder(orderPlacedV2CreatedFixture).isSuccess).isTrue()
        verify(pagedOrderPlacedRepository).cancelMkpOrder(
            customerId = ACCOUNT_ID,
            subOrderId = orderPlacedV2CreatedFixture.id,
            items = orderPlacedV2CreatedFixture.items
        )
        verify(userProfile).getAuthProfile()
    }

    @Test
    fun testCancelMkpOrderFail() = runTest {
        given(
            pagedOrderPlacedRepository.cancelMkpOrder(
                any(),
                any(),
                any()
            )
        ).willReturn(Result.failure(NetworkUnavailableException("Message")))
        val result = useCase.cancelMkpOrder(orderPlacedV2CreatedFixture)
        Truth.assertThat(result.isFailure).isTrue()
        Truth.assertThat(result.exceptionOrNull())
            .isInstanceOf(NetworkUnavailableException::class.java)
        verify(pagedOrderPlacedRepository).cancelMkpOrder(
            customerId = ACCOUNT_ID,
            subOrderId = orderPlacedV2CreatedFixture.id,
            items = orderPlacedV2CreatedFixture.items
        )
        verify(userProfile).getAuthProfile()
    }
}
