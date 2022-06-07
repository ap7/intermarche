package com.intermarche.moninter.ui.store.storeLocator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.storeLocator.GeoLocationUsesCase
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

interface SearchStoreDelegate {

    // fun lastUserSearchQuery(): StateFlow<StoreLocatorQuery>
    fun currentUserSearch(): StateFlow<StoreLocatorSearch>
    fun lastSearchResult(): StateFlow<Result<List<Store>>>
    fun enqueueUserSearchQuery(query: StoreLocatorQuery)
}

class SearchStoreDelegateImpl(
    val geoLocationUsesCase: GeoLocationUsesCase,
    @BackgroundDispatcher val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), SearchStoreDelegate {

    private val _lastSearchQuery = MutableSharedFlow<StoreLocatorQuery>()
    private val _lastSearchResult =
        MutableStateFlow<Result<List<Store>>>(Result.success(emptyList()))
    private val _currentUserSearch = MutableStateFlow<StoreLocatorSearch>(StoreLocatorSearch.None)

    init {
        handleNewUserQuery()
        handleStoreLocatorSearch()
    }

    // @Ahmed: add store locator uses case here.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun handleStoreLocatorSearch() {
        _currentUserSearch.filterIsInstance<StoreLocatorSearch.Search>().mapLatest {
            // add call here...
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    private fun handleNewUserQuery() {
        _lastSearchQuery.mapNotNull {
            when (it) {
                StoreLocatorQuery.AroundMe -> geoLocationUsesCase.getCurrentUserAddress()
                    .getOrNull()
                is StoreLocatorQuery.TextAddress ->
                    geoLocationUsesCase.getLocationForAddress(it.address).getOrNull()
            }
        }.mapNotNull {
            val location = it.latLon
            if (location == null) {
                null
            } else {
                StoreLocatorSearch.Search(
                    address = it.shortName,
                    position = location
                )
            }
        }.onEach {
            _currentUserSearch.tryEmit(it)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    override fun currentUserSearch(): StateFlow<StoreLocatorSearch> = _currentUserSearch
    override fun lastSearchResult(): StateFlow<Result<List<Store>>> = _lastSearchResult
    override fun enqueueUserSearchQuery(query: StoreLocatorQuery) {
        viewModelScope.launch {
            _lastSearchQuery.emit(query)
        }
    }
}

@Suppress("UNCHECKED_CAST")
class StoreSearchDelegateFactory(val geoLocationUsesCase: GeoLocationUsesCase) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SearchStoreDelegateImpl(geoLocationUsesCase) as T
    }
}
