package com.intermarche.moninter.ui.store.storeLocator.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLngBounds
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapUiContent
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreUiMapper
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresMapUiState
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
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class StoreLocatorMapSearchResultViewModel(
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), SearchStoreDelegate by searchDelegate {

    private val _storesUIState = MutableStateFlow(StoresMapUiState(isLoading = true))
    val storesMapUIState: StateFlow<StoresMapUiState> = _storesUIState

    init {
        searchDelegate.lastSearchResult().mapLatest { searchResult ->
            when (searchResult) {
                is StoresResultListState.Init -> null
                is StoresResultListState.Loading -> StoresMapUiState(
                    content = StoreMapUiContent(),
                    isLoading = true,
                    error = null,
                )
                is StoresResultListState.Success -> {
                    val markerList = searchResult.storesList.mapIndexed { index, store ->
                        StoreMapPin(
                            store = mapper.map(
                                store,
                                searchResult.centerPosition,
                                index,
                                FeatureFlippingConfig.isCourbeIsoStorelocatorEnabled(),
                            ),
                        )
                    }
                    val preferredMapBounds = markerList.takeUnless { it.isEmpty() }?.fold(
                        initial = LatLngBounds.Builder(),
                    ) { builder, storeMapPin ->
                        builder.include(storeMapPin.position)
                    }?.build()

                    StoresMapUiState(
                        position = searchResult.centerPosition,
                        content = StoreMapUiContent(
                            markerList = markerList,
                            preferredMapBounds = preferredMapBounds,
                        ),
                        isLoading = false,
                        error = null,
                    )
                }
                is StoresResultListState.Error -> StoresMapUiState(
                    position = null,
                    content = StoreMapUiContent(),
                    isLoading = false,
                    error = searchResult.errorType,
                )
            }
        }.filterNotNull().onEach {
            _storesUIState.emit(it)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    fun selectStorePin(storeMapPin: StoreMapPin?) {
        _storesUIState.update {
            it.copy(content = it.content.copy(selectedStore = storeMapPin))
        }
    }
}

class StoreLocatorMapSearchResultViewModelFactory @AssistedInject constructor(
    @Assisted
    private val searchDelegate: SearchStoreDelegate,
    private val mapper: StoreUiMapper,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StoreLocatorMapSearchResultViewModel(
            searchDelegate = searchDelegate,
            mapper = mapper,
        ) as T
    }
}

@AssistedFactory
interface StoreLocatorMapSearchResultViewModelProvider {
    fun create(searchDelegate: SearchStoreDelegate): StoreLocatorMapSearchResultViewModelFactory
}
