package com.intermarche.moninter.ui.prospectus

import android.content.SharedPreferences
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.ui.prospectus.Data.Domain
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusViewModelTest {

    @Mock private lateinit var prospectusProviderUseCase: ProspectusProviderUseCase
    @Mock private lateinit var userStoresManager: UserStoresManager
    @Mock private lateinit var productsViewModel: ProspectusProductListViewModel
    @Mock private lateinit var filtersViewModel: ProspectusProductFiltersViewModel
    @Mock private lateinit var shoppingCart: ShoppingCart
    private lateinit var viewModel: ProspectusViewModel
    private val domain = Domain()
    @JvmField @Rule val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        given(productsViewModel.filtersViewModel).willReturn(filtersViewModel)
        given(shoppingCart.observeItems(ALL)).willReturn(Observable.just(emptyList()))
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(Data.store)))
        viewModel = ProspectusViewModel(title = "Prospectus de ouf", id = 12345, prospectusProviderUseCase = prospectusProviderUseCase, userStoresManager = userStoresManager, productsViewModel = productsViewModel, tagContext = mock(), userSession = mock(), shoppingCart = shoppingCart, getProductDetailsInteractor = mock(),remoteParamsUseCase = mock())
    }

    @Test
    fun should_get_errorState_when_repository_failed_to_fetch_data() {
        // Given
        given(prospectusProviderUseCase.getProspectus(any(), any(), any())).willReturn(Single.error(RuntimeException("Error response.")))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.emptyState.get()).isNotNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.prospectusPages).hasSize(0)
        assertThat(viewModel.prospectusThumbnails).hasSize(0)
    }

    @Test
    fun should_get_prospectus_pages_and_thumbnails_when_fetch_data_succeeded() {
        // Given
        given(prospectusProviderUseCase.getProspectus(any(), any(), any())).willReturn(Single.just(domain.prospectus))
        given(prospectusProviderUseCase.getProspectusProductsAndFilters(any(), any(), any(), any(), any(), any())).willReturn(Single.just(domain.prospectusProducts))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.emptyState.get()).isNull()
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.prospectusPages).hasSize(domain.prospectus.pages.size)
        assertThat(viewModel.prospectusThumbnails).hasSize(domain.prospectus.pages.size)

    }

    @Test
    fun should_update_text_when_unique_pagination_changes() {
        // Given
        val countPages = domain.prospectus.pages.count()
        given(prospectusProviderUseCase.getProspectus(any(), any(), any())).willReturn(Single.just(domain.prospectus))
        given(prospectusProviderUseCase.getProspectusProductsAndFilters(any(), any(), any(), any(), any(), any())).willReturn(Single.just(domain.prospectusProducts))

        // When
        viewModel.refreshData()
        viewModel.uniquePageShown = 10

        // Then
        assertThat(viewModel.pagePositionDisplay.get()).isEqualTo("11/$countPages")
        assertThat(viewModel.firstPageShown).isEqualTo(10)
        assertThat(viewModel.lastPageShown).isEqualTo(10)
    }

    @Test
    fun should_update_text_when_multiple_items_pagination_change() {
        // Given
        val countPages = domain.prospectus.pages.count()
        given(prospectusProviderUseCase.getProspectus(any(), any(), any())).willReturn(Single.just(domain.prospectus))
        given(prospectusProviderUseCase.getProspectusProductsAndFilters(any(), any(), any(), any(), any(), any())).willReturn(Single.just(domain.prospectusProducts))
        // When
        viewModel.refreshData()
        viewModel.firstPageShown = 10
        viewModel.lastPageShown = 14

        // Then
        assertThat(viewModel.pagePositionDisplay.get()).isEqualTo("11-15/$countPages")
        assertThat(viewModel.firstPageShown).isEqualTo(10)
        assertThat(viewModel.lastPageShown).isEqualTo(14)
    }


    @Test
    fun should_call_refresh_subModel_lifecycle_when_viewModel_refreshed() {
        // Given
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(com.intermarche.moninter.ui.store.Data().domain.store)))
        given(prospectusProviderUseCase.getProspectus(any(), any(), any())).willReturn(Single.just(domain.prospectus))
        given(prospectusProviderUseCase.getProspectusProductsAndFilters(any(), any(), any(), any(), any(), any())).willReturn(Single.just(domain.prospectusProducts))


        // When
        viewModel.refreshData()

        // Then
        verify(productsViewModel).manageProductsList(any())
    }

    @Test
    fun should_tearDown_subModel_lifecycle_when_viewModel_destroyed() {
        // Given

        // When
        viewModel.onDestroy()

        // Then
        verify(productsViewModel).tearDown()
    }
}