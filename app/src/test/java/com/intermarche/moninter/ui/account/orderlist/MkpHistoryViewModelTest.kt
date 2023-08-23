package com.intermarche.moninter.ui.account.orderlist

import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.order.OrderPlacedPageResult
import com.intermarche.moninter.domain.order.OrderPlacedV2MinimInfo
import com.intermarche.moninter.domain.order.OrderStatus
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryOrderSegmentUIData
import com.intermarche.moninter.ui.account.ordersList.v2.mkp.MkpHistoryViewModel
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import kotlinx.coroutines.test.TestCoroutineDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class MkpHistoryViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var useCase: OrderPlacedPageUseCase

    private lateinit var viewModel: MkpHistoryViewModel

    private val emptyResult = OrderPlacedPageResult(0, 1, 2, "", emptyList())

    private val order = OrderPlacedV2MinimInfo("", OrderStatus.CANCELED)
    private val result = OrderPlacedPageResult(
        3,
        1,
        2,
        "",
        listOf(order, order),
    )

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun should_return_no_mkp_results() {
        // Given
        given(useCase.getNextPage(1)).willReturn(Single.just(emptyResult))
        viewModel = MkpHistoryViewModel(useCase, testDispatcher)

        // When
        viewModel.getMkpOrders()

        // Then
        assertEquals(
            viewModel.ordersHistory.value.currentPage,
            1,
        )
        val stateOrders = viewModel.ordersHistory.value.listOrders
        assertTrue(stateOrders.success)
        assertTrue(
            (stateOrders as State.Success<List<MkpHistoryOrderSegmentUIData>>).data.isEmpty(),
        )
    }

    @Test
    fun should_not_call_more_after_empty_result() {
        // Given
        given(useCase.getNextPage(1)).willReturn(Single.just(emptyResult))
        viewModel = MkpHistoryViewModel(useCase, testDispatcher)

        // When
        viewModel.getMkpOrders()
        viewModel.getMkpOrders()

        // Then
        Mockito.verify(useCase, once()).getNextPage(1)
        Mockito.verify(useCase, never()).getNextPage(2)
    }

    @Test
    fun should_fetch_orders() {
        // Given
        given(useCase.getNextPage(1)).willReturn(Single.just(result))
        given(useCase.getNextPage(1)).willReturn(Single.just(result))
        viewModel = MkpHistoryViewModel(useCase, testDispatcher)

        // When
        viewModel.getMkpOrders()

        // Then
        val stateOrders = viewModel.ordersHistory.value.listOrders
        (stateOrders as? State.Success<List<MkpHistoryOrderSegmentUIData>>)?.data?.let {
            assertTrue(it.size == 1)
        } ?: kotlin.run {
            fail()
        }
    }
}
