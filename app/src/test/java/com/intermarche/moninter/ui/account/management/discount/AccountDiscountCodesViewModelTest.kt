package com.intermarche.moninter.ui.account.management.discount

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.discount.GetUserDiscountCodesInteractor
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountDiscountCodesViewModelTest {

    @Mock
    private lateinit var interactor: GetUserDiscountCodesInteractor

    @Mock
    private lateinit var userStoresManager: UserStoresManager

    private val viewModel: AccountDiscountCodesViewModel by lazy {
        AccountDiscountCodesViewModel(interactor, userStoresManager)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_emptyState_when_interactor_fetched_no_code() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(interactor.execute()).willReturn(Single.just(emptyList()))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.emptyState).isNotNull()
        assertThat(viewModel.emptyState!!.titleRes).isEqualTo(R.string.account_discount_codes_none)
        assertThat(viewModel.emptyState!!.infoRes).isEqualTo(R.string.account_discount_codes_none_details)
        assertThat(viewModel.count).isEqualTo(0)
    }

    @Test
    fun should_get_error_state_when_error_happened() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(interactor.execute()).willReturn(Single.error(IllegalStateException("Test error")))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.emptyState).isNotNull()
        assertThat(viewModel.emptyState!!.actions).hasSize(1)
        assertThat(viewModel.emptyState!!.actions[0].actionRes).isEqualTo(R.string.retry)
        assertThat(viewModel.count).isEqualTo(0)
    }

    @Test
    fun should_get_viewModel_items_when_fetched_list_is_not_empty() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(interactor.execute()).willReturn(
            Single.just(
                listOf(
                    discount("code1"),
                ),
            ),
        )

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.emptyState).isNull()
        assertThat(viewModel.count).isEqualTo(1)
        assertThat(viewModel.items).hasSize(1)
    }

    @Test
    fun should_get_header_when_userStore_is_selected() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(interactor.execute()).willReturn(
            Single.just(
                listOf(
                    discount("code1"),
                ),
            ),
        )

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.currentStore.toString()).isEqualTo(store.fullStoreName)
        assertThat(viewModel.emptyState).isNull()
    }

    @Test
    fun should_get_null_header_when_userStore_is_absent() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        given(interactor.execute()).willReturn(
            Single.just(
                listOf(
                    discount("code1"),
                ),
            ),
        )

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.currentStore).isNull()
    }
}
