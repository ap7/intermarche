package com.intermarche.moninter.data.network.order

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.order.entity.CancelMkpItemRequest
import com.intermarche.moninter.data.network.order.entity.CancelMkpOrderRequest
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.Response

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class PagedOrderPlacedRepositoryImplTest {

    private val itemFixture by lazy {
        Item(
            id = "1",
            itemParentId = "",
            quantity = 5,
            initialPrice = 1.0,
            price = 5.0,
            status = "status",
            amount = 10.0,
            label = "label",
            brandName = null,
            picture = null,
        )
    }

    private val expectedRequestItem = CancelMkpItemRequest(id = "1", price = 5.0, quantity = 5)

    @Mock
    private lateinit var ordersPlacedApi: OrdersPlacedApi

    private lateinit var repository: PagedOrderPlacedRepositoryImpl

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setUp() {
        repository = PagedOrderPlacedRepositoryImpl(ordersPlacedApi, mock(), "days")
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(ordersPlacedApi)
    }

    @Test
    fun testCancelMkpOrderShouldSuccess() = runTest {
        given(ordersPlacedApi.cancelMkpOrder(any(), any(), any())).willReturn(
            Response.success(Unit),
        )

        val expectedRequest = CancelMkpOrderRequest(listOf(expectedRequestItem))
        val result = repository.cancelMkpOrder(
            customerId = "customerId",
            subOrderId = "OrderId",
            items = listOf(itemFixture),
        )
        verify(ordersPlacedApi).cancelMkpOrder(
            accountId = "customerId",
            subOrderId = "OrderId",
            request = expectedRequest,
        )
        Truth.assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun testCancelMkpOrderWhenApiErrorShouldReturnError() = runTest {
        given(ordersPlacedApi.cancelMkpOrder(any(), any(), any())).willThrow(
            NullPointerException(),
        )

        val expectedRequest = CancelMkpOrderRequest(listOf(expectedRequestItem))
        val result = repository.cancelMkpOrder(
            customerId = "customerId",
            subOrderId = "OrderId",
            items = listOf(itemFixture),
        )
        verify(ordersPlacedApi).cancelMkpOrder(
            accountId = "customerId",
            subOrderId = "OrderId",
            request = expectedRequest,
        )
        Truth.assertThat(result.isFailure).isTrue()
        Truth.assertThat(result.exceptionOrNull()).isInstanceOf(UnexpectedException::class.java)
        Truth.assertThat(result.exceptionOrNull()?.cause)
            .isInstanceOf(java.lang.NullPointerException::class.java)
    }
}
