package com.intermarche.moninter.ui.account.management

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.network.order.OrdersPlacedApi
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson
import com.intermarche.moninter.data.network.order.OrdersPlacedResponse.OrderPlacedJson.TimeSlotJson
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.any
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class AccountOrdersViewModelTest {

    @Mock lateinit var resources: AndroidResources
    @Mock private lateinit var context: Context
    @Mock lateinit var userProfile: UserProfile
    @Mock private lateinit var ordersPlacedApi: OrdersPlacedApi
    lateinit var viewModel: AccountOrdersViewModel

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        resources = AndroidResources(RuntimeEnvironment.application)
        context = RuntimeEnvironment.application

        given(userProfile.getAuthProfile()).willReturn(AuthProfile("access_token", "account_id"))
    }


    @Test
    fun should_have_only_one_order_history() {
        val orders = mutableListOf<OrderPlacedJson>()
        orders.add(orderJson)
        given(ordersPlacedApi.ordersPlaced(any(), any(), any(), any(), any(), any()))
                .willAnswer { Single.just(OrdersPlacedResponse(orders)) }
        viewModel = AccountOrdersViewModel(resources, context, userProfile, ordersPlacedApi)

        assertThat(viewModel.ordersViewModel).hasSize(2)

        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_orders_history)
    }

    @Test
    fun should_have_only_one_ongoing_order() {
        val orders = mutableListOf<OrderPlacedJson>()
        orders.add(orderJson.copy(orderStatus = "PREPAREE"))
        given(ordersPlacedApi.ordersPlaced(any(), any(), any(), any(), any(), any()))
                .willAnswer { Single.just(OrdersPlacedResponse(orders)) }
        viewModel = AccountOrdersViewModel(resources, context, userProfile, ordersPlacedApi)

        assertThat(viewModel.ordersViewModel).hasSize(2)
        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_orders_ongoing)
    }

    @Test
    fun should_have_history_and_ongoing_orders() {
        val orders = mutableListOf<OrderPlacedJson>()
        orders.add(orderJson.copy(orderStatus = "PREPAREE"))
        orders.add(orderJson.copy(orderStatus = "PREPAREE"))
        orders.add(orderJson.copy(orderStatus = "LIVREE"))

        given(ordersPlacedApi.ordersPlaced(any(), any(), any(), any(), any(), any()))
                .willAnswer { Single.just(OrdersPlacedResponse(orders)) }
        viewModel = AccountOrdersViewModel(resources, context, userProfile, ordersPlacedApi)

        assertThat(viewModel.ordersViewModel).hasSize(5)
        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title).isEqualTo(R.string.account_orders_ongoing)
        assertThat((viewModel.ordersViewModel[1] as AccountOrderViewModel).orderStatus).isEqualTo("Préparée")
        assertThat((viewModel.ordersViewModel[2] as AccountOrderViewModel).orderStatus).isEqualTo("Préparée")

        assertThat(viewModel.ordersViewModel[3]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[3] as ListHeaderViewModel).title).isEqualTo(R.string.account_orders_history)
        assertThat((viewModel.ordersViewModel[4] as AccountOrderViewModel).orderStatus).isEqualTo("Livrée")

        assertThat(viewModel.emptyStateViewModel.get()).isNull()

    }

    @Test
    fun should_have_no_order_history() {
        val orders = mutableListOf<OrderPlacedJson>()

        given(ordersPlacedApi.ordersPlaced(any(), any(), any(), any(), any(), any()))
                .willAnswer { Single.just(OrdersPlacedResponse(orders)) }
        viewModel = AccountOrdersViewModel(resources, context, userProfile, ordersPlacedApi)

        assertThat(viewModel.ordersViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get()).isNotNull()
    }

    private val orderJson = OrderPlacedJson(
            orderNumber = "orderNumber",
            storeName = "a_store_name",
            deliveryMethod = "DRIVE",
            orderStatus = "LIVREE",
            creationDateTime = ZonedDateTime.of(2017, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),// ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 9, 30), ZONE_ID_PARIS),
            itemCount = 3,
            pickupTimeSlot = TimeSlotJson(date = "2018-03-09", start = "18:00", end = "20:00"),
            deliveryDateTime = ZonedDateTime.of(LocalDateTime.of(2017, 3, 1, 9, 30), ZONE_ID_PARIS),
            paymentType = "BORNE",
            paymentMethod = "CHEQUE",
            totalPayable = 35.5,
            isCancelable = false,
            items = listOf(),
            currency = "EUR")

}