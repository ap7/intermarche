package com.intermarche.moninter.ui.search

import android.accounts.NetworkErrorException
import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.local.product.category.LocalProductCategoryRepository
import com.intermarche.moninter.data.local.product.category.ProductCategoryEntity
import com.intermarche.moninter.domain.product.search.Family
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.SearchSuggestions
import com.intermarche.moninter.domain.search.SuggestionConfig
import com.intermarche.moninter.domain.search.SuggestionType.PRODUCT
import com.intermarche.moninter.domain.search.SuggestionType.SHELF
import com.intermarche.moninter.domain.search.SuggestionsConfigRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.Data.store
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder
import com.intermarche.moninter.ui.product.Data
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
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ProductSearchAutocompleteViewModelTest {

    @Mock private lateinit var productSearchRepository: ProductSearchRepository
    @Mock private lateinit var storesManager: UserStoresManager
    private lateinit var viewModel: ProductSearchAutocompleteViewModel
    @Mock lateinit var mockPrefs: SharedPreferences
    @Mock lateinit var suggestionsConfigRepository: SuggestionsConfigRepository
    @Mock lateinit var localProductCategoryRepository: LocalProductCategoryRepository


    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        viewModel = ProductSearchAutocompleteViewModel(productSearchRepository, storesManager, mock(), mock(), localProductCategoryRepository, suggestionsConfigRepository, mock(), mock(), mock())
        given(suggestionsConfigRepository.getSuggestionConfig()).willReturn(Observable.just(listOf()))
        given(localProductCategoryRepository.observeCategoryEntities()).willReturn(Observable.just(listOf()))
        FeatureFlippingLocal.init(mockPrefs)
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
        FeatureFlippingLocal.init(mockPrefs)
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(StorePresent(store.copy(id = "storeId"))))
        given(productSearchRepository.autocomplete(eq("storeId"), eq("poi"))).willReturn(Single.just(listOf("poisson", "pois", "point")))
        viewModel.init()

        // When
        viewModel.terms = terms
        waitForRxDebounce()

        // Then
        assertThat(viewModel.suggestions).hasSize(3)
        assertThat(viewModel.suggestions[0]).isInstanceOf(SearchSuggestionPropositionsViewHolder::class.java)
        assertThat((viewModel.suggestions[0] as SearchSuggestionPropositionsViewHolder).suggestion).isEqualTo("poisson")
        assertThat((viewModel.suggestions[0] as SearchSuggestionPropositionsViewHolder).drawable).isEqualTo(0)
        assertThat(viewModel.suggestions[1]).isInstanceOf(SearchSuggestionPropositionsViewHolder::class.java)
        assertThat((viewModel.suggestions[1] as SearchSuggestionPropositionsViewHolder).suggestion).isEqualTo("pois")
        assertThat((viewModel.suggestions[1] as SearchSuggestionPropositionsViewHolder).drawable).isEqualTo(0)
        assertThat(viewModel.suggestions[2]).isInstanceOf(SearchSuggestionPropositionsViewHolder::class.java)
        assertThat((viewModel.suggestions[2] as SearchSuggestionPropositionsViewHolder).suggestion).isEqualTo("point")
        assertThat((viewModel.suggestions[2] as SearchSuggestionPropositionsViewHolder).drawable).isEqualTo(0)
    }


    @Test
    fun should_invoke_service_only_once_when_terms_are_typed_fast() {
        // Given
        FeatureFlippingLocal.init(mockPrefs)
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
        FeatureFlippingLocal.init(mockPrefs)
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
        FeatureFlippingLocal.init(mockPrefs)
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


    @Test
    fun test_search_config() {
        val entities = listOf(ProductCategoryEntity(1, "CAT UNIVERSE", null, 1, true, null, 1, null),
                              ProductCategoryEntity(2, "CAT SHELF", null, 1, true, 1, 1, null),
                              ProductCategoryEntity(3, "CAT FAMILY", null, 1, true, 2, 1, null),
                              ProductCategoryEntity(5, "CAT SHELF", null, 1, true, 4, 1, null))

        val models = viewModel.getViewModels(SearchSuggestions(listOf(Family(1, "Universe"), Family(5, "Universe"), Family(2, "shelf")),
                                                               listOf(Data().domain.product.copy(idProduit ="1"), Data().domain.product.copy(idProduit ="2"), Data().domain.product.copy(idProduit ="3")),
                                                               null),
                                             "Search", entities, listOf(SuggestionConfig(SHELF, 2), SuggestionConfig(PRODUCT, 2)))

        assertThat(models.size).isEqualTo(4)
        assertThat(models.map { it is SearchSuggestionCategoriesViewHolder }).containsExactly(true, true, false, false)
        assertThat(models.map { it is ProductItemViewHolder }).containsExactly(false, false, true, true)

    }

    @Test
    fun test_family_path() {
        val entities = listOf(ProductCategoryEntity(1, "CAT UNIVERSE", null, 1, true, null, 1, null),
                              ProductCategoryEntity(2, "CAT SHELF", null, 1, true, 1, 1, null),
                              ProductCategoryEntity(3, "CAT FAMILY", null, 1, true, 2, 1, null),
                              ProductCategoryEntity(5, "CAT SHELF", null, 1, true, 4, 1, null))
        val path = getPath(3, entities)
        assertThat(path.map { it.id }).containsExactly(1, 2, 3)
    }

    @Test
    fun test_shelves_path() {
        val entities = listOf(ProductCategoryEntity(1, "CAT UNIVERSE", null, 1, true, null, 1, null),
                              ProductCategoryEntity(2, "CAT SHELF", null, 1, true, 1, 1, null),
                              ProductCategoryEntity(3, "CAT FAMILY", null, 1, true, 2, 1, null),
                              ProductCategoryEntity(5, "CAT SHELF", null, 1, true, 4, 1, null))
        val path = getPath(2, entities)
        assertThat(path.map { it.id }).containsExactly(1, 2)
    }

    @Test
    fun test_universes_path() {
        val entities = listOf(ProductCategoryEntity(1, "CAT UNIVERSE", null, 1, true, null, 1, null),
                              ProductCategoryEntity(2, "CAT SHELF", null, 1, true, 1, 1, null),
                              ProductCategoryEntity(3, "CAT FAMILY", null, 1, true, 2, 1, null),
                              ProductCategoryEntity(5, "CAT SHELF", null, 1, true, 4, 1, null))
        val path = getPath(1, entities)
        assertThat(path.map { it.id }).containsExactly(1)
    }
}