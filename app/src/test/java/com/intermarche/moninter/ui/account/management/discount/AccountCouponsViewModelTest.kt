package com.intermarche.moninter.ui.account.management.discount

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.coupon.GetUserCouponsInteractor
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountCouponsViewModelTest {

    @Mock
    private lateinit var couponsInteractor: GetUserCouponsInteractor

    @Mock
    private lateinit var storesManager: UserStoresManager

    @Mock
    private lateinit var storeInteractor: SaveUserDriveStoreInteractor

    private val viewModel by lazy {
        AccountCouponsViewModel(couponsInteractor, storesManager, storeInteractor)
    }

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
    }

    @Test
    fun should_get_empty_coupons_when_no_data_in_WS() {
        // Given
        given(couponsInteractor.getAllCoupons()).willReturn(Single.just(emptyList()))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.count).isEqualTo(0)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState).isNotNull()
        assertThat(viewModel.emptyState!!.titleRes).isEqualTo(R.string.account_coupons_no_coupon_title)
        assertThat(viewModel.emptyState!!.infoRes).isEqualTo(R.string.account_coupons_no_coupon_subtitle)
    }

    @Test
    fun should_get_3_coupons_when_2_available_storeCoupons_on_one_store() {
        // Given
        given(couponsInteractor.getAllCoupons()).willReturn(
            Single.just(
                listOf(
                    storeCoupons(
                        currentStore = store.copy(id = "store1"),
                        coupons = listOf(
                            coupon(id = 1),
                            coupon(id = 2),
                        ),
                    ),
                    storeCoupons(
                        currentStore = store.copy("store2"),
                        coupons = listOf(
                            coupon(id = 3),
                        ),
                    ),
                ),
            ),
        )
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.count).isEqualTo(3)
    }

    @Test
    fun should_get_error_state_when_interactor_failed() {
        // Given
        given(couponsInteractor.getAllCoupons()).willReturn(Single.error(RuntimeException("Test error")))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState).isNotNull()
    }

    @Test
    fun should_instanciate_storeCoupons_with_current_storeId_when_instanciating() {
        // Given
        val storeCoupons = storeCoupons(
            currentStore = store,
            coupons = listOf(
                coupon(id = 1),
            ),
        )
        given(couponsInteractor.getAllCoupons()).willReturn(Single.just(listOf(storeCoupons)))
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))

        // When
        viewModel.loadData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState).isNull()
        assertThat(viewModel.items).hasSize(1)
        assertThat(viewModel.items[0].currentStoreId).isEqualTo(store.id)
    }

    @Test
    fun should_update_storeCoupons_with_new_storeId_when_instanciating() {
        // Given
        val storeCoupons = storeCoupons(
            currentStore = store,
            coupons = listOf(
                coupon(id = 1),
            ),
        )
        given(couponsInteractor.getAllCoupons()).willReturn(Single.just(listOf(storeCoupons)))
        val storeSubject = BehaviorSubject.create<StoreStatus>()
        given(storesManager.observeStoreStatus()).willReturn(storeSubject)

        // When
        viewModel.loadData()
        storeSubject.onNext(StorePresent(store))

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState).isNull()
        assertThat(viewModel.items).hasSize(1)
        assertThat(viewModel.items[0].currentStoreId).isEqualTo(store.id)
    }

    @Test
    fun should_invoke_saveUserStore_when_change_store() {
        // Given
        given(storeInteractor.execute(eq("storeId"))).willReturn(Completable.complete())

        // When
        viewModel.onStoreChosen("storeId")

        // Then
        verify(storeInteractor).execute(eq("storeId"))
        assertThat(viewModel.isLoading.get()).isFalse()
    }
}
