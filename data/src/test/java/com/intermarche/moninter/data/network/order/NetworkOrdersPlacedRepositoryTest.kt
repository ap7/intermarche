package com.intermarche.moninter.data.network.order

import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations


class NetworkOrdersPlacedRepositoryTest {

    private lateinit var ordersPlacedRepository: NetworkOrdersPlacedRepository

    @Mock private lateinit var ordersPlacedApi: OrdersPlacedApi

    private lateinit var data: Data

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        data = Data()
        ordersPlacedRepository = NetworkOrdersPlacedRepository(ordersPlacedApi)
        given(ordersPlacedApi.ordersPlaced(any(), any(), any(), any(), any(), any(), any(), any())).willAnswer { Single.create<OrdersPlacedResponse> { it.onSuccess(data.json.response) } }
    }

    @Test
    fun should_observe_orders_placed_and_complete() {
        //when
        ordersPlacedRepository.placedOrders("accountId",
                                            withOnGoing = true,
                                            withFulfilled = true,
                                            withBillingAddress = true,
                                            withProductDetails = false,
                                            resultCount = 10,
                                            storeId = "").test()
                //then
                .assertComplete()
                .assertNoErrors()
    }

    @Test
    fun should_map_response_to_orders() {
        //when
        ordersPlacedRepository.placedOrders("accountId",
                                            withOnGoing = true,
                                            withFulfilled = true,
                                            withBillingAddress = true,
                                            withProductDetails = false,
                                            resultCount = 10,
                                            storeId = "").test()
                //then
                .assertValue { it[0] == data.domain.orders[0] }
                .assertValue { it[1] == data.domain.orders[1] }
                .assertValue { it[2] == data.domain.orders[2] }
    }
}