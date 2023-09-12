package com.intermarche.moninter.ui.store.storeLocator

import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.BackgroundDispatcher
import com.intermarche.moninter.domain.account.address.SupplementScope
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SearchStoresUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.domain.store.storeLocator.GeoLocationUsesCase
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddress
import com.intermarche.moninter.domain.store.storeLocator.data.StoreAutoCompleteAddressType
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.store.ChangeStoreManager
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.storesList.ErrorType
import com.intermarche.moninter.ui.store.storeLocator.storesList.SaveStoreState
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultListState
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreQuickFilter
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.SharingStarted.Companion.Lazily
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import kotlinx.coroutines.withContext

@Suppress("TooManyFunctions")
interface SearchStoreDelegate {

    fun currentFilters(): StateFlow<List<UiStoreQuickFilter>>
    fun currentUserSearch(): StateFlow<StoreLocatorSearch>
    fun lastSearchResult(): StateFlow<StoresResultListState>
    fun enqueueUserSearchQuery(query: StoreLocatorQuery)
    suspend fun saveStore(
        store: Store,
        storeType: StoreType,
        force: Boolean = false,
    ): Flow<SaveStoreState>

    fun enqueueSearchStoreRequest(
        position: LatLon,
        zipCode: String,
        city: String,
        searchingCity: Boolean = false,
    )

    fun enhanceQueryAddress(query: StoreLocatorQuery)
    fun updateFilter(filter: UiStoreQuickFilter)
    fun resetFilters()

    fun userHasLocalStore(): StateFlow<Boolean>
    fun isSocialAccountCompletionFlow(): Boolean
    fun isAccountCreationFlow(): Boolean
}

class SearchStoreDelegateImpl(
    private val geoLocationUsesCase: GeoLocationUsesCase,
    private val searchStoresUseCase: SearchStoresUseCase,
    private val changeStoreManager: ChangeStoreManager,
    private val savedStateHandle: SavedStateHandle,
    private val flowType: StoreLocFlowType,
    @BackgroundDispatcher val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(), SearchStoreDelegate {

    companion object {
        private const val LAST_USER_SEARCH_KEY = "lastUserSearch"
    }

    private val _lastSearchQuery = MutableSharedFlow<StoreLocatorQuery>()
    private val _lastSearchResult =
        MutableStateFlow<StoresResultListState>(StoresResultListState.Init)
    private val _currentUserSearch = MutableSharedFlow<StoreLocatorSearch>(replay = 1)
    private val _currentFilters = MutableStateFlow<List<UiStoreQuickFilter>>(emptyList())
    private var lastSearchLatLon: LatLon? = null
    private var lastSearchResult: StoresResultListState? = null
    private val _userHasLocalStore = MutableStateFlow(false)

    init {
        hasLocalStore()
        handleNewUserQuery()
        handleStoreLocatorSearch()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun handleStoreLocatorSearch() {
        _currentUserSearch.mapLatest { search ->
            when (search) {
                StoreLocatorSearch.None -> Unit
                is StoreLocatorSearch.AddressSearch -> enqueueSearchStoreRequest(
                    position = search.position,
                    city = search.city,
                    zipCode = search.zipCode,
                    searchingCity = search.searchingCity,
                )

                is StoreLocatorSearch.SearchByZone -> searchStoresByZone(
                    zone = search.zone,
                    zipCode = search.zipCode,
                    city = search.city,
                )

                is StoreLocatorSearch.AroundMeSearch -> enqueueSearchStoreRequest(
                    position = search.position,
                    city = search.city.orEmpty(),
                    zipCode = search.zipCode.orEmpty(),
                )
            }
        }.flowOn(backgroundDispatcher).launchIn(viewModelScope)

        // In Case of Process kill; Emits the last search to recover the screen state
        viewModelScope.launch {
            val lastSearch = savedStateHandle.get<StoreLocatorSearch>(LAST_USER_SEARCH_KEY)
            lastSearch?.let {
                _currentUserSearch.emit(it)
            }
        }
    }

    override fun userHasLocalStore(): StateFlow<Boolean> = _userHasLocalStore

    override fun isSocialAccountCompletionFlow(): Boolean =
        flowType == StoreLocFlowType.SOCIAL_ACCOUNT_INCOMPLETE

    override fun isAccountCreationFlow(): Boolean =
        flowType == StoreLocFlowType.ACCOUNT_CREATION

    override fun enqueueSearchStoreRequest(
        position: LatLon,
        zipCode: String,
        city: String,
        searchingCity: Boolean,
    ) {
        executeStoreSearch(
            storeSource = {
                searchStoresUseCase.fetchStoresFromLocation(
                    latLon = position,
                    city = city,
                    zipCode = zipCode,
                    searchingCity = searchingCity,
                )
            },
            errorAction = { throwable ->
                StoresResultListState.Error(
                    errorType = ErrorType.StoresSearchApiError(
                        throwable = throwable,
                        position = position,
                        city = city,
                        zipCode = zipCode,
                    ),
                )
            },
            centerPosition = position,
        )
    }

    private fun executeStoreSearch(
        storeSource: suspend () -> Result<StoreRepository.StoresSearchResult>,
        errorAction: suspend (exception: Throwable) -> StoresResultListState.Error,
        centerPosition: LatLon,
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            storeSource.invoke()
                .onSuccess { result ->
                    // emit filters
                    _currentFilters.update {
                        StoreLocatorLocalQuickFilterProvider.generateFilter(
                            result.filtersList,
                        )
                    }
                    // emit stores list
                    val sortedList = result.storesList.sortedBy { it.distance }
                    val successState = StoresResultListState.Success(sortedList, centerPosition)
                    lastSearchResult = successState
                    _lastSearchResult.update { successState }
                }.onFailure { throwable ->
                    _lastSearchResult.update { errorAction(throwable) }
                }
        }
    }

    private fun handleNewUserQuery() {
        _lastSearchQuery
            .onEach {
                enhanceQueryAddress(it)
            }.flowOn(backgroundDispatcher).launchIn(viewModelScope)
    }

    private fun searchStoresByZone(
        zone: StoreLocatorQuery.ZonedSearch,
        zipCode: String,
        city: String,
    ) {
        executeStoreSearch(
            storeSource = {
                searchStoresUseCase.fetchStoresFromMapZone(
                    latLonBounds = zone.bounds,
                    latLon = zone.centerPosition,
                    city = city,
                    zipCode = zipCode,
                )
            },
            errorAction = { throwable ->
                StoresResultListState.Error(
                    errorType = ErrorType.StoresZonedSearchApiError(
                        throwable = throwable,
                        zonedSearch = zone,
                        zipCode = zipCode,
                        city = city,
                    ),
                )
            },
            centerPosition = zone.centerPosition,
        )
    }

    override fun enhanceQueryAddress(query: StoreLocatorQuery) {
        viewModelScope.launch(backgroundDispatcher) {
            _lastSearchResult.emit(StoresResultListState.Loading)
            val nextSearch = computeNextUserQuery(query) ?: kotlin.run {
                _lastSearchResult.update {
                    StoresResultListState.Error(
                        errorType = ErrorType.ReverseAddressApiError(
                            NoLocationForAddressException(),
                            query,
                        ),
                    )
                }
                null
            }

            when (nextSearch) {
                StoreLocatorSearch.None, null -> null
                is StoreLocatorSearch.AddressSearch -> nextSearch.position to nextSearch
                is StoreLocatorSearch.SearchByZone -> nextSearch.zone.centerPosition to nextSearch
                is StoreLocatorSearch.AroundMeSearch -> nextSearch.position to nextSearch
            }?.let { (position, search) ->
                if (lastSearchLatLon != null && lastSearchLatLon == position &&
                    lastSearchResult != null
                ) {
                    lastSearchResult?.let { res ->
                        _lastSearchResult.update { res }
                    }
                } else {
                    lastSearchLatLon = position
                    savedStateHandle[LAST_USER_SEARCH_KEY] = search
                    _currentUserSearch.emit(search)
                }
            }
        }
    }

    private suspend fun computeNextUserQuery(
        query: StoreLocatorQuery,
    ) = when (query) {
        StoreLocatorQuery.AroundMe -> geoLocationUsesCase.getCurrentUserAddress()
            .getOrNull()?.takeIf { it.latLon != null }?.let {
                StoreLocatorSearch.AroundMeSearch(
                    position = it.latLon!!,
                    zipCode = it.zipCode.orEmpty(),
                    city = it.city.orEmpty(),
                )
            }

        is StoreLocatorQuery.TextAddress -> enhanceAddressForQuery(query)?.takeIf {
            it.latLon != null
        }?.let {
            val citySearch = it.type == StoreAutoCompleteAddressType.MUNICIPALITY
            StoreLocatorSearch.AddressSearch(
                address = it.shortName,
                position = it.latLon!!,
                zipCode = it.zipCode.orEmpty(),
                city = it.city.orEmpty(),
                searchingCity = citySearch,
                warningDeliveryCity = citySearch &&
                    FeatureFlippingConfig.isCourbeIsoStorelocatorEnabled(),
            )
        }

        is StoreLocatorQuery.ZonedSearch -> StoreAutoCompleteAddress(latLon = query.centerPosition).let {
            StoreLocatorSearch.SearchByZone(
                zone = query,
                zipCode = "",
                city = "",
            )
        }
    }

    private suspend fun enhanceAddressForQuery(query: StoreLocatorQuery): StoreAutoCompleteAddress? {
        val res = when (query) {
            StoreLocatorQuery.AroundMe, is StoreLocatorQuery.ZonedSearch -> Result.success(null)
            is StoreLocatorQuery.TextAddress -> if (query.address.latLon == null ||
                query.address.zipCode.isNullOrBlank()
            ) {
                geoLocationUsesCase.completeAddress(query.address, SupplementScope.STORE_LOCATOR)
            } else {
                Result.success(query.address)
            }
        }.onFailure { error ->
            _lastSearchResult.update {
                StoresResultListState.Error(
                    errorType = ErrorType.ReverseAddressApiError(error, query),
                )
            }
        }.getOrNull()
        return res
    }

    override fun updateFilter(filter: UiStoreQuickFilter) {
        viewModelScope.launch(backgroundDispatcher) {
            _currentFilters.update {
                it.map { item ->
                    if (item.id == filter.id) {
                        filter
                    } else {
                        item.copy(state = ChipsState.ENABLED)
                    }
                }.sortedByDescending { item -> item.priority }
            }
        }
    }

    override fun resetFilters() {
        viewModelScope.launch(backgroundDispatcher) {
            _currentFilters.update { list ->
                list.map {
                    it.copy(state = ChipsState.ENABLED)
                }.sortedByDescending { it.priority }
            }
        }
    }

    private fun hasLocalStore() {
        viewModelScope.launch(backgroundDispatcher) {
            _userHasLocalStore.emit(changeStoreManager.hasLocalStore())
        }
    }

    override fun currentFilters(): StateFlow<List<UiStoreQuickFilter>> = _currentFilters
    private val localCurrentUserSearch = _currentUserSearch.stateIn(
        scope = viewModelScope,
        started = Eagerly,
        initialValue = StoreLocatorSearch.None,
    )

    override fun currentUserSearch(): StateFlow<StoreLocatorSearch> = localCurrentUserSearch

    override fun lastSearchResult(): StateFlow<StoresResultListState> = _currentFilters
        .combine(_lastSearchResult) { filtersList: List<UiStoreQuickFilter>,
                                      searchResult: StoresResultListState,
            ->
            if (filtersList.isNotEmpty() &&
                searchResult is StoresResultListState.Success
            ) {
                val activeFilters =
                    filtersList.filter { it.state == ChipsState.SELECTED }
                        .map { it.filterIds }.flatten().toSet()
                if (activeFilters.isEmpty()) {
                    searchResult
                } else {
                    val result = searchResult.storesList.filter {
                        val matchFilter = it.eCommerceServices.any { service ->
                            service.accessMode.value in activeFilters
                        }
                        val matchDelivery = if (
                            FeatureFlippingConfig.isCourbeIsoStorelocatorEnabled() &&
                            activeFilters.contains(Store.AccessMode.SHIPPING.value)
                        ) {
                            it.deliversCoordinates
                        } else {
                            true
                        }
                        matchFilter && matchDelivery
                    }
                    searchResult.copy(storesList = result)
                }
            } else {
                searchResult
            }
        }.stateIn(viewModelScope, Lazily, StoresResultListState.Init)

    override fun enqueueUserSearchQuery(query: StoreLocatorQuery) {
        viewModelScope.launch {
            _lastSearchQuery.emit(query)
        }
    }

    override suspend fun saveStore(store: Store, storeType: StoreType, force: Boolean): Flow<SaveStoreState> = flow {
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

@AssistedFactory
interface StoreSearchDelegateFactoryProvider {
    fun create(flowType: StoreLocFlowType? = null): StoreSearchDelegateFactory
}

@Suppress("UNCHECKED_CAST")
class StoreSearchDelegateFactory @AssistedInject constructor(
    private val geoLocationUsesCase: GeoLocationUsesCase,
    private val searchStoresUseCase: SearchStoresUseCase,
    private val changeStoreManager: ChangeStoreManager,
    @Assisted private val flowType: StoreLocFlowType,
) : AbstractSavedStateViewModelFactory() {
    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle,
    ): T {
        return SearchStoreDelegateImpl(
            geoLocationUsesCase,
            searchStoresUseCase,
            changeStoreManager,
            handle,
            flowType,
        ) as T
    }
}
