package com.intermarche.moninter.ui.store.details

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.gasstation.GasStationUseCase
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.SaveUserDriveStoreInteractor
import com.intermarche.moninter.domain.store.SaveUserLoyaltyStoreInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.domain.utils.LocationSource
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.home.toUiProspectusSummary
import com.intermarche.moninter.ui.store.ChangeStoreManager
import com.intermarche.moninter.ui.store.ChangeStoreManagerImp
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_ID
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.await
import org.threeten.bp.LocalDate

@Suppress("LongParameterList")
class StoreDetailViewModel(
    val storeId: String,
    val storeType: StoreType,
    private val mapper: StoreDetailUiMapper,
    private val userStoresManager: UserStoresManager,
    private val localStoreRepository: UserLocalStoreRepository,
    private val locationSource: LocationSource,
    private val storesManager: UserStoresManager,
    private val userProfile: UserProfile,
    private val saveDriveStore: SaveUserDriveStoreInteractor,
    private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
    private val shoppingCart: ShoppingCart,
    private val usualProductsRepository: ProductSearchRepository,
    private val localPreferences: LocalPreferences,
    private val gasStationUseCase: GasStationUseCase,
    private val now: Now,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val tagManager: TagManager,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel(),
    ChangeStoreManager by ChangeStoreManagerImp(
        userProfile,
        storesManager,
        shoppingCart,
        saveLoyaltyStore,
        saveDriveStore,
        usualProductsRepository,
    ) {
    private val _state = MutableStateFlow(StoreDetailUiState())
    val state: StateFlow<StoreDetailUiState> = _state

    private val _event = MutableSharedFlow<StoreDetailUiEvent>()
    val event: SharedFlow<StoreDetailUiEvent> = _event

    private val _bottomSheetState = MutableSharedFlow<Boolean>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply {
        tryEmit(false)
    }
    val bottomSheetState: SharedFlow<Boolean> = _bottomSheetState

    private val _bottomSheetContent = MutableSharedFlow<BottomSheetContentType?>(
        replay = 1,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    ).apply {
        tryEmit(null)
    }
    val bottomSheetContent: SharedFlow<BottomSheetContentType?> = _bottomSheetContent

    private val _msgStore = MutableSharedFlow<String>()
    val msgStore: SharedFlow<String> = _msgStore

    init {
        fetchStoreDetails()
    }

    private fun prepareData(store: Store) {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update {
                it.copy(isLoading = true, errorRes = null)
            }
            val isLocalStore = localStoreRepository.getLocalStore()?.let {
                it.id == storeId
            } ?: false
            val gasStationDetails =
                store.gasStation?.let { gasStationUseCase.getStationDetail(store).getOrNull() }
            val gasPrices = if (FeatureFlippingConfig.isGasStationStoreEnabled()) {
                gasStationUseCase.getPrices(store).getOrNull()
            } else {
                null
            }
            val state = mapper.map(store, gasStationDetails, gasPrices, now)
            val prospectuses = prospectusProviderUseCase.getProspectusSummaryList().getOrNull()
            _state.update {
                state.copy(
                    isLoading = false,
                    canChangeStore = !isLocalStore,
                    prospectusesUi = StoreProspectusUi(
                        prospectuses?.map { it.toUiProspectusSummary() } ?: emptyList(),
                        FeatureFlippingConfig.isProspectusIpaperEnabled(),
                    ),
                )
            }
            prepareStoreNews(store)
            tagManager.sendScreenStoreDetail(isLocalStore)
        }
    }

    fun fetchStoreDetails() {
        viewModelScope.launch(backgroundDispatcher) {
            _state.update {
                it.copy(errorRes = null, isLoading = true)
            }
            userStoresManager.fetchStoreDetails(storeId = storeId, forceLoad = true)
                .onSuccess {
                    prepareData(it)
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            errorRes = error.toCommonErrorStringRes(
                                specificMessageRes = R.string.error_tech_message,
                            ),
                            isLoading = false,
                        )
                    }
                }
        }
    }

    private fun prepareStoreNews(store: Store) {
        viewModelScope.launch(backgroundDispatcher) {
            // We don't display the store internal news more than once a day
            val shouldDisplay =
                localPreferences.getStoreMessageLatestDisplayDate().takeIf { it != 0L }?.let {
                    LocalDate.ofEpochDay(it).dayOfYear != now.localDate().dayOfYear
                } ?: true
            if (shouldDisplay) {
                store.getStoreNews()?.let {
                    _msgStore.emit(it)
                    localPreferences.saveStoreMessageLatestDisplayDate(now.localDate().toEpochDay())
                }
            }
        }
    }

    fun goToStore() {
        getLastKnownLocation(_state.value.store?.address)
    }

    fun goToGasStation() {
        _state.value.gasStation?.address?.let {
            getLastKnownLocation(
                Store.Address(
                    null,
                    it.address,
                    LatLon(it.latitude ?: 0.0, it.longitude ?: 0.0),
                    it.zipCode,
                ),
            )
        }
    }

    private fun getLastKnownLocation(addressToGo: Store.Address?) {
        viewModelScope.launch(backgroundDispatcher) {
            val location = locationSource.getLastLocation().getOrNull()
            addressToGo?.let {
                _event.emit(StoreDetailUiEvent.LastKnownLocationFetch(location, it))
            }
        }
    }

    fun changeStore(force: Boolean) {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch(backgroundDispatcher) {
            runSuspendCatching {
                state.value.store?.let {
                    saveStore(it, storeType, force).await()
                }
            }.onSuccess {
                _state.update { it.copy(isLoading = false) }
                _state.value.store?.let {
                    _event.emit(StoreDetailUiEvent.ChangeStoreSuccess(it))
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false) }
                _event.emit(StoreDetailUiEvent.ChangeStoreFailure(it))
            }
        }
    }

    fun changeBottomSheetState(isExpanded: Boolean, owner: BottomSheetContentType) {
        viewModelScope.launch {
            _bottomSheetState.emit(isExpanded)
            _bottomSheetContent.emit(owner)
        }
    }
}

@Suppress("LongParameterList")
class StoreDetailViewModelFactory(
    private val mapper: StoreDetailUiMapper,
    private val userStoresManager: UserStoresManager,
    private val localStoreRepository: UserLocalStoreRepository,
    private val locationSource: LocationSource,
    private val storesManager: UserStoresManager,
    private val userProfile: UserProfile,
    private val saveDriveStore: SaveUserDriveStoreInteractor,
    private val saveLoyaltyStore: SaveUserLoyaltyStoreInteractor,
    private val shoppingCart: ShoppingCart,
    private val usualProductsRepository: ProductSearchRepository,
    private val localPreferences: LocalPreferences,
    private val gasStationUseCase: GasStationUseCase,
    private val now: Now,
    private val prospectusProviderUseCase: ProspectusProviderUseCase,
    private val tagManager: TagManager,
) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val storeId = extras[DEFAULT_ARGS_KEY]?.getString(EXTRA_STORE_ID)!!
        val storeType = StoreType.fromInt(
            extras[DEFAULT_ARGS_KEY]?.getInt(EXTRA_STORE_TYPE, StoreType.DRIVE.value)
                ?: StoreType.DRIVE.value,
        )!!
        return StoreDetailViewModel(
            storeId, storeType, mapper, userStoresManager, localStoreRepository, locationSource,
            storesManager,
            userProfile,
            saveDriveStore,
            saveLoyaltyStore,
            shoppingCart,
            usualProductsRepository,
            localPreferences,
            gasStationUseCase,
            now,
            prospectusProviderUseCase,
            tagManager,
        ) as T
    }
}
