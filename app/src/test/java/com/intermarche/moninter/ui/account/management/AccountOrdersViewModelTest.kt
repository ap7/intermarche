package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.order.Data
import com.intermarche.moninter.ui.shared.viewmodel.ListHeaderViewModel
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.mock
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

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountOrdersViewModelTest {

    @Mock
    lateinit var resources: AndroidResources

    @Mock
    private lateinit var context: Context

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    private lateinit var ordersPlacedRepository: OrdersPlacedRepository

    @Mock
    private lateinit var userLocalStoreRepository: UserLocalStoreRepository
    lateinit var viewModel: AccountOrdersViewModel
    private val order = Data().domain.orders[0]

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        val wordingRepository = mock<WordingRepository>()
        WordingServiceImp.wordingRepository = wordingRepository
        resources = AndroidResources(RuntimeEnvironment.application)
        context = RuntimeEnvironment.application

        given(userProfile.getAuthProfile())
            .willReturn(AuthProfile("access_token", "account_id"))
    }

    @Test
    fun should_have_only_one_order_history() {
        given(
            ordersPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willAnswer { Single.just(listOf(order.copy(status = Status.DELIVERED))) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            userProfile,
            ordersPlacedRepository,
            userLocalStoreRepository,
            mock()
        )
        viewModel.refresh()
        assertThat(viewModel.ordersViewModel).hasSize(2)

        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_history)
    }

    @Test
    fun should_have_only_one_ongoing_order() {
        given(
            ordersPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willAnswer { Single.just(listOf(order.copy(status = Status.READY))) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            userProfile,
            ordersPlacedRepository,
            userLocalStoreRepository,
            mock()
        )
        viewModel.refresh()
        assertThat(viewModel.ordersViewModel).hasSize(2)
        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_ongoing)
    }

    @Test
    fun should_have_history_and_ongoing_orders() {
        val orders = mutableListOf<OrderPlaced>()
        orders.add(order.copy(status = Status.READY))
        orders.add(order.copy(status = Status.READY))
        orders.add(order.copy(status = Status.DELIVERED))

        given(
            ordersPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willAnswer { Single.just(orders) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            userProfile,
            ordersPlacedRepository,
            userLocalStoreRepository,
            mock()
        )
        viewModel.refresh()
        assertThat(viewModel.ordersViewModel).hasSize(5)
        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_ongoing)
        assertThat((viewModel.ordersViewModel[1] as AccountOrderViewModel).orderStatus)
            .isEqualTo("Préparée")
        assertThat((viewModel.ordersViewModel[2] as AccountOrderViewModel).orderStatus)
            .isEqualTo("Préparée")

        assertThat(viewModel.ordersViewModel[3]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[3] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_history)
        assertThat((viewModel.ordersViewModel[4] as AccountOrderViewModel).orderStatus)
            .isEqualTo("Livrée")

        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_have_no_order_history() {

        given(
            ordersPlacedRepository.placedOrders(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        )
            .willAnswer { Single.just<List<OrderPlaced>>(emptyList()) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            userProfile,
            ordersPlacedRepository,
            userLocalStoreRepository,
            mock()
        )
        viewModel.refresh()
        assertThat(viewModel.ordersViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get()).isNotNull()
    }
}
