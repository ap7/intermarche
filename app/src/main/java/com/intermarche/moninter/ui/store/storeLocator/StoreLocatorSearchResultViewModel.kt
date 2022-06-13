package com.intermarche.moninter.ui.store.storeLocator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreUiMapper
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresListUiState
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultListState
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
class StoreLocatorSearchResultViewModel(
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), SearchStoreDelegate by searchDelegate {

    private val _storesListUIState = MutableStateFlow(StoresListUiState())
    val storesListUIState: StateFlow<StoresListUiState> = _storesListUIState

    init {
        searchDelegate.lastSearchResult().mapLatest { searchResult ->
            when (searchResult) {
                is StoresResultListState.Init -> null
                is StoresResultListState.Loading -> _storesListUIState.value.copy(
                    storesList = emptyList(),
                    isLoading = true,
                    error = null
                )
                is StoresResultListState.Success -> {
                    val uiStoresList = searchResult.storesList.map {
                        mapper.map(it, searchResult.centerPosition)
                    }
                    _storesListUIState.value.copy(
                        position = searchResult.centerPosition,
                        storesList = uiStoresList,
                        isLoading = false,
                        error = null
                    )
                }
                is StoresResultListState.Error -> _storesListUIState.value.copy(
                    position = null,
                    storesList = emptyList(),
                    isLoading = false,
                    error = searchResult.errorType
                )
            }
        }.filterNotNull().onEach {
            _storesListUIState.emit(it)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }
}

class StoreLocatorSearchResultViewModelFactory @AssistedInject constructor(
    @Assisted
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreLocatorSearchResultViewModel(
            searchDelegate = searchDelegate,
            mapper = mapper
        ) as T
    }
}

@AssistedFactory
interface StoreLocatorSearchResultViewModelProvider {
    fun create(searchDelegate: SearchStoreDelegate): StoreLocatorSearchResultViewModelFactory
}
