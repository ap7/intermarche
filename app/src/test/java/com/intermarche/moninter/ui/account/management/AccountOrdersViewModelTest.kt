package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrderPlaced.Status
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingService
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
    private val itmOrdersUseCase = mock<ItmOrdersUseCase>()

    lateinit var viewModel: AccountOrdersViewModel
    private val order = Data().domain.orders[0]

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        val wordingRepository = mock<WordingRepository>()
        WordingService.init(wordingRepository)
        resources = AndroidResources(RuntimeEnvironment.application)
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_have_only_one_order_history() {
        given(
            itmOrdersUseCase.getItmOrdersForSelectedMonths(
                any(),
            ),
        )
            .willAnswer { Single.just(listOf(order.copy(status = Status.DELIVERED))) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            mock(),
        )
        viewModel.refreshData()
        assertThat(viewModel.ordersViewModel).hasSize(2)

        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_history)
    }

    @Test
    fun should_have_only_one_ongoing_order() {
        given(
            itmOrdersUseCase.getItmOrdersForSelectedMonths(
                any(),
            ),
        )
            .willAnswer { Single.just(listOf(order.copy(status = Status.READY))) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            mock(),
        )
        viewModel.refreshData()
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
            itmOrdersUseCase.getItmOrdersForSelectedMonths(
                any(),
            ),
        )
            .willAnswer { Single.just(orders) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            mock(),
        )
        viewModel.refreshData()
        assertThat(viewModel.ordersViewModel).hasSize(5)
        assertThat(viewModel.ordersViewModel[0]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[0] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_ongoing)
        assertThat((viewModel.ordersViewModel[1] as AccountOrderViewModel).orderStatus)
            .isIn(listOf("Préparée", "Preparada"))
        assertThat((viewModel.ordersViewModel[2] as AccountOrderViewModel).orderStatus)
            .isIn(listOf("Préparée", "Preparada"))

        assertThat(viewModel.ordersViewModel[3]).isInstanceOf(ListHeaderViewModel::class.java)
        assertThat((viewModel.ordersViewModel[3] as ListHeaderViewModel).title)
            .isEqualTo(R.string.account_orders_history)
        assertThat((viewModel.ordersViewModel[4] as AccountOrderViewModel).orderStatus)
            .isIn(listOf("Livrée", "Entregue"))

        assertThat(viewModel.emptyStateViewModel.get()).isNull()
    }

    @Test
    fun should_have_no_order_history() {
        given(
            itmOrdersUseCase.getItmOrdersForSelectedMonths(
                any(),
            ),
        )
            .willAnswer { Single.just<List<OrderPlaced>>(emptyList()) }
        viewModel = AccountOrdersViewModel(
            resources,
            context,
            itmOrdersUseCase,
            mock(),
        )
        viewModel.refreshData()
        assertThat(viewModel.ordersViewModel).hasSize(0)
        assertThat(viewModel.emptyStateViewModel.get()).isNotNull()
    }
}
