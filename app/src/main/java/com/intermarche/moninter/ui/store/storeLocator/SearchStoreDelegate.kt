package com.intermarche.moninter.ui.store.storeLocator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SearchStoresUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.storeLocator.GeoLocationUsesCase
import com.intermarche.moninter.ui.store.ChangeStoreManager
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.storesList.ErrorType
import com.intermarche.moninter.ui.store.storeLocator.storesList.SaveStoreState
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultListState
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreFilter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Lazily
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext

interface SearchStoreDelegate {

    fun currentFilters(): StateFlow<List<UiStoreFilter>>
    fun currentUserSearch(): StateFlow<StoreLocatorSearch>
    fun lastSearchResult(): StateFlow<StoresResultListState>
    fun enqueueUserSearchQuery(query: StoreLocatorQuery)
    suspend fun saveStore(store: Store, storeType: StoreType, force: Boolean = false):
        Flow<SaveStoreState>

    fun searchStores(position: LatLon)
    fun reverseAddress(query: StoreLocatorQuery)
    fun updateFilter(filter: UiStoreFilter)
    fun resetFilters()
}

class SearchStoreDelegateImpl(
    private val geoLocationUsesCase: GeoLocationUsesCase,
    private val searchStoresUseCase: SearchStoresUseCase,
    private val changeStoreManager: ChangeStoreManager,
    @BackgroundDispatcher val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel(), SearchStoreDelegate {
    private val _lastSearchQuery = MutableSharedFlow<StoreLocatorQuery>()
    private val _lastSearchResult =
        MutableStateFlow<StoresResultListState>(StoresResultListState.Init)
    private val _currentUserSearch = MutableStateFlow<StoreLocatorSearch>(StoreLocatorSearch.None)
    private val _currentFilters = MutableStateFlow<List<UiStoreFilter>>(emptyList())
    private var lastSearchLatLon: LatLon? = null
    private var lastSearchResult: StoresResultListState? = null

    init {
        handleNewUserQuery()
        handleStoreLocatorSearch()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun handleStoreLocatorSearch() {
        _currentUserSearch.filterIsInstance<StoreLocatorSearch.Search>().mapLatest { search ->
            searchStores(search.position)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    override fun searchStores(position: LatLon) {
        viewModelScope.launch(backgroundDispatcher) {
            searchStoresUseCase.fetchStoresFromLocation(position)
                .onSuccess { result ->
                    // emit filters
                    val filters = result.filtersList.map {
                        UiStoreFilter(it)
                    }
                    _currentFilters.update { filters }
                    // emit stores list
                    val sortedList = result.storesList.sortedBy { it.distance }
                    val successState = StoresResultListState.Success(sortedList, position)
                    lastSearchResult = successState
                    _lastSearchResult.emit(successState)
                }.onFailure { throwable ->
                    _lastSearchResult.emit(
                        StoresResultListState.Error(
                            errorType = ErrorType.StoresSearchApiError(
                                throwable = throwable,
                                position = position
                            )
                        )
                    )
                }
        }
    }

    private fun handleNewUserQuery() {
        _lastSearchQuery.mapNotNull {
            reverseAddress(it)
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    override fun reverseAddress(query: StoreLocatorQuery) {
        viewModelScope.launch(backgroundDispatcher) {
            _lastSearchResult.emit(StoresResultListState.Loading)
            val res = when (query) {
                StoreLocatorQuery.AroundMe -> geoLocationUsesCase.getCurrentUserAddress()
                    .onFailure {
                        _lastSearchResult.emit(
                            StoresResultListState.Error(
                                errorType = ErrorType.ReverseAddressApiError(it, query)
                            )
                        )
                    }.getOrNull()
                is StoreLocatorQuery.TextAddress ->
                    geoLocationUsesCase.getLocationForAddress(query.address)
                        .onFailure {
                            _lastSearchResult.emit(
                                StoresResultListState.Error(
                                    errorType = ErrorType.ReverseAddressApiError(it, query)
                                )
                            )
                        }.getOrNull()
            }
            val nextSearch = res?.latLon?.let {
                StoreLocatorSearch.Search(
                    address = res.shortName,
                    position = it
                )
            } ?: kotlin.run {
                _lastSearchResult.emit(
                    StoresResultListState.Error(
                        errorType = ErrorType.ReverseAddressApiError(
                            NoLocationForAddressException(),
                            query
                        )
                    )
                )
                null
            }
            nextSearch?.let {
                if (lastSearchLatLon != null && lastSearchLatLon == it.position &&
                    lastSearchResult != null
                ) {
                    lastSearchResult?.let { res ->
                        _lastSearchResult.emit(res)
                    }
                } else {
                    lastSearchLatLon = it.position
                    _currentUserSearch.tryEmit(it)
                }
            }
        }
    }

    override fun updateFilter(filter: UiStoreFilter) {
        viewModelScope.launch(backgroundDispatcher) {
            val result: List<UiStoreFilter>
            val filterList = _currentFilters.value
            result = filterList.map {
                return@map if (filter.filter == it.filter) {
                    it.copy(filter = filter.filter, state = filter.state)
                } else {
                    if (filter.filter is StoreRepository.StoreFilter.StoreDeliveryType) {
                        it.copy(state = Query.FilterState.ENABLED)
                    } else it
                }
            }
            _currentFilters.update {
                result
            }
        }
    }

    override fun resetFilters() {
        viewModelScope.launch(backgroundDispatcher) {
            val list = _currentFilters.value
            val filters = list.map {
                it.state = Query.FilterState.ENABLED
                it
            }
            _currentFilters.emit(filters)
        }
    }

    override fun currentFilters(): StateFlow<List<UiStoreFilter>> = _currentFilters
    override fun currentUserSearch(): StateFlow<StoreLocatorSearch> = _currentUserSearch
    override fun lastSearchResult(): StateFlow<StoresResultListState> = _currentFilters
        .combine(_lastSearchResult) { filtersList: List<UiStoreFilter>,
            searchResult: StoresResultListState ->
            val storesResult = if (!filtersList.isNullOrEmpty() &&
                searchResult is StoresResultListState.Success
            ) {
                if (filtersList.none { it.state == Query.FilterState.SELECTED }) {
                    searchResult
                } else {
                    val result = mutableListOf<Store>()
                    filtersList.filter { it.state == Query.FilterState.SELECTED }
                        .map { uiFilter ->
                            if (uiFilter.filter is StoreRepository.StoreFilter.StoreDeliveryType) {
                                val res = searchResult.storesList.filter {
                                    it.eCommerceServices.any { service ->
                                        service.accessMode.value == uiFilter.filter.id
                                    }
                                }
                                if (!res.isNullOrEmpty()) {
                                    result.addAll(res)
                                }
                            }
                        }
                    if (result.isNotEmpty()) {
                        (searchResult as? StoresResultListState.Success)?.copy(storesList = result)
                            ?: searchResult
                    } else {
                        searchResult
                    }
                }
            } else searchResult
            storesResult
        }.stateIn(viewModelScope, Lazily, StoresResultListState.Init)

    override fun enqueueUserSearchQuery(query: StoreLocatorQuery) {
        viewModelScope.launch {
            _lastSearchQuery.emit(query)
        }
    }

    override suspend fun saveStore(store: Store, storeType: StoreType, force: Boolean):
        Flow<SaveStoreState> = flow {
        emit(SaveStoreState.Loading)
        withContext(backgroundDispatcher) {
            kotlin.runCatching {
                changeStoreManager.saveStore(store, storeType, force)
                    .await()
            }
        }.onSuccess {
            emit(SaveStoreState.Success)
        }.onFailure {
            emit(SaveStoreState.Error(store = store, throwable = it))
        }
    }

    private class NoLocationForAddressException : Exception()
}

@Suppress("UNCHECKED_CAST")
class StoreSearchDelegateFactory(
    private val geoLocationUsesCase: GeoLocationUsesCase,
    private val searchStoresUseCase: SearchStoresUseCase,
    private val changeStoreManager: ChangeStoreManager
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SearchStoreDelegateImpl(
            geoLocationUsesCase,
            searchStoresUseCase,
            changeStoreManager
        ) as T
    }
}
