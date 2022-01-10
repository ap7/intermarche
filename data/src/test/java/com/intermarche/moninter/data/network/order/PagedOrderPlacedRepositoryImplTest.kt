package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.data.network.order.entity.CancelMkpItemRequest
import com.intermarche.moninter.data.network.order.entity.CancelMkpOrderRequest
import com.intermarche.moninter.domain.order.OrderPlacedV2Created.Item
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner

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
            picture = null
        )
    }

    private val expectedRequestItem = CancelMkpItemRequest(id = "1", price = 5.0, quantity = 5)

    @Mock
    private lateinit var ordersPlacedApi: OrdersPlacedApi

    private lateinit var repository: PagedOrderPlacedRepositoryImpl

    @Before
    fun setUp() {
        repository = PagedOrderPlacedRepositoryImpl(ordersPlacedApi, "days")
        given(
            ordersPlacedApi.cancelMkpOrder(
                any(),
                any(),
                any()
            )
        ).willReturn(Completable.complete())
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(ordersPlacedApi)
    }

    @Test
    fun testCancelMkpOrderShouldComplete() {
        val expectedRequest = CancelMkpOrderRequest(listOf(expectedRequestItem))
        val testObserver = repository.cancelMkpOrder(
            customerId = "customerId",
            subOrderId = "OrderId",
            items = listOf(itemFixture)
        ).test()

        verify(ordersPlacedApi).cancelMkpOrder(
            accountId = "customerId",
            subOrderId = "OrderId",
            request = expectedRequest
        )
        testObserver.assertSubscribed().assertComplete()
    }

    @Test
    fun testCancelMkpOrderWhenApiErrorShouldReturnError() {

        given(ordersPlacedApi.cancelMkpOrder(any(), any(), any())).willReturn(
            Completable.error(NullPointerException())
        )

        val expectedRequest = CancelMkpOrderRequest(listOf(expectedRequestItem))
        val testObserver = repository.cancelMkpOrder(
            customerId = "customerId",
            subOrderId = "OrderId",
            items = listOf(itemFixture)
        ).test()

        verify(ordersPlacedApi).cancelMkpOrder(
            accountId = "customerId",
            subOrderId = "OrderId",
            request = expectedRequest
        )
        testObserver.assertSubscribed().assertError { it is NullPointerException }
    }
}
