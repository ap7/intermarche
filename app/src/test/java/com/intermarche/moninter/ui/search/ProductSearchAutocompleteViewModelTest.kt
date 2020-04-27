package com.intermarche.moninter.ui.search

import android.accounts.NetworkErrorException
import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProductSearchAutocompleteViewModelTest {

    @Mock private lateinit var productSearchRepository: ProductSearchRepository
    @Mock private lateinit var storesManager: UserStoresManager
    private lateinit var viewModel: ProductSearchAutocompleteViewModel
    @Mock lateinit var mockPrefs: SharedPreferences


    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        viewModel = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager, mock(), mock())
    }

    @Test
    fun should_get_nothing_when_searchTerms_is_less_than_2_chars() {
        // Given
        val terms = "p"

        // When
        viewModel.terms = terms

        // Then
        assertThat(viewModel.suggestions).isEmpty()
        verifyZeroInteractions(productSearchRepository)
    }

    @Test
    fun should_get_suggestion_list_when_more_than_2_chars() {
        // Given
        val terms = "poi"
        LocalFeatureFlipping.init(mockPrefs)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(id = "storeId"))))
        given(productSearchRepository.autocomplete(eq("storeId"), eq("poi"))).willReturn(Single.just(listOf("poisson", "pois", "point")))
        viewModel.init()

        // When
        viewModel.terms = terms
        waitForRxDebounce()

        // Then
        assertThat(viewModel.suggestions).hasSize(3)
        assertThat(viewModel.suggestions[0]).isInstanceOf(SearchSuggestionViewModel::class.java)
        assertThat((viewModel.suggestions[0] as SearchSuggestionViewModel).suggestion).isEqualTo("poisson")
        assertThat((viewModel.suggestions[0] as SearchSuggestionViewModel).drawable).isEqualTo(0)
        assertThat(viewModel.suggestions[1]).isInstanceOf(SearchSuggestionViewModel::class.java)
        assertThat((viewModel.suggestions[1] as SearchSuggestionViewModel).suggestion).isEqualTo("pois")
        assertThat((viewModel.suggestions[1] as SearchSuggestionViewModel).drawable).isEqualTo(0)
        assertThat(viewModel.suggestions[2]).isInstanceOf(SearchSuggestionViewModel::class.java)
        assertThat((viewModel.suggestions[2] as SearchSuggestionViewModel).suggestion).isEqualTo("point")
        assertThat((viewModel.suggestions[2] as SearchSuggestionViewModel).drawable).isEqualTo(0)
    }


    @Test
    fun should_invoke_service_only_once_when_terms_are_typed_fast() {
        // Given
        LocalFeatureFlipping.init(mockPrefs)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(id = "storeId"))))
        given(productSearchRepository.autocomplete(eq("storeId"), eq("poisson frais"))).willReturn(Single.just(listOf("poisson frais", "sushi")))
        viewModel.init()

        // When
        viewModel.terms = "p"
        viewModel.terms = "po"
        viewModel.terms = "poi"
        viewModel.terms = "pois"
        viewModel.terms = "poiss"
        viewModel.terms = "poisso"
        viewModel.terms = "poisson"
        viewModel.terms = "poisson "
        viewModel.terms = "poisson f"
        viewModel.terms = "poisson fr"
        viewModel.terms = "poisson fra"
        viewModel.terms = "poisson frai"
        viewModel.terms = "poisson frais"
        waitForRxDebounce()

        // Then
        assertThat(viewModel.suggestions).hasSize(2)
        verify(productSearchRepository, once()).autocomplete(eq("storeId"), any())
    }

    @Test
    fun should_not_search_on_WS_but_return_empty_list_when_store_is_absent_for_any_reason() {
        // Given
        LocalFeatureFlipping.init(mockPrefs)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StoreStatusUnknown(RuntimeException("Test error"))))
        viewModel.init()

        // When
        viewModel.terms = "poisson frais"
        waitForRxDebounce()

        // Then
        assertThat(viewModel.suggestions).hasSize(0)
        assertThat(viewModel.isLoading.get()).isFalse()
        verifyZeroInteractions(productSearchRepository)
    }


    @Test
    fun should_not_crash_and_not_break_feature_when_an_unexpected_error_happens() {
        // Given
        LocalFeatureFlipping.init(mockPrefs)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store)))
        given(productSearchRepository.autocomplete(any(), eq("Oups"))).willReturn(
                Single.error(NetworkErrorException("Test error"))
        )
        given(productSearchRepository.autocomplete(any(), eq("poisson frais"))).willReturn(
                Single.just(listOf("poisson frais"))
        )
        viewModel.init()

        // When error
        viewModel.terms = "Oups"
        waitForRxDebounce()
        // Then
        assertThat(viewModel.suggestions).hasSize(0)

        // When success
        viewModel.terms = "poisson frais"
        waitForRxDebounce()

        // Then
        assertThat(viewModel.suggestions).hasSize(1)
    }

    /**
     * Let time for RX to debounce !
     */
    private fun waitForRxDebounce() {
        Thread.sleep(1000)
    }
}