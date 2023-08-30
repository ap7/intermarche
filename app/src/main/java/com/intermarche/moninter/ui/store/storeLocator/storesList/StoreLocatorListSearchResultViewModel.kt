package com.intermarche.moninter.ui.store.storeLocator.storesList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("UnusedPrivateMember")
class StoreLocatorListSearchResultViewModel(
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), SearchStoreDelegate by searchDelegate {

    private val _storesListUIState = MutableStateFlow(StoresListUiState(isLoading = true))
    val storesListUIState: StateFlow<StoresListUiState> = _storesListUIState

    init {
        searchDelegate.lastSearchResult().mapLatest { searchResult ->
            when (searchResult) {
                is StoresResultListState.Init -> null
                is StoresResultListState.Loading -> StoresListUiState(
                    content = emptyList(),
                    isLoading = true,
                    error = null,
                )
                is StoresResultListState.Success -> {
                    if (searchResult.storesList.isEmpty()) {
                        tagManager.tagSearchStoreZeroResultScreen()
                    }
                    val uiStoresList = searchResult.storesList.mapIndexed { index, store ->
                        mapper.map(
                            store,
                            searchResult.centerPosition,
                            index,
                            FeatureFlippingConfig.isCourbeIsoStorelocatorEnabled(),
                        )
                    }
                    StoresListUiState(
                        position = searchResult.centerPosition,
                        content = uiStoresList,
                        isLoading = false,
                        error = null,
                    )
                }
                is StoresResultListState.Error -> {
                    tagManager.tagSearchStoreErrorScreen()
                    StoresListUiState(
                        position = null,
                        content = emptyList(),
                        isLoading = false,
                        error = searchResult.errorType,
                    )
                }
            }
        }.filterNotNull().onEach {
            _storesListUIState.emit(it)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }
}

class StoreLocatorSearchResultViewModelFactory @AssistedInject constructor(
    @Assisted
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper,
    private val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreLocatorListSearchResultViewModel(
            searchDelegate = searchDelegate,
            mapper = mapper,
            tagManager = tagManager,
        ) as T
    }
}

@AssistedFactory
interface StoreLocatorSearchResultViewModelProvider {
    fun create(searchDelegate: SearchStoreDelegate): StoreLocatorSearchResultViewModelFactory
}
