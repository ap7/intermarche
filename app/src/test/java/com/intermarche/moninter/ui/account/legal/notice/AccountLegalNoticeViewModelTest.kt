package com.intermarche.moninter.ui.account.legal.notice

import app.cash.turbine.test
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.legal.notice.ui.LegalNoticeMapper
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class AccountLegalNoticeViewModelTest {

    @Mock
    lateinit var userStoreManager: UserStoresManager

    @Mock
    lateinit var mapper: LegalNoticeMapper
    private lateinit var viewModel: AccountLegalNoticeViewModel
    private val store = Store(
        id = "storeId",
        storeCode = "07655",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Store.Address(
            address = "address",
            latLon = LatLon(0.0, 0.0),
            townLabel = "townLabel",
            postCode = "12345",
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = null,
    )
    private val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)
    private lateinit var closeable: AutoCloseable

    @Before
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        given(userStoreManager.getStoreOrError(any())).willReturn(Single.just(store))
        given(mapper.map(any(), any())).willReturn(emptyList())
    }

    @Test
    fun getUiStateShouldReturnLegalItem() = runTest(testDispatcher) {
        viewModel = AccountLegalNoticeViewModel(
            userStoresManager = userStoreManager,
            mapper = mapper,
            backgroundDispatcher = testDispatcher,
        )
        viewModel.uiState.test {
            advanceUntilIdle()
            Truth.assertThat(awaitItem()).isInstanceOf(State.Loading::class.java)
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(State.Success::class.java)
            Truth.assertThat((nextItem as State.Success).data).isEmpty()
        }

        verify(mapper).map(any(), any())
        verify(userStoreManager).getStoreOrError()
    }

    @Test
    fun getUiStateWhenGetStoreFinishWithErrorShouldHandleError() = runTest(testDispatcher) {
        given(userStoreManager.getStoreOrError(any())).willReturn(
            Single.error(NullPointerException()),
        )
        viewModel = AccountLegalNoticeViewModel(
            userStoresManager = userStoreManager,
            mapper = mapper,
            backgroundDispatcher = testDispatcher,
        )
        viewModel.uiState.test {
            Truth.assertThat(awaitItem()).isInstanceOf(State.Loading::class.java)
            advanceUntilIdle()
            val nextItem = awaitItem()
            Truth.assertThat(nextItem).isInstanceOf(State.Success::class.java)
            Truth.assertThat((nextItem as State.Success).data).isEmpty()
        }
        verify(mapper).map(any(), any())
        verify(userStoreManager).getStoreOrError()
    }
}
