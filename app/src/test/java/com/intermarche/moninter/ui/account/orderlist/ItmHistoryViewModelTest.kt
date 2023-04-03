package com.intermarche.moninter.ui.account.orderlist

import android.content.SharedPreferences
import android.os.Build
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.order.ItmOrdersUseCase
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.ordersList.ItmOrdersFiltersHeaderViewHolder
import com.intermarche.moninter.ui.account.ordersList.v2.CellOrderStatusType
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrderItmSegmentUIData
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrderItmUIData
import com.intermarche.moninter.ui.account.ordersList.v2.itm.OrdersHistoryViewModel
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.order.Data
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import java.util.Calendar
import kotlinx.coroutines.test.TestCoroutineDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ItmHistoryViewModelTest {
    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

    @Mock
    private lateinit var sharedPreferences: SharedPreferences

    @Mock
    private lateinit var useCase: ItmOrdersUseCase

    private lateinit var viewModel: OrdersHistoryViewModel

    private val order = Data().domain.orders[0]

    @Before
    fun setup() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)
    }

    @Test
    fun should_create_uistate_for_regular_order() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val uiState = viewModel.createUiState(order)

        // Then
        assertEquals(uiState.uiData.orderSize, order.itemCount)
        assertEquals(uiState.uiData.price, "35,95 €")
        Truth.assertThat(uiState.uiData.orderDay)
            .isIn(listOf("Samedi 04/03/2017", "Sábado 04/03/2017"))
        assertEquals(uiState.uiData.orderTime, "10:30")
        assertEquals(uiState.order, order)
    }

    @Test
    fun should_create_two_sections_for_orders() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val uiState = viewModel.createUiState(order)
        val orderItmData = OrderItmUIData(uiState.uiData, order)
        val sections =
            viewModel.createOrdersSections(
                Pair(
                    listOf(orderItmData, orderItmData, orderItmData, orderItmData),
                    listOf(orderItmData, orderItmData, orderItmData)
                )
            )

        // Then
        assertEquals(sections.size, 2)
        assertEquals(sections[0].orderUi.size, 4)
        assertEquals(sections[1].orderUi.size, 3)
        assertEquals(sections[0].titleRes, R.string.account_orders_ongoing)
        assertEquals(sections[1].titleRes, R.string.account_orders_history)
    }

    @Test
    fun should_create_ongoing_sections_for_orders() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val uiState = viewModel.createUiState(order)
        val orderItmData = OrderItmUIData(uiState.uiData, order)
        val sections =
            viewModel.createOrdersSections(
                Pair(
                    listOf(orderItmData, orderItmData, orderItmData, orderItmData),
                    emptyList()
                )
            )

        // Then
        assertEquals(sections.size, 1)
        assertEquals(sections[0].orderUi.size, 4)
        assertEquals(sections[0].titleRes, R.string.account_orders_ongoing)
    }

    @Test
    fun should_create_history_sections_for_orders() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val uiState = viewModel.createUiState(order)
        val orderItmData = OrderItmUIData(uiState.uiData, order)
        val sections =
            viewModel.createOrdersSections(
                Pair(
                    emptyList(),
                    listOf(orderItmData, orderItmData),

                )
            )

        // Then
        assertEquals(sections.size, 1)
        assertEquals(sections[0].orderUi.size, 2)
        assertEquals(sections[0].titleRes, R.string.account_orders_history)
    }

    @Test
    fun should_change_temporality_to_semester() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.temporalityChanged(1)

        // Then
        assertEquals(viewModel.ordersHistory.value.temporalityPosSelected, 1)
        Mockito.verify(useCase, once()).getItmOrdersForSelectedMonths(6)
    }

    @Test
    fun should_change_temporality_to_year() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.temporalityChanged(2)

        // Then
        assertEquals(viewModel.ordersHistory.value.temporalityPosSelected, 2)
        Mockito.verify(useCase, once())
            .getItmOrdersForSelectedYear(Calendar.getInstance().get(Calendar.YEAR))
    }

    @Test
    fun should_not_change_temporality_for_same_time() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.temporalityChanged(0)

        // Then
        assertEquals(viewModel.ordersHistory.value.temporalityPosSelected, 0)
        Mockito.verify(useCase, never()).getItmOrdersForSelectedYear(any())
        Mockito.verify(useCase, never()).getItmOrdersForSelectedMonths(any())
    }

    @Test
    fun should_redirect_to_mkp_with_receipt_on() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.MKP, true)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, 2)
    }

    @Test
    fun should_redirect_to_mkp_with_receipt_off() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(false)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.MKP, true)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, 1)
    }

    @Test
    fun should_redirect_to_mkp_for_pro() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(true)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.MKP, true)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, 1)
    }

    @Test
    fun should_redirect_to_tickets_ff_on() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.RECEIPTS)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, 1)
    }

    @Test
    fun should_not_redirect_when_tickets_ff_off() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(false)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.RECEIPTS)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, -1)
    }

    @Test
    fun should_not_redirect_when_orders() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.updateStartingPage(OrdersRedirectionType.ORDERS)

        // Then
        assertEquals(viewModel.ordersHistory.value.currentPagerIndex, -1)
    }

    @Test
    fun should_empty_state_month() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.itmOrdersLoaded(
            emptyList(),
            ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_THREE_MONTHS
        )

        // Then
        assertEquals(
            viewModel.ordersHistory.value.emptyStateWording,
            stringRes(
                R.string.account_orders_no_history_main_text_months,
                ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_THREE_MONTHS.value
            )
        )
    }

    @Test
    fun should_empty_state_year() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.itmOrdersLoaded(
            emptyList(),
            ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR
        )

        // Then
        assertEquals(
            viewModel.ordersHistory.value.emptyStateWording,
            stringRes(
                R.string.account_orders_no_history_main_text_years,
                ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR.value
            )
        )
    }

    @Test
    fun should_display_one_section() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        viewModel.itmOrdersLoaded(
            listOf(order),
            ItmOrdersFiltersHeaderViewHolder.AccountOrdersFilters.LAST_YEAR
        )

        // Then

        (viewModel.ordersHistory.value.listOrders as? State.Success<List<OrderItmSegmentUIData>>)?.data?.let {
            assertTrue(it.size == 1)
        } ?: kotlin.run {
            fail()
        }
    }

    @Test
    fun should_get_error_status_for_denied_and_contact_store() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val denied = viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.DENIED))
        val store =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.CONTACT_STORE))

        // Then
        assertEquals(denied, CellOrderStatusType.ERROR)
        assertEquals(store, CellOrderStatusType.ERROR)
    }

    @Test
    fun should_get_warning_status_for_prep_deliv_confirmed() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val prep =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.IN_PREPARATION))
        val delivery =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.IN_DELIVERY))
        val confirmed =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.CONFIRMED))

        // Then
        assertEquals(prep, CellOrderStatusType.WARNING)
        assertEquals(delivery, CellOrderStatusType.WARNING)
        assertEquals(confirmed, CellOrderStatusType.WARNING)
    }

    @Test
    fun should_get_disabled_status_for_canceled() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val canceled =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.CANCELED))

        // Then
        assertEquals(canceled, CellOrderStatusType.DISABLED)
    }

    @Test
    fun should_get_positive_status_for_others() {
        // Given
        viewModel = OrdersHistoryViewModel(useCase, testDispatcher)
        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getOrdersTicketsId()),
                any()
            )
        ).willReturn(true)
        given(useCase.isUserProfessional()).willReturn(false)

        // When
        val pending =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.PENDING_VALIDATION))
        val ready = viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.READY))
        val delivered =
            viewModel.getOrderStatusType(order.copy(status = OrderPlaced.Status.DELIVERED))

        // Then
        assertEquals(pending, CellOrderStatusType.POSITIVE)
        assertEquals(ready, CellOrderStatusType.POSITIVE)
        assertEquals(delivered, CellOrderStatusType.POSITIVE)
    }
}
