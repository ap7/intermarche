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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Store.Address(
            address = "address",
            latLon = LatLon(0.0, 0.0),
            townLabel = "townLabel",
            postCode = "12345"
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = null
    )

    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()
    private lateinit var backgroundDispatcher: TestDispatcher
    private lateinit var closeable: AutoCloseable

    @Before
    fun setUp() {
        closeable = MockitoAnnotations.openMocks(this)
        given(userStoreManager.getStoreOrError(any())).willReturn(Single.just(store))
        given(mapper.map(any(), any())).willReturn(emptyList())
        backgroundDispatcher = StandardTestDispatcher()
    }

    @Test
    fun getUiStateShouldReturnLegalItem() = runTest {

        viewModel = AccountLegalNoticeViewModel(
            userStoresManager = userStoreManager,
            mapper = mapper,
            backgroundDispatcher = backgroundDispatcher
        )
        launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.test {
                Truth.assertThat(awaitItem()).isInstanceOf(State.Loading::class.java)
                val nextItem = awaitItem()
                Truth.assertThat(nextItem).isInstanceOf(State.Success::class.java)
                Truth.assertThat((nextItem as State.Success).data).isEmpty()
                cancelAndIgnoreRemainingEvents()
            }
        }
        backgroundDispatcher.scheduler.advanceUntilIdle()
        verify(mapper).map(any(), any())
        verify(userStoreManager).getStoreOrError()
    }

    @Test
    fun getUiStateWhenGetStoreFinishWithErrorShouldHandleError() = runTest {
        given(userStoreManager.getStoreOrError(any())).willReturn(
            Single.error(NullPointerException())
        )
        viewModel = AccountLegalNoticeViewModel(
            userStoresManager = userStoreManager,
            mapper = mapper,
            backgroundDispatcher = backgroundDispatcher
        )
        launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.test {
                Truth.assertThat(awaitItem()).isInstanceOf(State.Loading::class.java)
                val nextItem = awaitItem()
                Truth.assertThat(nextItem).isInstanceOf(State.Success::class.java)
                Truth.assertThat((nextItem as State.Success).data).isEmpty()
                cancelAndIgnoreRemainingEvents()
            }
        }
        backgroundDispatcher.scheduler.advanceUntilIdle()
        verify(mapper).map(any(), any())
        verify(userStoreManager).getStoreOrError()
    }
}
