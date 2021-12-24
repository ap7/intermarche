package com.intermarche.moninter.ui.prospectus

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusProductListViewModelTest {

    @Mock
    private lateinit var prospectusProviderUseCase: ProspectusProviderUseCase

    @Mock
    private lateinit var filtersViewModel: ProspectusProductFiltersViewModel

    @Mock
    private lateinit var userStoresManager: UserStoresManager

    private val viewModel by lazy {
        ProspectusProductListViewModel(
            1,
            prospectusProviderUseCase,
            filtersViewModel,
            userStoresManager
        )
    }

    private val data = Data.Domain()

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        given(userStoresManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(com.intermarche.moninter.ui.account.Data.store)))
    }

    @Test
    fun should_get_products_from_interactor_when_it_fetched_data() {
        // Given
        val prospectusProducts = data.prospectusProducts
        given(
            prospectusProviderUseCase.getProspectusProductsAndFilters(
                any(),
                eq(1),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.just(prospectusProducts))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.prospectusSortedItems).hasSize(1)
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.emptyState.get()).isNull()
    }

    @Test
    fun should_get_empty_state_when_prospectus_fetched_nothing() {
        val prospectusProducts = ProspectusProducts(emptyList(), emptyList())
        given(
            prospectusProviderUseCase.getProspectusProductsAndFilters(
                any(),
                eq(1),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.just(prospectusProducts))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.prospectusSortedItems).hasSize(0)
        assertThat(viewModel.isLoading.get()).isFalse()

        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
        assertThat(emptyState!!.titleRes).isEqualTo(R.string.prospectus_products_empty)
    }

    @Test
    fun should_get_an_error_state_when_something_went_wrong() {
        // Given
        given(
            prospectusProviderUseCase.getProspectusProductsAndFilters(
                any(),
                eq(1),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.error(IllegalStateException("Test error")))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        val emptyState = viewModel.emptyState.get()
        assertThat(emptyState).isNotNull()
    }

    @Test
    fun should_separate_products_with_headers_when_some_share_the_same_universe() {
        // Given
        val prospectusProducts = ProspectusProducts(
            products = listOf(
                data.prospectusProduct(
                    10,
                    label = "Marteau",
                    universeId = 1,
                    universe = "Bricolage"
                ),
                data.prospectusProduct(
                    11,
                    label = "Casque",
                    universeId = 1,
                    universe = "Bricolage"
                ),
                data.prospectusProduct(20, label = "TV", universeId = 2, universe = "Multimédia"),
                data.prospectusProduct(21, label = "K7", universeId = 2, universe = "Multimédia"),
                data.prospectusProduct(22, label = "CD", universeId = 2, universe = "Multimédia")
            ),
            filters = listOf(
                data.universeFilter.copy(id = "1"),
                data.universeFilter.copy(id = "2"),
                data.brandFilter.copy(name = "brand_10"),
                data.brandFilter.copy(name = "brand_11"),
                data.brandFilter.copy(name = "brand_20"),
                data.brandFilter.copy(name = "brand_21"),
                data.brandFilter.copy(name = "brand_22")
            )
        )

        given(
            prospectusProviderUseCase.getProspectusProductsAndFilters(
                any(),
                eq(1),
                any(),
                any(),
                any(),
                any()
            )
        ).willReturn(Single.just(prospectusProducts))

        // When
        viewModel.refreshData()

        // Then
        assertThat(viewModel.emptyState.get()).isNull()
        assertThat(viewModel.prospectusSortedItems).hasSize(7)

        assertThat(viewModel.prospectusSortedItems[0]).isInstanceOf(ProspectusProductHeaderViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[0] as ProspectusProductHeaderViewModel).title).isEqualTo(
            "Bricolage (2)"
        )

        assertThat(viewModel.prospectusSortedItems[1]).isInstanceOf(ProspectusProductViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[1] as ProspectusProductViewModel).title).isEqualTo(
            "Marteau"
        )
        assertThat(viewModel.prospectusSortedItems[2]).isInstanceOf(ProspectusProductViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[2] as ProspectusProductViewModel).title).isEqualTo(
            "Casque"
        )

        assertThat(viewModel.prospectusSortedItems[3]).isInstanceOf(ProspectusProductHeaderViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[3] as ProspectusProductHeaderViewModel).title).isEqualTo(
            "Multimédia (3)"
        )

        assertThat(viewModel.prospectusSortedItems[4]).isInstanceOf(ProspectusProductViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[4] as ProspectusProductViewModel).title).isEqualTo(
            "TV"
        )
        assertThat(viewModel.prospectusSortedItems[5]).isInstanceOf(ProspectusProductViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[5] as ProspectusProductViewModel).title).isEqualTo(
            "K7"
        )
        assertThat(viewModel.prospectusSortedItems[6]).isInstanceOf(ProspectusProductViewModel::class.java)
        assertThat((viewModel.prospectusSortedItems[6] as ProspectusProductViewModel).title).isEqualTo(
            "CD"
        )
    }
}
