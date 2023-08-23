package com.intermarche.moninter.ui.store.storeLocator.address.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.store.storeLocator.SearchAddressSuggestionUsesCase
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.SearchAutocompleteAddressUiState
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorUiConstant.MIN_SUGGESTION_LENGTH
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorUiConstant.USER_INPUT_DEBOUNCE_DELAY
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class StoreLocatorAddressSearchViewModel(
    private val searchDelegate: SearchStoreDelegate,
    private val usesCase: SearchAddressSuggestionUsesCase,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), SearchStoreDelegate by searchDelegate {

    private val _addressSearchState = MutableStateFlow(SearchAutocompleteAddressUiState())
    val addressSearchState: StateFlow<SearchAutocompleteAddressUiState> = _addressSearchState

    init {
        when (val lastSearch = searchDelegate.currentUserSearch().value) {
            StoreLocatorSearch.None, is StoreLocatorSearch.AroundMeSearch,
            is StoreLocatorSearch.SearchByZone,
            -> Unit
            is StoreLocatorSearch.AddressSearch -> {
                _addressSearchState.update {
                    it.copy(
                        currentSearchInput = lastSearch.address,
                    )
                }
            }
        }
        fillAddressAutoComplete()
    }

    fun updateSearchAddress(currentSearchInput: String) {
        _addressSearchState.update { it.copy(currentSearchInput = currentSearchInput) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun fillAddressAutoComplete() {
        _addressSearchState.map { it.currentSearchInput }.distinctUntilChanged().onEach {
            _addressSearchState.update { it.copy(isInEditMode = true) }
        }.debounce(USER_INPUT_DEBOUNCE_DELAY)
            .mapLatest { input ->
                if (input.isBlank() || input.length < MIN_SUGGESTION_LENGTH) {
                    emptyList()
                } else {
                    _addressSearchState.update { it.copy(isAutoCompleteInProgress = true) }
                    usesCase.getAddressSuggestionsForSearch(input).getOrElse { emptyList() }
                }
            }.onEach { suggestions ->
                _addressSearchState.update {
                    it.copy(
                        isAutoCompleteInProgress = false,
                        isInEditMode = false,
                        searchSuggestions = suggestions.distinctBy { suggestionItem ->
                            suggestionItem.name
                        },
                    )
                }
            }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }
}

class StoreLocatorAddressSearchViewModelFactory @AssistedInject constructor(
    @Assisted
    private val searchDelegate: SearchStoreDelegate,
    private val usesCase: SearchAddressSuggestionUsesCase,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreLocatorAddressSearchViewModel(
            searchDelegate = searchDelegate,
            usesCase = usesCase,
        ) as T
    }
}

@AssistedFactory
interface StoreLocatorAddressSearchViewModelFactoryProvider {
    fun create(searchDelegate: SearchStoreDelegate): StoreLocatorAddressSearchViewModelFactory
}
